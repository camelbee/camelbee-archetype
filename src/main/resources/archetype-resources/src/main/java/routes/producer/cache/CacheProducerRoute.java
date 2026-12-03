#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "CACHE")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.cache;

import ${package}.constants.Constants;
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
import ${package}.model.infra.cache.Purchase;
import ${package}.model.infra.cache.PurchaseItem;
import ${package}.model.domain.Order;
#end
import org.apache.camel.Exchange;
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
import org.apache.camel.component.redis.RedisConstants;
#elseif($backendDetails.contains("CAFFEINE"))
import org.apache.camel.component.caffeine.CaffeineConstants;
#elseif($backendDetails.contains("INFINISPAN"))
import org.apache.camel.component.infinispan.InfinispanConstants;
import org.apache.camel.component.infinispan.InfinispanOperation;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end
#end

/**
 * Cache Producer Route — write-through cache (CRO/REO/UPO/DEO only).
 *
 * <p>CACHE is a write-through backend: it keeps the cache in sync with primary-backend writes.
 * GEO and LSO are intentionally NOT supported — those are cache-aside / read-through patterns
 * that require conditional routing (check cache first, fall back to backend on miss) and do not
 * fit the fan-out architecture where all backends are called for every operation.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
public class CacheProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if( $framework.equals("QUARKUS") && ($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO")))
  final ObjectMapper objectMapper;
#end

  private static final String CACHE_KEY_PREFIX = "${serviceName.toLowerCase()}:purchase:";

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
  private void setCachePutHeaders(Exchange e, String key, String jsonValue) {
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
    e.getIn().setHeader(RedisConstants.COMMAND, "SET");
    e.getIn().setHeader(RedisConstants.KEY, key);
    e.getIn().setHeader(RedisConstants.VALUE, jsonValue);
#elseif($backendDetails.contains("CAFFEINE"))
    e.getIn().setHeader(CaffeineConstants.ACTION, CaffeineConstants.ACTION_PUT);
    e.getIn().setHeader(CaffeineConstants.KEY, key);
    e.getIn().setBody(jsonValue);
#elseif($backendDetails.contains("INFINISPAN"))
    e.getIn().setHeader(InfinispanConstants.KEY, key);
    e.getIn().setHeader(InfinispanConstants.VALUE, jsonValue);
#end
  }

#end
#if($backendOperations.contains("DEO"))
  private void setCacheDeleteHeaders(Exchange e, String key) {
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
    e.getIn().setHeader(RedisConstants.COMMAND, "DEL");
    e.getIn().setHeader(RedisConstants.KEY, key);
#elseif($backendDetails.contains("CAFFEINE"))
    e.getIn().setHeader(CaffeineConstants.ACTION, CaffeineConstants.ACTION_INVALIDATE);
    e.getIn().setHeader(CaffeineConstants.KEY, key);
#elseif($backendDetails.contains("INFINISPAN"))
    e.getIn().setHeader(InfinispanConstants.KEY, key);
#end
  }

#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
  private void ensureIds(Purchase p) {
    if (p.getId() == null || p.getId().isEmpty()) {
      p.setId(java.util.UUID.randomUUID().toString());
    }
    if (p.getItems() != null) {
      for (PurchaseItem pi : p.getItems()) {
        if (pi.getId() == null || pi.getId().isEmpty()) {
          pi.setId(java.util.UUID.randomUUID().toString());
        }
      }
    }
  }

#end
  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if( $framework.equals("QUARKUS") && ($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO")))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);

#end
#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderCache").routeId("createOrderCacheRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            ensureIds(p);
            e.setProperty("cachedPurchase", p);
        })
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> {
            Purchase p = e.getProperty("cachedPurchase", Purchase.class);
            setCachePutHeaders(e, CACHE_KEY_PREFIX + p.getId(), e.getIn().getBody(String.class));
        })
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
        .to("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?redisTemplate=${symbol_pound}stringRedisTemplate")
#elseif($backendDetails.contains("CAFFEINE"))
        .to("caffeine-cache://${serviceName.toLowerCase()}-purchases"
            + "?createCacheIfNotExist=true"
            + "&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}")
#elseif($backendDetails.contains("INFINISPAN"))
#if( $framework.equals("SPRINGBOOT"))
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?cacheContainer=${symbol_pound}remoteCacheManager"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.PUT)
#else
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?hosts={{${serviceName.toLowerCase()}.cache.hosts}}"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.PUT)
#end
#end
        .process(e -> e.getIn().setBody(e.getProperty("cachedPurchase", Purchase.class)))
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("REO"))
    from("direct:replaceOrderCache").routeId("replaceOrderCacheRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            ensureIds(p);
            e.setProperty("cachedPurchase", p);
        })
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> {
            Purchase p = e.getProperty("cachedPurchase", Purchase.class);
            setCachePutHeaders(e, CACHE_KEY_PREFIX + p.getId(), e.getIn().getBody(String.class));
        })
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
        .to("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?redisTemplate=${symbol_pound}stringRedisTemplate")
#elseif($backendDetails.contains("CAFFEINE"))
        .to("caffeine-cache://${serviceName.toLowerCase()}-purchases"
            + "?createCacheIfNotExist=true"
            + "&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}")
#elseif($backendDetails.contains("INFINISPAN"))
#if( $framework.equals("SPRINGBOOT"))
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?cacheContainer=${symbol_pound}remoteCacheManager"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.PUT)
#else
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?hosts={{${serviceName.toLowerCase()}.cache.hosts}}"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.PUT)
#end
#end
        .process(e -> e.getIn().setBody(e.getProperty("cachedPurchase", Purchase.class)))
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderCache").routeId("updateOrderCacheRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            ensureIds(p);
            e.setProperty("cachedPurchase", p);
        })
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> {
            Purchase p = e.getProperty("cachedPurchase", Purchase.class);
            setCachePutHeaders(e, CACHE_KEY_PREFIX + p.getId(), e.getIn().getBody(String.class));
        })
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
        .to("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?redisTemplate=${symbol_pound}stringRedisTemplate")
#elseif($backendDetails.contains("CAFFEINE"))
        .to("caffeine-cache://${serviceName.toLowerCase()}-purchases"
            + "?createCacheIfNotExist=true"
            + "&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}")
#elseif($backendDetails.contains("INFINISPAN"))
#if( $framework.equals("SPRINGBOOT"))
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?cacheContainer=${symbol_pound}remoteCacheManager"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.PUT)
#else
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?hosts={{${serviceName.toLowerCase()}.cache.hosts}}"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.PUT)
#end
#end
        .process(e -> e.getIn().setBody(e.getProperty("cachedPurchase", Purchase.class)))
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderCache").routeId("deleteOrderCacheRoute")
        .process(e -> {
            String id = e.getIn().getHeader("id", String.class);
            setCacheDeleteHeaders(e, CACHE_KEY_PREFIX + id);
        })
#if($backendDetails.contains("REDIS") || $backendDetails.contains("VALKEY"))
        .to("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?redisTemplate=${symbol_pound}stringRedisTemplate")
#elseif($backendDetails.contains("CAFFEINE"))
        .to("caffeine-cache://${serviceName.toLowerCase()}-purchases"
            + "?createCacheIfNotExist=true"
            + "&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}")
#elseif($backendDetails.contains("INFINISPAN"))
#if( $framework.equals("SPRINGBOOT"))
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?cacheContainer=${symbol_pound}remoteCacheManager"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.REMOVE)
#else
        .to("infinispan:${serviceName.toLowerCase()}-purchases"
            + "?hosts={{${serviceName.toLowerCase()}.cache.hosts}}"
            + "&embeddingStoreEnabled=false"
            + "&operation=" + InfinispanOperation.REMOVE)
#end
#end
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }

}
#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "LANGCHAIN4JEMBEDDING")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.langchain4jembedding;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.filter.Filter;
import java.util.List;
import java.util.UUID;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.langchain4j.embeddingstore.LangChain4jEmbeddingStoreHeaders;
import ${package}.constants.Constants;
#if($backendOperations.contains("GEO"))
import ${package}.exception.DataNotFoundException;
#end
import ${package}.model.domain.Order;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * LangChain4j Embedding Route.
 *
 * <p>Built from the three primitives the real {@code camel-langchain4j-embeddingstore} component
 * exposes — {@code ADD}, {@code SEARCH}, {@code REMOVE} — not a native upsert/batch API. Domain
 * identity is tracked via an {@code orderId} metadata field on each stored segment (the vector
 * store's own generated id is not caller-controlled), so every lookup/update/delete first {@code
 * SEARCH}es by that metadata to find the current store-internal id. {@code CRB} needs no route
 * here — {@code CentralCreateOrdersBatchRoute} already loops per item through {@code
 * centralCreateOrder}, which fans out to this backend's {@code CRO} route for each item.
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
public class LangChain4jEmbeddingProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    // Shared building blocks -------------------------------------------------------------------

    // Embeds exchange property "langchain4jEmbeddingText", tagged with the orderId (and, when
    // present, salesChannel) in exchange properties "langchain4jEmbeddingOrderId" /
    // "langchain4jEmbeddingSalesChannel", then ADDs it to the store.
    from("direct:langchain4jEmbeddingUpsert").routeId("langchain4jEmbeddingUpsertRoute")
        .process(e -> {
          String orderId = e.getProperty("langchain4jEmbeddingOrderId", String.class);
          String salesChannel = e.getProperty("langchain4jEmbeddingSalesChannel", String.class);
          String text = e.getProperty("langchain4jEmbeddingText", String.class);
          Metadata metadata = Metadata.from("orderId", orderId);
          if (salesChannel != null) {
            metadata.put("salesChannel", salesChannel);
          }
          e.getIn().setBody(TextSegment.from(text, metadata));
        })
        .to("langchain4j-embeddings:embed?embeddingModel=${symbol_pound}embeddingModel")
        .to("langchain4j-embeddingstore:store?embeddingStore=${symbol_pound}embeddingStore&action=ADD");

    // Finds the current store-internal id for exchange property "langchain4jEmbeddingOrderId"
    // (or null if none). Sets the FILTER header as an optimization for vendors whose SEARCH
    // honors it server-side, but the real match is always re-checked client-side in the
    // process() below — the langchain4j-weaviate client (a beta artifact) silently ignores
    // EmbeddingSearchRequest.filter() entirely in search(), so relying on the header alone would
    // make this exact-match lookup a plain (unfiltered) similarity search for that vendor.
    // maxResults is intentionally wider than 1 to give the client-side filter enough candidates
    // to find the exact match even when the server did not narrow the search at all.
    from("direct:langchain4jEmbeddingFindStoreId").routeId("langchain4jEmbeddingFindStoreIdRoute")
        .process(e -> {
          String orderId = e.getProperty("langchain4jEmbeddingOrderId", String.class);
          String salesChannel = e.getProperty("langchain4jEmbeddingSalesChannel", String.class);
          e.getIn().setBody(TextSegment.from(orderId));
          Filter filter = metadataKey("orderId").isEqualTo(orderId);
          if (salesChannel != null) {
            filter = filter.and(metadataKey("salesChannel").isEqualTo(salesChannel));
          }
          e.getIn().setHeader(LangChain4jEmbeddingStoreHeaders.FILTER, filter);
        })
        .to("langchain4j-embeddings:embed?embeddingModel=${symbol_pound}embeddingModel")
        .to("langchain4j-embeddingstore:store?embeddingStore=${symbol_pound}embeddingStore&action=SEARCH&maxResults=50")
        .process(e -> {
          String orderId = e.getProperty("langchain4jEmbeddingOrderId", String.class);
          String salesChannel = e.getProperty("langchain4jEmbeddingSalesChannel", String.class);
          List<EmbeddingMatch<TextSegment>> matches = e.getIn().getBody(List.class);
          String storeId = matches.stream()
              .filter(m -> orderId.equals(m.embedded().metadata().getString("orderId")))
              .filter(m -> salesChannel == null || salesChannel.equals(m.embedded().metadata().getString("salesChannel")))
              .map(EmbeddingMatch::embeddingId)
              .findFirst()
              .orElse(null);
          e.setProperty("langchain4jEmbeddingStoreId", storeId);
        });

    // Removes the store-internal id in exchange property "langchain4jEmbeddingStoreId", if set.
    from("direct:langchain4jEmbeddingRemove").routeId("langchain4jEmbeddingRemoveRoute")
        .choice()
            .when(exchangeProperty("langchain4jEmbeddingStoreId").isNotNull())
                .setBody(exchangeProperty("langchain4jEmbeddingStoreId"))
                .to("langchain4j-embeddingstore:store?embeddingStore=${symbol_pound}embeddingStore&action=REMOVE")
        .end();

    // Per-operation routes -----------------------------------------------------------------------

#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderLangchain4jembedding").routeId("createOrderLangchain4jembeddingRoute")
        .process(e -> {
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          String orderId = (order.getId() != null && !order.getId().isEmpty())
              ? order.getId() : UUID.randomUUID().toString();
          e.setProperty("langchain4jEmbeddingOrderId", orderId);
          e.setProperty("langchain4jEmbeddingSalesChannel", order.getSalesChannel());
          e.setProperty("langchain4jEmbeddingText", order.toString());
        })
        .to("direct:langchain4jEmbeddingUpsert")
        .process(e -> e.getIn().setBody(e.getProperty(Constants.ORIGINAL_BODY, Order.class)))
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
    // CPD-ON
#end
#if($backendOperations.contains("REO") || $backendOperations.contains("UPO"))
    // CPD-OFF
#if($backendOperations.contains("REO"))
    from("direct:replaceOrderLangchain4jembedding").routeId("replaceOrderLangchain4jembeddingRoute")
#end
#if($backendOperations.contains("REO") && $backendOperations.contains("UPO"))
        .to("direct:langchain4jEmbeddingUpsertOrder").id("replaceOrderLangchain4jembeddingUpsertEndpoint");

    from("direct:updateOrderLangchain4jembedding").routeId("updateOrderLangchain4jembeddingRoute")
        .to("direct:langchain4jEmbeddingUpsertOrder").id("updateOrderLangchain4jembeddingUpsertEndpoint");

    from("direct:langchain4jEmbeddingUpsertOrder").routeId("langchain4jEmbeddingUpsertOrderRoute")
#elseif($backendOperations.contains("UPO"))
    from("direct:updateOrderLangchain4jembedding").routeId("updateOrderLangchain4jembeddingRoute")
#end
        .process(e -> {
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          e.setProperty("langchain4jEmbeddingOrderId", order.getId());
          e.setProperty("langchain4jEmbeddingSalesChannel", order.getSalesChannel());
        })
        .to("direct:langchain4jEmbeddingFindStoreId")
        .to("direct:langchain4jEmbeddingRemove")
        .process(e -> {
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          e.setProperty("langchain4jEmbeddingText", order.toString());
        })
        .to("direct:langchain4jEmbeddingUpsert")
        .process(e -> e.getIn().setBody(e.getProperty(Constants.ORIGINAL_BODY, Order.class)))
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
    // CPD-ON
#end
#if($backendOperations.contains("DEO"))
    // CPD-OFF
    from("direct:deleteOrderLangchain4jembedding").routeId("deleteOrderLangchain4jembeddingRoute")
        .process(e -> {
          e.setProperty("langchain4jEmbeddingOrderId", e.getIn().getHeader("id", String.class));
          e.setProperty("langchain4jEmbeddingSalesChannel", e.getIn().getHeader("salesChannel", String.class));
        })
        .to("direct:langchain4jEmbeddingFindStoreId")
        .to("direct:langchain4jEmbeddingRemove")
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
    // CPD-ON
#end
#if($backendOperations.contains("GEO"))
    // CPD-OFF
    from("direct:getOrderLangchain4jembedding").routeId("getOrderLangchain4jembeddingRoute")
        .process(e -> {
          e.setProperty("langchain4jEmbeddingOrderId", e.getIn().getHeader("id", String.class));
          e.setProperty("langchain4jEmbeddingSalesChannel", e.getIn().getHeader("salesChannel", String.class));
        })
        .to("direct:langchain4jEmbeddingFindStoreId")
        .choice()
            .when(exchangeProperty("langchain4jEmbeddingStoreId").isNull())
                .process(e -> {
                  throw new DataNotFoundException();
                })
        .end()
        .process(e -> {
          String orderId = e.getProperty("langchain4jEmbeddingOrderId", String.class);
          String salesChannel = e.getIn().getHeader("salesChannel", String.class);
          e.getIn().setBody(Order.builder().id(orderId).salesChannel(salesChannel).build());
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
    // CPD-ON
#end
#if($backendOperations.contains("LSO"))
    // CPD-OFF
    // FILTER header is a server-side optimization only — see the comment on
    // langchain4jEmbeddingFindStoreIdRoute. The salesChannel match is re-checked client-side
    // below so this stays correct even for vendors (Weaviate) that ignore the header entirely.
    from("direct:listOrdersLangchain4jembedding").routeId("listOrdersLangchain4jembeddingRoute")
        .process(e -> {
          String salesChannel = e.getIn().getHeader("salesChannel", String.class);
          e.getIn().setBody(TextSegment.from("orders"));
          if (salesChannel != null) {
            e.getIn().setHeader(LangChain4jEmbeddingStoreHeaders.FILTER,
                metadataKey("salesChannel").isEqualTo(salesChannel));
          }
        })
        .to("langchain4j-embeddings:embed?embeddingModel=${symbol_pound}embeddingModel")
        .to("langchain4j-embeddingstore:store?embeddingStore=${symbol_pound}embeddingStore&action=SEARCH&maxResults=50")
        .process(e -> {
          String salesChannel = e.getIn().getHeader("salesChannel", String.class);
          List<EmbeddingMatch<TextSegment>> matches = e.getIn().getBody(List.class);
          List<Order> orders = matches.stream()
              .filter(m -> salesChannel == null || salesChannel.equals(m.embedded().metadata().getString("salesChannel")))
              .map(match -> Order.builder()
                  .id(match.embedded().metadata().getString("orderId"))
                  .salesChannel(match.embedded().metadata().getString("salesChannel"))
                  .build())
              .toList();
          e.getIn().setBody(orders);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
    // CPD-ON
#end
  }
}

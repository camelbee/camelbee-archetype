#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

#if( $framework.equals("QUARKUS") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY")) )
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import io.quarkus.runtime.Startup;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Cache configuration for Quarkus + Redis/Valkey.
 *
 * <p>Spring Boot auto-configures {@code StringRedisTemplate} via {@code spring-boot-starter-data-redis},
 * but Quarkus has no Spring auto-configuration. This producer creates the bean explicitly so the
 * Camel {@code spring-redis://?redisTemplate=${symbol_pound}stringRedisTemplate} URI reference resolves
 * in Quarkus. Named "stringRedisTemplate" to match the Spring Boot convention.
 */
@ApplicationScoped
public class CacheConfig {

  @ConfigProperty(name = "${serviceName.toLowerCase()}.cache.host", defaultValue = "localhost")
  String host;

  @ConfigProperty(name = "${serviceName.toLowerCase()}.cache.port", defaultValue = "6379")
  int port;

  /**
   * Produces the {@link StringRedisTemplate} bean used by the Camel spring-redis endpoint.
   *
   * @return a fully initialized {@link StringRedisTemplate} backed by a Jedis connection factory
   */
  @Produces
  @ApplicationScoped
  @Startup
  @Named("stringRedisTemplate")
  StringRedisTemplate stringRedisTemplate() {
    RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
    JedisConnectionFactory factory = new JedisConnectionFactory(config);
    factory.afterPropertiesSet();
    StringRedisTemplate template = new StringRedisTemplate();
    template.setConnectionFactory(factory);
    template.afterPropertiesSet();
    return template;
  }
}
#elseif( $framework.equals("SPRINGBOOT") && $backendsDetails.contains("INFINISPAN") )
import org.infinispan.client.hotrod.RemoteCacheManager;
import org.infinispan.client.hotrod.configuration.ClientIntelligence;
import org.infinispan.client.hotrod.configuration.ConfigurationBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cache configuration for SpringBoot + Infinispan.
 *
 * <p>Camel-infinispan's URI options for SASL authentication are unreliable for SpringBoot —
 * the URI's {@code username}/{@code password}/{@code saslMechanism} options don't fully wire
 * up Hot Rod SASL. This producer builds a {@link RemoteCacheManager} bean explicitly with
 * the SASL handshake configured, and the camel-infinispan endpoint references it via
 * {@code cacheContainer=${symbol_pound}remoteCacheManager}.
 *
 * <p>Quarkus uses its own {@code quarkus.infinispan-client.*} config — this bean is not
 * generated for Quarkus.
 */
@Configuration
public class CacheConfig {

  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.cache.hosts}")
  String hosts;

  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.cache.username}")
  String username;

  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.cache.password}")
  String password;

  /**
   * Builds the {@link RemoteCacheManager} bean used by the Camel infinispan endpoint.
   *
   * @return a {@link RemoteCacheManager} configured with Hot Rod SASL authentication
   */
  @Bean(destroyMethod = "stop")
  public RemoteCacheManager remoteCacheManager() {
    ConfigurationBuilder cb = new ConfigurationBuilder();
    cb.addServers(hosts);
    cb.clientIntelligence(ClientIntelligence.BASIC);
    cb.security().authentication()
        .enable()
        .username(username)
        .password(password)
        .realm("default")
        .saslMechanism("DIGEST-SHA-512");
    return new RemoteCacheManager(cb.build());
  }
}
#else
// CacheConfig not needed for this framework/vendor combination.
// - SpringBoot + Redis/Valkey: Spring Boot auto-configures StringRedisTemplate
// - Caffeine: Camel caffeine-cache component manages its own in-JVM cache
// - Quarkus + Infinispan: Quarkus extension produces the RemoteCacheManager bean
// The groovy post-generate script deletes this file when not needed.
public class CacheConfig {}
#end

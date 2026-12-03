#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

#if( $framework.equals("SPRINGBOOT") && ($interfaces.contains("MONGODB") || $backends.contains("MONGODB")) )
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MongoDB client configuration for SpringBoot.
 *
 * <p>The Camel mongodb endpoints reference the client by bean name
 * ({@code mongodb:mongoBean?...}). Spring Boot 4 split MongoDB auto-configuration into a
 * separate module that the camel-mongodb starter does not pull in, and the autowired
 * client did not honor the connection-string credentials. This config builds the
 * {@link MongoClient} explicitly from {@code spring.data.mongodb.uri} and names it
 * {@code mongoBean} so the route URIs resolve deterministically with credentials.
 *
 * <p>Quarkus uses the {@code quarkus-mongodb-client} extension instead — this bean is
 * not generated for Quarkus (the groovy post-generate script deletes this file).
 */
@Configuration
public class MongoConfig {

  @Value("${symbol_dollar}{spring.data.mongodb.uri}")
  String mongoUri;

  /**
   * Builds the {@link MongoClient} bean used by the Camel mongodb endpoints.
   *
   * @return a {@link MongoClient} connected using the configured connection string
   */
  @Bean(name = "mongoBean", destroyMethod = "close")
  public MongoClient mongoBean() {
    return MongoClients.create(mongoUri);
  }
}
#else
// MongoConfig not needed for this framework/backend combination.
// - Quarkus + MongoDB: the quarkus-mongodb-client extension produces the MongoClient bean
// - No MongoDB selected: nothing to configure
// The groovy post-generate script deletes this file when not needed.
public class MongoConfig {}
#end

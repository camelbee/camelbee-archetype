#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

#if( $framework.equals("SPRINGBOOT"))
import java.util.Set;
import org.apache.avro.util.ClassSecurityValidator;
import org.springframework.context.annotation.Configuration;

/**
 * Lets Avro load this project's generated record classes.
 *
 * <p>Since 1.12.2 Avro only loads record classes it has been told to trust. Camel does that for its
 * own Avro data format, but with a schema registry the Apicurio serializers work without it, and
 * every message fails with "This class is not trusted to be included in Avro schemas". If you add
 * Avro schemas with another namespace, add that package here.
 */
@Configuration
public class KafkaSchemaRegistryConfig {

  private static final Set<String> TRUSTED_PACKAGES =
      Set.of("${package}.model.api.avro", "${package}.model.infra.avro");

  /**
   * Adds the packages to the ones that are already trusted.
   */
  public KafkaSchemaRegistryConfig() {
    ClassSecurityValidator.setGlobal(ClassSecurityValidator.composite(
        ClassSecurityValidator.getGlobal(),
        type -> TRUSTED_PACKAGES.contains(type.getPackageName())));
  }
}
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import java.util.HashMap;
import java.util.Map;
import org.apache.camel.component.kafka.KafkaComponent;
import org.apache.camel.quarkus.core.events.ComponentAddEvent;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Wires Apicurio Registry configuration into the Camel Kafka component for
 * Quarkus. We do this programmatically because Quarkus's YAML config binding
 * does not accept Map keys with dots (the Camel `additional-properties`
 * binder parses dots as OGNL property paths and rejects keys like
 * `apicurio.registry.url`). Setting them on the component directly avoids
 * that binding issue while delivering identical runtime configuration to
 * what the SpringBoot binding does via its bracket-key syntax.
 */
@ApplicationScoped
public class KafkaSchemaRegistryConfig {

  @ConfigProperty(name = "kafka-schema-registry.url",
      defaultValue = "http://localhost:8081/apis/registry/v2")
  String registryUrl;

  void onComponentAdd(@Observes ComponentAddEvent event) {
    if (!(event.getComponent() instanceof KafkaComponent kafka)) {
      return;
    }
    Map<String, Object> additional = kafka.getConfiguration().getAdditionalProperties();
    if (additional == null) {
      additional = new HashMap<>();
      kafka.getConfiguration().setAdditionalProperties(additional);
    }
    additional.put("apicurio.registry.url", registryUrl);
    additional.put("apicurio.registry.auto-register", "true");
    // Pin the wire format: carry the schema id in Kafka message headers and keep the value
    // payload as the bare Avro datum. Apicurio serde 2.x defaulted to this; serde 3.x (pulled
    // by newer parents) defaults to an inline Confluent-style id prefix (magic byte + 4-byte
    // id) on the payload instead. Pinning this keeps the on-the-wire contract stable across
    // registry-serde version bumps. To intentionally emit the Confluent inline format, set
    // this to "false" and add "apicurio.registry.as-confluent" = "true".
    additional.put("apicurio.registry.headers.enabled", "true");
  }
}
#end

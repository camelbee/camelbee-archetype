#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the Jackson 2 (com.fasterxml.jackson) ObjectMapper bean used by the Camel route
 * classes and by Camel's .marshal().json().
 *
 * <p>Spring Boot 4 auto-configures a Jackson 3 (tools.jackson) ObjectMapper, but Camel 4.x and
 * the CamelBee route classes use Jackson 2's com.fasterxml.jackson.databind.ObjectMapper.
 * Spring Boot 3 auto-configured that Jackson 2 bean; Spring Boot 4 no longer does, so we define
 * it explicitly here (with the same Jackson settings as the Quarkus variant). Without it, every
 * route that injects ObjectMapper fails to start with "No qualifying bean of type
 * com.fasterxml.jackson.databind.ObjectMapper".
 *
 * <p>Modules are registered via {@code findAndRegisterModules()} (ServiceLoader) rather than
 * direct imports, because the Jackson 2 datatype/parameter-names modules are not guaranteed to be
 * on the Spring Boot 4 main classpath (only jackson-databind core is, via camel-jackson).
 */
@Configuration
public class RegisterCustomModuleCustomizer {

  /**
   * The Jackson 2 ObjectMapper used by Camel.
   *
   * <p>Bean name is {@code jacksonObjectMapper} to match both Spring Boot 3's auto-configured
   * mapper name and the {@code camel.dataformat.jackson.object-mapper: jacksonObjectMapper}
   * reference in application.yml, so {@code .marshal().json()} resolves it by name. Route
   * constructor injection resolves it by type.
   *
   * @return the configured ObjectMapper
   */
  @Bean
  public ObjectMapper jacksonObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.findAndRegisterModules();
    mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    mapper.setSerializationInclusion(Include.NON_NULL);
    mapper.enable(SerializationFeature.INDENT_OUTPUT);
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    mapper.setDateFormat(dateFormat);
    return mapper;
  }
}
#elseif( $framework.equals("QUARKUS"))
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import io.quarkus.jackson.ObjectMapperCustomizer;
import jakarta.inject.Singleton;

/**
 * Quarkus Camel ObjectMapperCustomizer.
 */
@Singleton
public class RegisterCustomModuleCustomizer implements ObjectMapperCustomizer {

  /**
   * Customize the mapper.
   *
   * @param mapper the mapper
   */
  public void customize(ObjectMapper mapper) {
    mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    mapper.registerModule(new JavaTimeModule());
    mapper.registerModule(new ParameterNamesModule());
    mapper.setSerializationInclusion(Include.NON_NULL);
    mapper.enable(SerializationFeature.INDENT_OUTPUT);
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    mapper.setDateFormat(dateFormat);
  }
}
#end

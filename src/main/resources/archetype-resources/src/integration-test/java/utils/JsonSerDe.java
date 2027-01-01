#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.OffsetDateTimeSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import java.time.format.DateTimeFormatter;

/**
 * JsonSerDe.
 *
 * @param <T> Class
 */
public class JsonSerDe<T> {

  private final TypeReference<T> typeReference;
  private final ObjectMapper objectMapper;

  /**
   * Constructs a utility for JSON serialization and deserialization.
   *
   * @param typeReference The target type for deserialization.
   */
  public JsonSerDe(TypeReference<T> typeReference) {
    if (typeReference == null) {
      throw new IllegalArgumentException("Type reference cannot be null");
    }
    this.typeReference = typeReference;
    this.objectMapper = JsonMapper.builder()
        // Dates as "YYYY-MM-DD" and ISO-8601 with timezone offset
        .addModule(new SimpleModule()
            .addSerializer(java.time.LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ISO_DATE))
            .addSerializer(java.time.OffsetDateTime.class, OffsetDateTimeSerializer.INSTANCE))
        .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
        .enable(SerializationFeature.INDENT_OUTPUT)
        .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL))
        .build();
  }

  /**
   * Serializes an object to a JSON string.
   *
   * @param object The object to serialize.
   * @return A JSON string.
   * @throws Exception if serialization fails.
   */
  public String serialize(T object) throws Exception {
    if (object == null) {
      throw new IllegalArgumentException("Object to serialize cannot be null");
    }
    return objectMapper.writeValueAsString(object);
  }

  /**
   * Deserializes a JSON string into an object.
   *
   * @param jsonData The JSON string to deserialize.
   * @return The deserialized object.
   * @throws Exception if deserialization fails.
   */
  public T deserialize(String jsonData) throws Exception {
    if (jsonData == null || jsonData.isEmpty()) {
      throw new IllegalArgumentException("JSON data cannot be null or empty");
    }
    return objectMapper.readValue(jsonData, typeReference);
  }

  /**
   * Gets the configured ObjectMapper instance.
   *
   * @return The ObjectMapper used for JSON operations.
   */
  public ObjectMapper getObjectMapper()
  {
    return this.objectMapper;
  }
}
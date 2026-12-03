#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;


import ${package}.model.domain.Error;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ProtoInfraErrorMapperTest {

  private final ProtoInfraErrorMapper mapper = Mappers.getMapper(ProtoInfraErrorMapper.class);

  @Test
  void protoErrorToDomainError_shouldMapAllFields() {
    // Given
    String code = "E123";
    String message = "Test error message";

    ${package}.model.infra.proto.Error protoError = ${package}.model.infra.proto.Error.newBuilder()
        .setCode(code)
        .setMessage(message)
        .build();

    // When
    Error domainError = mapper.protoErrorToDomainError(protoError);

    // Then
    assertEquals(code, domainError.getCode());
    assertEquals(message, domainError.getMessage());
  }

  @Test
  void protoErrorToDomainError_withDefaultValues_shouldHandleDefaults() {
    // Given
    ${package}.model.infra.proto.Error protoError = ${package}.model.infra.proto.Error.newBuilder().build();

    // When
    Error domainError = mapper.protoErrorToDomainError(protoError);

    // Then
    assertEquals("", domainError.getCode()); // Proto defaults to empty string
    assertEquals("", domainError.getMessage()); // Proto defaults to empty string
  }

  @Test
  void domainErrorToProtoError_shouldMapAllFields() {
    // Given
    String code = "E123";
    String message = "Test error message";

    Error domainError = new Error();
    domainError.setCode(code);
    domainError.setMessage(message);

    // When
    ${package}.model.infra.proto.Error protoError = mapper.domainErrorToProtoError(domainError);

    // Then
    assertEquals(code, protoError.getCode());
    assertEquals(message, protoError.getMessage());
  }

  @Test
  void domainErrorToProtoError_withNullValues_shouldHandleNullValues() {
    // Given
    Error domainError = new Error();
    domainError.setCode(null);
    domainError.setMessage(null);

    // When
    ${package}.model.infra.proto.Error protoError = mapper.domainErrorToProtoError(domainError);

    // Then
    // Proto builders typically convert null to default values (empty string)
    assertEquals("", protoError.getCode());
    assertEquals("", protoError.getMessage());
  }
}

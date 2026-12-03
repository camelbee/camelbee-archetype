#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.assertEquals;


import ${package}.model.domain.Error;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ProtoErrorMapperTest {

  private final ProtoErrorMapper mapper = Mappers.getMapper(ProtoErrorMapper.class);

  @Test
  void testProtoToDomainError() {
    // Given
    ${package}.model.api.proto.Error.Builder protoErrorBuilder = ${package}.model.api.proto.Error.newBuilder();
    protoErrorBuilder.setCode("ERR001");
    protoErrorBuilder.setMessage("Test error message");
    ${package}.model.api.proto.Error protoError = protoErrorBuilder.build();

    // When
    Error domainError = mapper.protoToDomainError(protoError);

    // Then
    assertEquals("ERR001", domainError.getCode());
    assertEquals("Test error message", domainError.getMessage());
  }

  @Test
  void testProtoToDomainErrorWithEmptyValues() {
    // Given
    ${package}.model.api.proto.Error protoError = ${package}.model.api.proto.Error.newBuilder().build();

    // When
    Error domainError = mapper.protoToDomainError(protoError);

    // Then
    assertEquals("", domainError.getCode());
    assertEquals("", domainError.getMessage());
  }

  @Test
  void testDomainToProtoError() {
    // Given
    Error domainError = new Error();
    domainError.setCode("ERR001");
    domainError.setMessage("Test error message");

    // When
    ${package}.model.api.proto.Error protoError = mapper.domainToProtoError(domainError);

    // Then
    assertEquals("ERR001", protoError.getCode());
    assertEquals("Test error message", protoError.getMessage());
  }

  @Test
  void testDomainToProtoErrorWithNullValues() {
    // Given
    Error domainError = new Error();

    // When
    ${package}.model.api.proto.Error protoError = mapper.domainToProtoError(domainError);

    // Then
    // Proto buffers defaults to empty string for string fields
    assertEquals("", protoError.getCode());
    assertEquals("", protoError.getMessage());
  }
}

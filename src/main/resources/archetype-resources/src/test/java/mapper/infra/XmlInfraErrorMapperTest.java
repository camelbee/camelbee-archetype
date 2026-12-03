#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Error;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class XmlInfraErrorMapperTest {

  private final XmlInfraErrorMapper mapper = Mappers.getMapper(XmlInfraErrorMapper.class);

  @Test
  void xmlErrorToDomainError_shouldMapAllFields() {
    // Given
    String code = "E123";
    String message = "Test error message";

    ${package}.model.infra.xml.Error xmlError = new ${package}.model.infra.xml.Error();
    xmlError.setCode(code);
    xmlError.setMessage(message);

    // When
    Error domainError = mapper.xmlErrorToDomainError(xmlError);

    // Then
    assertEquals(code, domainError.getCode());
    assertEquals(message, domainError.getMessage());
  }

  @Test
  void xmlErrorToDomainError_withNullValues_shouldHandleNullValues() {
    // Given
    ${package}.model.infra.xml.Error xmlError = new ${package}.model.infra.xml.Error();
    xmlError.setCode(null);
    xmlError.setMessage(null);

    // When
    Error domainError = mapper.xmlErrorToDomainError(xmlError);

    // Then
    assertNull(domainError.getCode());
    assertNull(domainError.getMessage());
  }

  @Test
  void domainErrorToXmlError_shouldMapAllFields() {
    // Given
    String code = "E123";
    String message = "Test error message";

    Error domainError = new Error();
    domainError.setCode(code);
    domainError.setMessage(message);

    // When
    ${package}.model.infra.xml.Error xmlError = mapper.domainErrorToXmlError(domainError);

    // Then
    assertEquals(code, xmlError.getCode());
    assertEquals(message, xmlError.getMessage());
  }

  @Test
  void domainErrorToXmlError_withNullValues_shouldHandleNullValues() {
    // Given
    Error domainError = new Error();
    domainError.setCode(null);
    domainError.setMessage(null);

    // When
    ${package}.model.infra.xml.Error xmlError = mapper.domainErrorToXmlError(domainError);

    // Then
    assertNull(xmlError.getCode());
    assertNull(xmlError.getMessage());
  }
}

#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Error;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class XmlErrorMapperTest {

  private final XmlErrorMapper mapper = Mappers.getMapper(XmlErrorMapper.class);

  @Test
  void testXmlToDomainError() {
    // Given
    ${package}.model.api.xml.Error xmlError = new ${package}.model.api.xml.Error();
    xmlError.setCode("ERR001");
    xmlError.setMessage("Test error message");

    // When
    Error domainError = mapper.xmlToDomainError(xmlError);

    // Then
    assertEquals("ERR001", domainError.getCode());
    assertEquals("Test error message", domainError.getMessage());
  }

  @Test
  void testXmlToDomainErrorWithNullValues() {
    // Given
    ${package}.model.api.xml.Error xmlError = new ${package}.model.api.xml.Error();

    // When
    Error domainError = mapper.xmlToDomainError(xmlError);

    // Then
    assertNull(domainError.getCode());
    assertNull(domainError.getMessage());
  }

  @Test
  void testDomainToXmlError() {
    // Given
    Error domainError = new Error();
    domainError.setCode("ERR001");
    domainError.setMessage("Test error message");

    // When
    ${package}.model.api.xml.Error xmlError = mapper.domainToXmlError(domainError);

    // Then
    assertEquals("ERR001", xmlError.getCode());
    assertEquals("Test error message", xmlError.getMessage());
  }

  @Test
  void testDomainToXmlErrorWithNullValues() {
    // Given
    Error domainError = new Error();

    // When
    ${package}.model.api.xml.Error xmlError = mapper.domainToXmlError(domainError);

    // Then
    assertNull(xmlError.getCode());
    assertNull(xmlError.getMessage());
  }
}
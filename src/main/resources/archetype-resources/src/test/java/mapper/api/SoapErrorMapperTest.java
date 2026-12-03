#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Error;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class SoapErrorMapperTest {

  private final SoapErrorMapper mapper = Mappers.getMapper(SoapErrorMapper.class);

  @Test
  void testSoapToDomainError() {
    // Given
    ${package}.model.api.soap.Error soapError = new ${package}.model.api.soap.Error();
    soapError.setCode("ERR001");
    soapError.setMessage("Test error message");

    // When
    Error domainError = mapper.soapToDomainError(soapError);

    // Then
    assertEquals("ERR001", domainError.getCode());
    assertEquals("Test error message", domainError.getMessage());
  }

  @Test
  void testSoapToDomainErrorWithNullValues() {
    // Given
    ${package}.model.api.soap.Error soapError = new ${package}.model.api.soap.Error();

    // When
    Error domainError = mapper.soapToDomainError(soapError);

    // Then
    assertNull(domainError.getCode());
    assertNull(domainError.getMessage());
  }

  @Test
  void testDomainToSoapError() {
    // Given
    Error domainError = new Error();
    domainError.setCode("ERR001");
    domainError.setMessage("Test error message");

    // When
    ${package}.model.api.soap.Error soapError = mapper.domainToSoapError(domainError);

    // Then
    assertEquals("ERR001", soapError.getCode());
    assertEquals("Test error message", soapError.getMessage());
  }

  @Test
  void testDomainToSoapErrorWithNullValues() {
    // Given
    Error domainError = new Error();

    // When
    ${package}.model.api.soap.Error soapError = mapper.domainToSoapError(domainError);

    // Then
    assertNull(soapError.getCode());
    assertNull(soapError.getMessage());
  }
}
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Error;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class SoapInfraErrorMapperTest {

  private final SoapInfraErrorMapper mapper = Mappers.getMapper(SoapInfraErrorMapper.class);

  @Test
  void soapErrorToDomainOrder_shouldMapAllFields() {
    // Given
    String code = "E123";
    String message = "Test error message";

    ${package}.model.infra.soap.Error soapError = new ${package}.model.infra.soap.Error();
    soapError.setCode(code);
    soapError.setMessage(message);

    // When
    Error domainError = mapper.soapErrorToDomainOrder(soapError);

    // Then
    assertEquals(code, domainError.getCode());
    assertEquals(message, domainError.getMessage());
  }

  @Test
  void soapErrorToDomainOrder_withNullValues_shouldHandleNullValues() {
    // Given
    ${package}.model.infra.soap.Error soapError = new ${package}.model.infra.soap.Error();
    soapError.setCode(null);
    soapError.setMessage(null);

    // When
    Error domainError = mapper.soapErrorToDomainOrder(soapError);

    // Then
    assertNull(domainError.getCode());
    assertNull(domainError.getMessage());
  }

  @Test
  void domainOrderToSoapError_shouldMapAllFields() {
    // Given
    String code = "E123";
    String message = "Test error message";

    Error domainError = new Error();
    domainError.setCode(code);
    domainError.setMessage(message);

    // When
    ${package}.model.infra.soap.Error soapError = mapper.domainOrderToSoapError(domainError);

    // Then
    assertEquals(code, soapError.getCode());
    assertEquals(message, soapError.getMessage());
  }

  @Test
  void domainOrderToSoapError_withNullValues_shouldHandleNullValues() {
    // Given
    Error domainError = new Error();
    domainError.setCode(null);
    domainError.setMessage(null);

    // When
    ${package}.model.infra.soap.Error soapError = mapper.domainOrderToSoapError(domainError);

    // Then
    assertNull(soapError.getCode());
    assertNull(soapError.getMessage());
  }
}

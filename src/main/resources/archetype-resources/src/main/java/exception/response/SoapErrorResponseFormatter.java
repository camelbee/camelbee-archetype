package ${package}.exception.response;

import static org.apache.camel.Exchange.HTTP_RESPONSE_CODE;

import ${package}.exception.ErrorMeta;
import ${package}.model.api.soap.Error_Exception;
import ${package}.model.api.soap.Error;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end

/**
 * Error mapper for SOAP/CXF endpoints.
 * Converts errors to SOAP fault format.
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@Slf4j
public class SoapErrorResponseFormatter implements ResponseFormatter {

  @Override
  public boolean supports(Exchange exchange) {
    String from = exchange.getFromEndpoint().toString();
    return from.contains("cxf");
  }

  @Override
  public void format(Exchange exchange, ErrorMeta meta) {
    log.debug("Handling SOAP error - Code: {}, Message: {}", meta.code(), meta.message());

    // Create SOAP error object
    Error error = new Error();
    error.setCode(meta.code());
    error.setMessage(meta.message());

    // Wrap in SOAP exception
    Error_Exception soapError = new Error_Exception(error.getMessage(), error);

    // SOAP faults always return 500 to indicate server fault
    exchange.getMessage().setHeader(HTTP_RESPONSE_CODE, 500);
    exchange.getMessage().setBody(soapError);
  }
}

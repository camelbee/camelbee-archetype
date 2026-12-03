#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import org.apache.cxf.ext.logging.LoggingInInterceptor;
import org.apache.cxf.ext.logging.LoggingOutInterceptor;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.apache.camel.component.cxf.jaxws.CxfEndpoint;
#elseif( $framework.equals("QUARKUS"))
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.apache.camel.component.cxf.jaxws.CxfEndpoint;
#end
import ${package}.model.infra.soap.PurchaseService;


/**
 * SOAP CXF Endpoint configuration.
 */
#if( $framework.equals("SPRINGBOOT"))
@Lazy
@Configuration
#end
public class SoapBackendConfig {

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.url}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.url")
#end
  String purchaseServiceUrl;

  /**
   * Build it.
   *
   * @return CxfEndpoint.
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean(name = "cxfPurchaseBean")
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @Named("cxfPurchaseBean")
  @ApplicationScoped
  @Startup
#end
  public CxfEndpoint buildCxfEndpoint() {

    var cxfBackend = new CxfEndpoint();

    cxfBackend.setAddress(purchaseServiceUrl);
    cxfBackend.setServiceClass(PurchaseService.class);
    cxfBackend.getInInterceptors().add(loggingInInterceptor());
    cxfBackend.getInFaultInterceptors().add(loggingInInterceptor());
    cxfBackend.getOutInterceptors().add(loggingOutInterceptor());
    cxfBackend.getOutFaultInterceptors().add(loggingOutInterceptor());

    return cxfBackend;
  }



  private LoggingInInterceptor loggingInInterceptor() {
    final var inInterceptor = new LoggingInInterceptor();
    inInterceptor.setPrettyLogging(true);
    return inInterceptor;
  }

  private LoggingOutInterceptor loggingOutInterceptor() {
    final var outInterceptor = new LoggingOutInterceptor();
    outInterceptor.setPrettyLogging(true);
    return outInterceptor;
  }
}

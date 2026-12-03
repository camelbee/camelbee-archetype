#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import javax.xml.namespace.QName;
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
import ${package}.model.api.soap.OrderService;

/**
 * SOAP CXF Endpoint configuration.
 */
#if( $framework.equals("SPRINGBOOT"))
  @Lazy
  @Configuration
#end
public class SoapEndpointConfig {

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.order-soap-service.url}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.order-soap-service.url")
#end
  private String orderServiceUrl;
  /**
   * CXF Endpoint bean.
   */

#if( $framework.equals("SPRINGBOOT"))
  @Bean(name = "cxfBean")
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @Named("cxfBean")
  @ApplicationScoped
  @Startup
#end
  public CxfEndpoint buildCxfEndpoint() {

    var cxfEndpoint = new CxfEndpoint();

    cxfEndpoint.setAddress(orderServiceUrl);
    cxfEndpoint.setEndpointNameAsQName(
        new QName("http://www.camelbee.io/orders/", "OrderServicePort"));
    cxfEndpoint.setWsdlURL("wsdl/OrderService.wsdl");
    cxfEndpoint
        .setServiceNameAsQName(new QName("http://www.camelbee.io/orders/", "OrderService"));
    cxfEndpoint.setServiceClass(OrderService.class);

    cxfEndpoint.getInInterceptors().add(loggingInInterceptor());
    cxfEndpoint.getInFaultInterceptors().add(loggingInInterceptor());
    cxfEndpoint.getOutInterceptors().add(loggingOutInterceptor());
    cxfEndpoint.getOutFaultInterceptors().add(loggingOutInterceptor());

    return cxfEndpoint;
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

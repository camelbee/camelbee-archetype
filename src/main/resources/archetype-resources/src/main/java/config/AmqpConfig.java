#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import org.apache.camel.component.amqp.AMQPConnectionDetails;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import io.quarkus.runtime.Startup;
import org.eclipse.microprofile.config.inject.ConfigProperty;
#end


/**
 * AMQP configuration.
 */
#if( $framework.equals("SPRINGBOOT"))
@Configuration
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
public class AmqpConfig {

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.amqp.url}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.amqp.url")
#end
  private String amqpUrl;


#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.amqp.username}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.amqp.username")
#end
  private String amqpUsername;


#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.amqp.password}")
#elseif( $framework.equals("QUARKUS"))

  @ConfigProperty(name = "${serviceName.toLowerCase()}.amqp.password")
#end
  private String amqpPassword;

  /**
   * Initialize AMQPComponent with the qpid.jms.JmsConnectionFactory.
   *
   * @param camelContext The camelContext.
   * @return AMQPComponent.
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @ApplicationScoped
  @Startup
#end
  AMQPConnectionDetails securedAmqpConnection() {
    return new AMQPConnectionDetails(amqpUrl, amqpUsername, amqpPassword);
  }




}

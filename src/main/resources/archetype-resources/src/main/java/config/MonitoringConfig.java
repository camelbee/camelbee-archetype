#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;



#if( $framework.equals("SPRINGBOOT"))
import org.apache.camel.component.micrometer.routepolicy.MicrometerRoutePolicyFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
#elseif( $framework.equals("QUARKUS"))

#end
/**
 * Configures CamelExchanges Metric Registry for Kubernetes/Openshift Monitoring.
 */
#if( $framework.equals("SPRINGBOOT"))
@Configuration
#end
public class MonitoringConfig {

#if( $framework.equals("SPRINGBOOT"))
  /**
   * MicrometerRoutePolicyFactory bean.
   */
  @Bean
  public MicrometerRoutePolicyFactory micrometerRoutePolicyFactory() {
    return new MicrometerRoutePolicyFactory();
  }
#end
}

#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
#if($interfaces.contains("JPA") ||  $backends.contains("JPA"))
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
#end

/**
 * ${serviceName} microservice to handle ${serviceName} related functionality.
 *
 */
#if($interfaces.contains("JPA") ||  $backends.contains("JPA"))
@SpringBootApplication(exclude = {DataJpaRepositoriesAutoConfiguration.class})
#else
@SpringBootApplication
#end
@ComponentScan(
    basePackages = {"org.camelbee", "${package}"})
#set($capitalizedName = "${serviceName.substring(0,1).toUpperCase()}${serviceName.substring(1)}")
public class ${capitalizedName}Application {

  /**
   * A main method to start this application.
   */
  public static void main(String[] args) {
    SpringApplication.run(${capitalizedName}Application.class, args);
  }

}

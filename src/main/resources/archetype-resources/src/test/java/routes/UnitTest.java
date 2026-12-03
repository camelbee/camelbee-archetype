#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes;

import ${package}.model.domain.Order;
import ${package}.utils.testdata.RequestResponseScenario;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.apache.camel.CamelContext;
import org.apache.camel.FluentProducerTemplate;
import org.apache.camel.test.junit5.CamelTestSupport;
import org.apache.camel.test.spring.junit6.CamelSpringBootTest;
import org.apache.camel.test.spring.junit6.UseAdviceWith;
import org.apache.commons.io.IOUtils;
import org.camelbee.config.CamelBeeRouteConfigurer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
#if($backends.contains("SQL") || $interfaces.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("JPA"))
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
#end
#if($backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA"))
import org.apache.camel.component.cassandra.springboot.CassandraComponentAutoConfiguration;
import org.springframework.boot.cassandra.autoconfigure.CassandraAutoConfiguration;
#end
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;

/**
 * Abstract base class for Camel route unit testing.
 *
 * @author camelbee
 */
#set( $autoConfigExcludes = [] )
#if($backends.contains("SQL") || $interfaces.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("JPA"))
#set( $void = $autoConfigExcludes.add("DataSourceAutoConfiguration.class") )
#end
#if($backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA"))
#set( $void = $autoConfigExcludes.add("CassandraComponentAutoConfiguration.class") )
## Spring Boot 4's CassandraAutoConfiguration creates a CqlSession bean that
## eagerly opens a connection to localhost:9042. Unit tests do not run a
## Cassandra container, so without this exclusion the application context
## fails to load with ConnectionInitException.
#set( $void = $autoConfigExcludes.add("CassandraAutoConfiguration.class") )
#end
@CamelSpringBootTest
@EnableAutoConfiguration(exclude = {#foreach($exclude in $autoConfigExcludes)$exclude#if($foreach.hasNext), #end#end})
@UseAdviceWith
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
public abstract class UnitTest {

  @Autowired
  protected FluentProducerTemplate fluentProducerTemplate;

  @Autowired
  protected CamelContext camelContext;

  /**
   * Retrieves an Order object from a specific test scenario by its filename.
   * <p>
   * This method searches all pre-loaded test scenarios and returns the Order
   * from the first scenario matching the specified filename.
   * </p>
   *
   * @param scenarioName The filename of the test scenario to retrieve
   * @return The Order object from the requested scenario
   * @throws NoSuchElementException If no scenario with the specified name is found
   */
  protected Order getOrderByScenarioName(List<RequestResponseScenario> singleOrderScenarios, String scenarioName) {
    Optional<RequestResponseScenario> scenario = singleOrderScenarios.stream()
        .filter(s -> s.getName().equals(scenarioName))
        .findFirst();

    return scenario.orElseThrow(() -> new NoSuchElementException("No scenario found with name: " + scenarioName))
        .getOrder();
  }

  /**
   * Retrieves a List of Order objects from a specific test scenario by its filename.
   * <p>
   * This method searches all pre-loaded test scenarios and returns the Orders list
   * from the first scenario matching the specified filename.
   * </p>
   *
   * @param scenarioName The filename of the test scenario to retrieve
   * @return The List of Order objects from the requested scenario
   * @throws NoSuchElementException If no scenario with the specified name is found
   */
  protected List<Order> getOrdersByScenarioName(List<RequestResponseScenario> multipleOrdersScenarios, String scenarioName) {
    Optional<RequestResponseScenario> scenario = multipleOrdersScenarios.stream()
        .filter(s -> s.getName().equals(scenarioName))
        .findFirst();

    return scenario.orElseThrow(() -> new NoSuchElementException("No scenario found with name: " + scenarioName))
        .getOrders();
  }

  /**
   * Reads resource files from the classpath.
   * <p>
   * This utility method loads test data files from the classpath,
   * typically used for loading test request/response data.
   * </p>
   *
   * @param path The resource path (relative to classpath)
   * @return The content of the resource as a string
   * @throws IOException If the resource cannot be read
   */
  protected String readResource(String path) throws IOException {
    return IOUtils.resourceToString(path, StandardCharsets.UTF_8);
  }
}
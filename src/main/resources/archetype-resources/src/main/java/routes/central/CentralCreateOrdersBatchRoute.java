#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static ${package}.constants.Constants.AGGREGATED_BATCH_ORDERS;
import ${package}.model.domain.Order;
import java.util.ArrayList;
import java.util.List;
import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
  import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
  import jakarta.enterprise.context.ApplicationScoped;
  import org.apache.camel.component.jackson.JacksonDataFormat;
#end
import org.apache.camel.ValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import ${package}.exception.GenericExceptionHandler;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Order Route.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
  @Component
#elseif( $framework.equals("QUARKUS"))
  @ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
public class CentralCreateOrdersBatchRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralCreateOrdersBatch").routeId("centralCreateOrdersBatchRoute")
        .process(e -> {

          // validate each Order
          List<Order> orders = (List<Order>)e.getIn().getBody();
          if (orders.isEmpty()) {
            throw new ValidationException(e, "Orders cannot be empty!");
          }else if (orders.stream().anyMatch(p -> p.getItems() == null || p.getItems().isEmpty())) {
            throw new ValidationException(e, "Any order items cannot be empty!");
          }

          e.setProperty(AGGREGATED_BATCH_ORDERS, new ArrayList<Order>());
        })
        .split(body()).stopOnException().synchronous()
        .to("direct:centralCreateOrder").id("centralCreateOrderEndpoint")
        .process(e -> {
          List<Order> list = ( List<Order>) e.getProperty(AGGREGATED_BATCH_ORDERS);
          list.add(e.getIn().getBody(Order.class));
        })
        .end()
        .setBody(exchangeProperty(AGGREGATED_BATCH_ORDERS));


  }
}

#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.model.domain.Error;
import ${package}.model.domain.Order;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RequestResponseScenario {

  private String name;
  private Order order;
  private List<Order> orders;
  private Error error;
  private String page;
  private String pageSize;
  private String salesChannel;
  private String status;
  private String transactionId;

}

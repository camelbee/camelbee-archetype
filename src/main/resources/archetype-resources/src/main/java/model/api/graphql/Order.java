#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;

#if( $framework.equals("SPRINGBOOT"))
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Order {

  private String id;
  private String salesChannel;
  private OrderStatus status;
  private LocalDate orderDate;
  private LocalDateTime lastUpdateTimestamp;
  private List<OrderItem> items;
}
#elseif( $framework.equals("QUARKUS"))
import java.util.List;
import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.ToString;

/**
 * OrderConnection.
 */
@Getter
@ToString
@Type("Order")
@Description("An order entity representing a customer order")
public class Order {

  public String id;
  public String salesChannel;
  public OrderStatus status;
  public LocalDate orderDate;
  public LocalDateTime lastUpdateTimestamp;
  public List<OrderItem> items;
}
#end



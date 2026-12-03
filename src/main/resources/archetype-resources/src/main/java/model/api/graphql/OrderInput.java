#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;

#if( $framework.equals("SPRINGBOOT"))
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * OrderInput.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderInput {

  private String id;

  @NotBlank(message = "Sales channel is required")
  private String salesChannel;

  private OrderStatus status;
  private LocalDate orderDate;

  @Valid
  private List<OrderItemInput> items;
}
#elseif( $framework.equals("QUARKUS"))
import java.util.List;
import org.eclipse.microprofile.graphql.Input;
import org.eclipse.microprofile.graphql.Name;
import java.time.LocalDate;
import lombok.Getter;
import lombok.ToString;

/**
 * OrderConnection.
 */
@Getter
@ToString
@Input("OrderInput") // Explicitly set the name
@Name("OrderInput")
public class OrderInput {
  public String id;
  public String salesChannel;
  public OrderStatus status;
  public LocalDate orderDate;
  public List<OrderItemInput> items;
}
#end
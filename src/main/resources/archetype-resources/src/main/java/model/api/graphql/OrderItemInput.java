#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;

#if( $framework.equals("SPRINGBOOT"))
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import lombok.ToString;

/**
 * OrderItemInput.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItemInput {
  private String id;
  private String productId;

  @NotBlank(message = "Product name is required")
  private String productName;

  private Integer quantity;
  private BigDecimal price;
}
#elseif( $framework.equals("QUARKUS"))
import lombok.ToString;
import org.eclipse.microprofile.graphql.Input;
import org.eclipse.microprofile.graphql.Name;
import java.math.BigDecimal;

/**
 * OrderConnection.
 */
@ToString
@Input("OrderItemInput") // Explicitly set the name
@Name("OrderItemInput")
public class OrderItemInput {
  public String id;
  public String productId;
  public String productName;
  public Integer quantity;
  public BigDecimal price;
}

#end
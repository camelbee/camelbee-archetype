#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;

#if( $framework.equals("SPRINGBOOT"))
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import lombok.ToString;

/**
 * OrderItem.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItem {

  private String id;
  private String productId;
  private String productName;
  private Integer quantity;
  private BigDecimal price;
}
#elseif( $framework.equals("QUARKUS"))
import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.Type;
import lombok.Getter;
import lombok.ToString;
import java.math.BigDecimal;

/**
 * OrderConnection.
 */
@Getter
@ToString
@Type("OrderItem")
@Description("Individual item within an order")
public class OrderItem {

  public String id;
  public String productId;
  public String productName;
  public Integer quantity;
  public BigDecimal price;
}

#end
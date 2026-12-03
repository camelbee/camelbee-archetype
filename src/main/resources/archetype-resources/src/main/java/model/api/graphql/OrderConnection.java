#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;

#if( $framework.equals("SPRINGBOOT"))
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * OrderConnection.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderConnection {

  private List<Order> orders;
  private int currentPage;
  private int totalPages;
  private long totalOrders;
  private int pageSize;
  private String nextCursor;
}
#elseif( $framework.equals("QUARKUS"))
import java.util.List;
import lombok.ToString;
import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.Type;

/**
 * OrderConnection.
 */

@ToString
@Type("OrderConnection")
@Description("Paginated list of orders with metadata")
public class OrderConnection {

  public List<Order> orders;
  public Integer currentPage;
  public Integer totalPages;
  public Integer totalOrders;
  public Integer pageSize;
  public String nextCursor;
}
#end

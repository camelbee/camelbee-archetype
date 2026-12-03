#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;


#if( $framework.equals("SPRINGBOOT"))
/**
 * OrderStatus.
 */
#elseif( $framework.equals("QUARKUS"))
import org.eclipse.microprofile.graphql.Enum;
/**
 * OrderStatus.
 */
@Enum("OrderStatus")
#end
public enum OrderStatus {

  PENDING("Pending"),

  CONFIRMED("Confirmed"),

  PROCESSING("Processing"),

  SHIPPED("Shipped"),

  DELIVERED("Delivered"),

  COMPLETED("Completed"),

  CANCELED("Canceled"),

  RETURNED("Returned"),

  FAILED("Failed"),

  ON_HOLD("On Hold");

  private String value;

  OrderStatus(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }

  /**
   * OrderStatus.
   *
   * @param value The Status value.
   * @return OrderStatus.
   */
  public static OrderStatus fromValue(String value) {
    for (OrderStatus b : values()) {
      if (b.value.equalsIgnoreCase(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}

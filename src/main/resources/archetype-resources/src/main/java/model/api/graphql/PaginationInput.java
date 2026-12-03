#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.graphql;

#if( $framework.equals("SPRINGBOOT"))
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * PaginationInput.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PaginationInput {

  @Min(value = 1, message = "Page number must be at least 1")
  private int page = 1;

  @Min(value = 1, message = "Page size must be at least 1")
  private int pageSize = 20;

  private String cursor;
}
#elseif( $framework.equals("QUARKUS"))
    import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.ToString;
import org.eclipse.microprofile.graphql.Input;
import org.eclipse.microprofile.graphql.Name;

/**
 * PaginationInput.
 */

@ToString
@Input("PaginationInput") // Explicitly set the name
@Name("PaginationInput")
@SuppressFBWarnings(value = "UWF_UNWRITTEN_PUBLIC_OR_PROTECTED_FIELD",
    justification = "Fields are set by GraphQL framework via reflection")
public class PaginationInput {

  public Integer page = 1;
  public Integer pageSize = 20;
  public String cursor;
}
#end

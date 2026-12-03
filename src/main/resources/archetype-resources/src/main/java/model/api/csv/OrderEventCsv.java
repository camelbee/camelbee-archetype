#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.csv;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.camel.dataformat.bindy.annotation.CsvRecord;
import org.apache.camel.dataformat.bindy.annotation.DataField;

/**
 * Domain Order.
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
@ToString
@CsvRecord(separator = ",", skipFirstLine = true, generateHeaderColumns = true)
public class OrderEventCsv {

  @DataField(pos = 1)
  private String eventType;

  @DataField(pos = 2)
  private String status;

  @DataField(pos = 3)
  private String error;

  @DataField(pos = 4)
  private String file;

  @DataField(pos = 5)
  private String contentType;

  @DataField(pos = 6)
  private String transactionId;

  @DataField(pos = 7)
  private String payload;


}

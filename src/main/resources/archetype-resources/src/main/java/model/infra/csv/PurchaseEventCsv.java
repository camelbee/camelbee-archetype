#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.infra.csv;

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
public class PurchaseEventCsv {

  @DataField(pos = 1)
  private String contentType;

  @DataField(pos = 2)
  private String timestamp;

  @DataField(pos = 3)
  private String payload;


}
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.jpa.oracle;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Domain Order JPA Entity Object to be used to poll event table.
 */

@Entity
@Table(name = "CAMELBEE_ORDER_EVENTS_OUTBOUND_JPA_RESULT")
@NoArgsConstructor
@Getter
@Setter
@ToString(exclude = "payload")
public class OrderEventResultEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "camelbee_order_event_result_seq")
  @SequenceGenerator(name = "camelbee_order_event_result_seq", sequenceName = "CAMELBEE_ORDER_RESULTS_SEQ_JPA", allocationSize = 1)
  private Long id;

  private String transactionId;

  private Long eventId;

  private String eventType;

  private String status;

  private String error;

  private String contentType;

  @Lob
  private byte[] payload;

  private LocalDateTime createdAt;

  private LocalDateTime processedAt;

  /**
   * The constructor.
   */
  public OrderEventResultEntity(Long eventId, String eventType, String status, String error, String contentType, byte[] payload, LocalDateTime createdAt,
      String transactionId) {
    super();
    this.eventId = eventId;
    this.eventType = eventType;
    this.status = status;
    this.error = error;
    this.contentType = contentType;
    this.payload = payload;
    this.createdAt = createdAt;
    this.transactionId = transactionId;
  }

}

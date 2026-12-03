#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model.api.jpa.postgresql;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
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
@Table(name = "camelbee_order_events_outbound_jpa", schema = "camelbee_user")
@NamedQuery(name = "getOrderEvents",
    query = "select orderEvent from OrderEventEntity orderEvent")
@NoArgsConstructor
@Getter
@Setter
@ToString(exclude = "payload")
public class OrderEventEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "order_event_seq_gen")
  @SequenceGenerator(name = "order_event_seq_gen", sequenceName = "camelbee_order_events_seq_jpa", schema = "camelbee_user", allocationSize = 1)
  private Long id;

  private String transactionId;

  private String eventType;

  private String status;

  private String contentType;

  private byte[] payload;

  private LocalDateTime createdAt;

  /**
   * The constructor.
   */
  public OrderEventEntity(String eventType, String status, String contentType, byte[] payload, LocalDateTime createdAt, String transactionId) {
    super();
    this.eventType = eventType;
    this.status = status;
    this.contentType = contentType;
    this.payload = payload;
    this.createdAt = createdAt;
    this.transactionId = transactionId;
  }

}
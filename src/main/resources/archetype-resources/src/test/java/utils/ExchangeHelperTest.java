#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.support.DefaultExchange;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit test for {@link ExchangeHelper}.
 *
 * @author camelbee
 */
class ExchangeHelperTest {

  private static CamelContext camelContext;

  @BeforeAll
  static void startContext() {
    camelContext = new DefaultCamelContext();
    camelContext.start();
  }

  @AfterAll
  static void stopContext() {
    camelContext.stop();
  }

  private Exchange newExchange() {
    return new DefaultExchange(camelContext);
  }

  @Test
  void extractsTransactionIdFromValidFilename() {
    String id = ExchangeHelper.extractTransactionId(
        "createorder-success-request-779d2950-7f02-440a-a4a3-b36b82ec6c29.json");

    assertEquals("779d2950-7f02-440a-a4a3-b36b82ec6c29", id);
  }

  @Test
  void extractsTransactionIdWhenExtensionHasMultipleDots() {
    String id = ExchangeHelper.extractTransactionId(
        "event-11111111-2222-3333-4444-555555555555.tar.gz");

    assertEquals("11111111-2222-3333-4444-555555555555", id);
  }

  @Test
  void extractTransactionIdRejectsNull() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> ExchangeHelper.extractTransactionId(null));

    assertEquals("Filename cannot be null", ex.getMessage());
  }

  @Test
  void extractTransactionIdRejectsFilenameWithoutUuid() {
    assertThrows(IllegalArgumentException.class,
        () -> ExchangeHelper.extractTransactionId("createorder-request.json"));
  }

  @Test
  void extractTransactionIdRejectsMalformedUuid() {
    assertThrows(IllegalArgumentException.class,
        () -> ExchangeHelper.extractTransactionId("createorder-779d2950-7f02-440a-a4a3.json"));
  }

  @Test
  void normalizeConvertsByteArrayHeaderToString() {
    Exchange exchange = newExchange();
    exchange.getIn().setHeader("transactionId", "abc-123".getBytes(StandardCharsets.UTF_8));

    ExchangeHelper.normalizeTransactionIdHeader(exchange);

    Object header = exchange.getIn().getHeader("transactionId");
    assertInstanceOf(String.class, header);
    assertEquals("abc-123", header);
  }

  @Test
  void normalizeLeavesExchangeUntouchedWhenHeaderAbsent() {
    Exchange exchange = newExchange();

    ExchangeHelper.normalizeTransactionIdHeader(exchange);

    assertNull(exchange.getIn().getHeader("transactionId"));
  }

  @Test
  void fileNameStartsWithMatchesPrefix() {
    Exchange exchange = newExchange();
    exchange.getIn().setHeader(Exchange.FILE_NAME, "createorder-success-request.json");

    assertTrue(ExchangeHelper.fileNameStartsWith(exchange, "createorder"));
  }

  @Test
  void fileNameStartsWithRejectsDifferentPrefix() {
    Exchange exchange = newExchange();
    exchange.getIn().setHeader(Exchange.FILE_NAME, "deleteorder-success-request.json");

    assertFalse(ExchangeHelper.fileNameStartsWith(exchange, "createorder"));
  }

  @Test
  void fileNameStartsWithIsFalseWhenHeaderAbsent() {
    assertFalse(ExchangeHelper.fileNameStartsWith(newExchange(), "createorder"));
  }

  @Test
  void normalizeRejectsNullExchange() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> ExchangeHelper.normalizeTransactionIdHeader(null));

    assertEquals("Exchange cannot be null", ex.getMessage());
  }
}

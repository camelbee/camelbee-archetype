#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ValidationException;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.support.DefaultExchange;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit test for {@link ValidationUtils}.
 *
 * @author camelbee
 */
class ValidationUtilsTest {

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

  private Exchange exchangeWithHeader(String name, Object value) {
    Exchange exchange = new DefaultExchange(camelContext);
    if (value != null) {
      exchange.getIn().setHeader(name, value);
    }
    return exchange;
  }

  // --- validateNumericHeader -------------------------------------------------

  @Test
  void numericHeaderWithinRangePasses() {
    Exchange exchange = exchangeWithHeader("pageSize", "10");

    assertDoesNotThrow(() -> ValidationUtils.validateNumericHeader(exchange, "pageSize", 1, 100));
  }

  @Test
  void numericHeaderAtBoundariesPasses() {
    assertDoesNotThrow(() -> ValidationUtils.validateNumericHeader(
        exchangeWithHeader("pageSize", "1"), "pageSize", 1, 100));
    assertDoesNotThrow(() -> ValidationUtils.validateNumericHeader(
        exchangeWithHeader("pageSize", "100"), "pageSize", 1, 100));
  }

  @Test
  void numericHeaderBelowMinIsRejected() {
    Exchange exchange = exchangeWithHeader("pageSize", "0");

    ValidationException ex = assertThrows(ValidationException.class,
        () -> ValidationUtils.validateNumericHeader(exchange, "pageSize", 1, 100));

    // Camel appends ". Exchange[...]" to a ValidationException message, so match the prefix.
    assertTrue(ex.getMessage().startsWith("pageSize must be between 1 and 100!"));
  }

  @Test
  void numericHeaderAboveMaxIsRejected() {
    Exchange exchange = exchangeWithHeader("pageSize", "101");

    assertThrows(ValidationException.class,
        () -> ValidationUtils.validateNumericHeader(exchange, "pageSize", 1, 100));
  }

  @Test
  void nonNumericHeaderIsRejected() {
    Exchange exchange = exchangeWithHeader("pageSize", "abc");

    ValidationException ex = assertThrows(ValidationException.class,
        () -> ValidationUtils.validateNumericHeader(exchange, "pageSize", 1, 100));

    assertTrue(ex.getMessage().startsWith("pageSize must be a valid integer!"));
  }

  @Test
  void missingNumericHeaderIsRejected() {
    Exchange exchange = exchangeWithHeader("pageSize", null);

    ValidationException ex = assertThrows(ValidationException.class,
        () -> ValidationUtils.validateNumericHeader(exchange, "pageSize", 1, 100));

    assertTrue(ex.getMessage().startsWith("pageSize must be a valid integer!"));
  }

  // --- validateSalesChannel -----------------------------------------------------

  @Test
  void acceptsEveryKnownSalesChannel() {
    for (String channel : new String[] {"ONLINE", "RETAIL", "WHOLESALE", "MCP-AGENT"}) {
      assertDoesNotThrow(() -> ValidationUtils.validateSalesChannel(
          exchangeWithHeader("salesChannel", channel)));
    }
  }

  @Test
  void salesChannelIsCaseInsensitive() {
    assertDoesNotThrow(() -> ValidationUtils.validateSalesChannel(
        exchangeWithHeader("salesChannel", "online")));
  }

  @Test
  void salesChannelIsTrimmedBeforeValidation() {
    assertDoesNotThrow(() -> ValidationUtils.validateSalesChannel(
        exchangeWithHeader("salesChannel", "  RETAIL  ")));
  }

  @Test
  void missingSalesChannelIsRejectedAsEmpty() {
    Exchange exchange = exchangeWithHeader("salesChannel", null);

    ValidationException ex = assertThrows(ValidationException.class,
        () -> ValidationUtils.validateSalesChannel(exchange));

    assertTrue(ex.getMessage().startsWith("Sales channel cannot be empty!"));
  }

  @Test
  void unknownSalesChannelIsRejectedAsInvalid() {
    Exchange exchange = exchangeWithHeader("salesChannel", "TELESALES");

    ValidationException ex = assertThrows(ValidationException.class,
        () -> ValidationUtils.validateSalesChannel(exchange));

    assertTrue(ex.getMessage().startsWith("Invalid sales channel!"));
  }

  @Test
  void blankSalesChannelIsRejectedAsInvalid() {
    Exchange exchange = exchangeWithHeader("salesChannel", "   ");

    ValidationException ex = assertThrows(ValidationException.class,
        () -> ValidationUtils.validateSalesChannel(exchange));

    assertTrue(ex.getMessage().startsWith("Invalid sales channel!"));
  }
}

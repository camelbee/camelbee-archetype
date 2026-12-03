#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.model.domain.Error;
import ${package}.model.domain.Order.StatusEnum;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates test data specifically for the Replace Order operation.
 */
public class ReplaceOrderDomainTestDataProducer extends BaseDomainTestDataProducer {

  // Request scenario name constants
  public static final class RequestScenarios {

    public static final String REPLACE_ORDER_SUCCESS_ID_FORMAT = "replaceorder-success-orderid-%d-request";
    public static final String REPLACE_ORDER_ERROR_REST_400 = "replaceorder-backend-error-rest-400-request";
    public static final String REPLACE_ORDER_ERROR_REST_404 = "replaceorder-backend-error-rest-404-request";
    public static final String REPLACE_ORDER_ERROR_REST_500 = "replaceorder-backend-error-rest-500-request";
    public static final String REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR = "replaceorder-backend-error-soap-clienterror-500-request";
    public static final String REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR = "replaceorder-backend-error-soap-servererror-500-request";
    public static final String REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT = "replaceorder-backend-error-grpc-invalidargument-request";
    public static final String REPLACE_ORDER_ERROR_GRPC_NOTFOUND = "replaceorder-backend-error-grpc-notfound-request";
    public static final String REPLACE_ORDER_ERROR_GRPC_INTERNAL = "replaceorder-backend-error-grpc-internal-request";
    public static final String REPLACE_ORDER_ERROR_NO_ITEMS = "replaceorder-interface-noorderitems-error-400-request";
  }

  // Response scenario name constants
  public static final class ResponseScenarios {

    public static final String REPLACE_PURCHASE_SUCCESS = "replacepurchase-success-response";
    public static final String REPLACE_PURCHASE_ERROR = "replacepurchase-error-response";
  }

  /**
   * Generates test data for replace order requests.
   */
  public static List<RequestResponseScenario> generateReplaceOrderRequests() {
    List<RequestResponseScenario> orders = new ArrayList<>();

    for (int i = 1; i < 5; i++) {
      RequestResponseScenario successScenario = RequestResponseScenario.builder()
          .name(String.format(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT, i))
          .order(generateOrder(String.valueOf(i), StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "10", "Product10",
              1, null, null))
          .transactionId(TXID_FOR_SUCCESS).build();

      orders.add(successScenario);
    }

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_REST_400).order(
        generateOrder("7", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "40", "Product40",
            1, null, null)).transactionId(TXID_FOR_REST_400_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_REST_404).order(
        generateOrder("7", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "50", "Product50",
            1, null, null)).transactionId(TXID_FOR_REST_404_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_REST_500).order(
        generateOrder("7", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "60", "Product60",
            1, null, null)).transactionId(TXID_FOR_REST_500_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR).order(
        generateOrder("6", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "70", "Product70",
            1, null, null)).transactionId(TXID_FOR_SOAP_CLIENT_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR).order(
        generateOrder("6", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "80", "Product80",
            1, null, null)).transactionId(TXID_FOR_SOAP_SERVER_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT).order(
        generateOrder("7", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "40", "Product40",
            1, null, null)).transactionId(TXID_FOR_GRPC_INVALIDARGUMENT_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND).order(
        generateOrder("7", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "50", "Product50",
            1, null, null)).transactionId(TXID_FOR_GRPC_NOTFOUND_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL).order(
        generateOrder("7", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "60", "Product60",
            1, null, null)).transactionId(TXID_FOR_GRPC_INTERNAL_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS).order(
        generateOrder("9", StatusEnum.PENDING, ONLINE_CHANNEL, 0, true, null, null,
            1, null, null)).transactionId(TXID_FOR_SUCCESS).build());

    return orders;
  }

  /**
   * Generates test data for successful replace order responses.
   */
  public static List<RequestResponseScenario> generateReplaceOrderForPurchaseResponses() {
    List<RequestResponseScenario> orders = new ArrayList<>();

    orders.add(RequestResponseScenario.builder().name(ResponseScenarios.REPLACE_PURCHASE_SUCCESS).order(
        generateOrder("1", StatusEnum.PENDING, ONLINE_CHANNEL, 10, true, "10", "Product10",
            1, LocalDate.now(), OffsetDateTime.now())).build());

    return orders;
  }

  /**
   * Generates test data for error responses when replacing orders.
   */
  public static List<RequestResponseScenario> generateReplaceOrderErrorForPurchaseErrorResponse() {
    List<RequestResponseScenario> errors = new ArrayList<>();

    errors.add(RequestResponseScenario.builder().name(ResponseScenarios.REPLACE_PURCHASE_ERROR)
        .error(new Error("0002", "Purchase Api replacepurchase error message!"))
        .build());

    return errors;
  }
}
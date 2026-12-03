#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.model.domain.Error;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates test data specifically for the Delete Order operation.
 */
public class DeleteOrderDomainTestDataProducer extends BaseDomainTestDataProducer {

  // Request scenario name constants
  public static final class RequestScenarios {

    public static final String DELETE_ORDER_SUCCESS_ID_1 = "deleteorder-success-orderid-1-request";
    public static final String DELETE_ORDER_SUCCESS_ID_2 = "deleteorder-success-orderid-2-request";
    public static final String DELETE_ORDER_SUCCESS_ID_3 = "deleteorder-success-orderid-3-request";
    public static final String DELETE_ORDER_SUCCESS_ID_4 = "deleteorder-success-orderid-4-request";
    public static final String DELETE_ORDER_ERROR_REST_400 = "deleteorder-backend-error-rest-400-request";
    public static final String DELETE_ORDER_ERROR_REST_404 = "deleteorder-backend-error-rest-404-request";
    public static final String DELETE_ORDER_ERROR_REST_500 = "deleteorder-backend-error-rest-500-request";
    public static final String DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR = "deleteorder-backend-error-soap-clienterror-500-request";
    public static final String DELETE_ORDER_ERROR_SOAP_SERVER_ERROR = "deleteorder-backend-error-soap-servererror-500-request";
    public static final String DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT = "deleteorder-backend-error-grpc-invalidargument-request";
    public static final String DELETE_ORDER_ERROR_GRPC_NOTFOUND = "deleteorder-backend-error-grpc-notfound-request";
    public static final String DELETE_ORDER_ERROR_GRPC_INTERNAL = "deleteorder-backend-error-grpc-internal-request";
    public static final String DELETE_ORDER_ERROR_NULL_ID = "deleteorder-interface-nullorderid-error-400-request";
  }

  // Response scenario name constants
  public static final class ResponseScenarios {

    public static final String DELETE_ORDER_ERROR = "deleteorder-error-response";
  }

  /**
   * Generates test data for delete order requests.
   */
  public static List<RequestResponseScenario> generateDeleteOrderRequests() {
    List<RequestResponseScenario> orders = new ArrayList<>();

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1).order(
        generateOrder("1", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SUCCESS).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2).order(
        generateOrder("2", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SUCCESS).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3).order(
        generateOrder("3", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SUCCESS).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4).order(
        generateOrder("4", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SUCCESS).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_REST_400).order(
        generateOrder("5", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_REST_400_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_REST_404).order(
        generateOrder("6", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_REST_404_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_REST_500).order(
        generateOrder("7", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_REST_500_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR).order(
        generateOrder("8", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SOAP_CLIENT_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR).order(
        generateOrder("9", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SOAP_SERVER_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT).order(
        generateOrder("5", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_GRPC_INVALIDARGUMENT_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND).order(
        generateOrder("6", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_GRPC_NOTFOUND_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL).order(
        generateOrder("7", null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_GRPC_INTERNAL_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID).order(
        generateOrder(null, null, ONLINE_CHANNEL, 0, false, null, null,
            0, null, null)).transactionId(TXID_FOR_SUCCESS).build());

    return orders;
  }

  /**
   * Generates test data for error responses when deleting orders.
   */
  public static List<RequestResponseScenario> generateDeleteOrderErrorForPurchaseErrorResponse() {
    List<RequestResponseScenario> errors = new ArrayList<>();

    errors.add(RequestResponseScenario.builder().name(ResponseScenarios.DELETE_ORDER_ERROR)
        .error(new Error("0002", "Purchase Api deleteorder error message!")).build());

    return errors;
  }
}
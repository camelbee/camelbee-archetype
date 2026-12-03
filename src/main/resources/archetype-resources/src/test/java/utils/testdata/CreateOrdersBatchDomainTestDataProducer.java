#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.model.domain.Order.StatusEnum;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates test data specifically for the Create Orders Batch operation.
 */
public class CreateOrdersBatchDomainTestDataProducer extends BaseDomainTestDataProducer {

  // Request scenario name constants
  public static final class RequestScenarios {

    public static final String CREATE_ORDERS_BATCH_SUCCESS = "createordersbatch-success-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_REST_400 = "createordersbatch-backend-error-rest-400-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_REST_404 = "createordersbatch-backend-error-rest-404-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_REST_500 = "createordersbatch-backend-error-rest-500-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR = "createordersbatch-backend-error-soap-clienterror-500-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR = "createordersbatch-backend-error-soap-servererror-500-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT = "createordersbatch-backend-error-grpc-invalidargument-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND = "createordersbatch-backend-error-grpc-notfound-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL = "createordersbatch-backend-error-grpc-internal-request";
    public static final String CREATE_ORDERS_BATCH_ERROR_NO_ITEMS = "createordersbatch-interface-noorderitems-error-400-request";
  }

  /**
   * Generates test data for batch order creation requests.
   */
  public static List<RequestResponseScenario> generateCreateOrdersRequests() {
    List<RequestResponseScenario> orders = new ArrayList<>();

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_SUCCESS).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "40", "Product40",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_REST_400_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "50", "Product50",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_REST_404_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "60", "Product60",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_REST_500_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "70", "Product70",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_SOAP_CLIENT_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "80", "Product80",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_SOAP_SERVER_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "40", "Product40",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_GRPC_INVALIDARGUMENT_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "50", "Product50",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_GRPC_NOTFOUND_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 2, false, "60", "Product60",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_GRPC_INTERNAL_ERROR).build());

    orders.add(RequestResponseScenario.builder().name(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS).orders(
        List.of(
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 0, false, null, null,
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null),
            generateOrder("", StatusEnum.PENDING, ONLINE_CHANNEL, 10, false, "10", "Product10",
                1, null, null))).transactionId(TXID_FOR_SUCCESS).build());

    return orders;
  }
}
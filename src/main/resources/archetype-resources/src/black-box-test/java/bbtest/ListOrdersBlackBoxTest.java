#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest;

import ${package}.utils.DataVerifier;
import ${package}.utils.DataSeeder;

import static org.assertj.core.api.Assertions.assertThat;
#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ListOrdersBlackBoxTest extends BlackBoxTest {

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected DataVerifier dataVerifier = new DataVerifier();
  protected DataSeeder dataSeeder = new DataSeeder();
  /** Cursor for NoSQL cursor-based pagination (chained across parameterized test invocations). */
  protected String lastNextCursor = "";

  @AfterAll
  void closeConnections() {
    dataVerifier.close();
    dataSeeder.close();
  }

#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
  protected static WireMock wireMock;
  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendRestOperations.contains("LSO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end

  protected void setupListOrdersSuccessScenario() throws Exception {
#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
    wireMock.resetRequests();
#end
    dataSeeder.resetData();
  }

  protected void validateListOrdersSuccessScenario(int expectedOrders) throws Exception {
#if($backendRestOperations.contains("LSO"))
    wireMock.verify(getRequestedFor(urlPathEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("LSO"))
    wireMock.verify(postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end

#if($backendGrpcOperations.contains("LSO"))
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases")));
#end
  }

  protected void setupListOrdersErrorScenario() throws Exception {
#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
    wireMock.resetRequests();
#end
  }

  /**
   * Generic error scenario validation — used by non-REST interface tests.
   */
  protected void validateListOrdersErrorScenario() throws Exception {
    // List is read-only; no persistence to verify.
  }

  /**
   * Validates that backends did NOT receive any request during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateListOrdersBadRequestScenario() throws Exception {
#if($backendRestOperations.contains("LSO"))
    wireMock.verify(0, getRequestedFor(urlPathEqualTo(purchaseRestApiUri)));
#end
#if($backendSoapOperations.contains("LSO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end
#if($backendGrpcOperations.contains("LSO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases")));
#end
  }

#if($backendRestOperations.contains("LSO"))
  /**
   * Validates the error scenario when the REST backend returned an error.
   * REST backend was called but returned error; SOAP and GRPC should NOT have been called.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    wireMock.verify(1, getRequestedFor(urlPathEqualTo(purchaseRestApiUri)));

#if($backendSoapOperations.contains("LSO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end
#if($backendGrpcOperations.contains("LSO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases")));
#end
  }
#end

#if($backendSoapOperations.contains("LSO"))
  /**
   * Validates the error scenario when the SOAP backend returned a fault.
   * REST was called successfully; SOAP returned fault; GRPC should NOT have been called.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("LSO"))
    wireMock.verify(1, getRequestedFor(urlPathEqualTo(purchaseRestApiUri)));
#end

    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchase-service-soap")));

#if($backendGrpcOperations.contains("LSO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases")));
#end
  }
#end

#if($backendGrpcOperations.contains("LSO"))
  /**
   * Validates the error scenario when the GRPC backend returned an error.
   * REST and SOAP were called successfully; GRPC returned error.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("LSO"))
    wireMock.verify(1, getRequestedFor(urlPathEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("LSO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases")));
  }
#end

  /**
   * Validates that no data was persisted — List is read-only so this is a no-op.
   */
  protected void validateNoDataPersisted() throws Exception {
    // List is read-only; no persistence to verify.
  }

}

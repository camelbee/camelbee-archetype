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
#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GetOrderBlackBoxTest extends BlackBoxTest {

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected DataVerifier dataVerifier = new DataVerifier();
  protected DataSeeder dataSeeder = new DataSeeder();

  @AfterAll
  void closeConnections() {
    dataVerifier.close();
    dataSeeder.close();
  }

#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
  protected static WireMock wireMock;
  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendRestOperations.contains("GEO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end

  protected void setupGetOrderSuccessScenario() throws Exception {
#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
    wireMock.resetRequests();
#end
    dataSeeder.resetData();
  }

  protected void validateGetOrderSuccessScenario() throws Exception {
#if($backendRestOperations.contains("GEO"))
    wireMock.verify(getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("GEO"))
    wireMock.verify(postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end

#if($backendGrpcOperations.contains("GEO"))
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
#end
  }

  protected void setupGetOrderErrorScenario() throws Exception {
#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
    wireMock.resetRequests();
#end
  }

  /**
   * Generic error scenario validation — used by non-REST interface tests.
   */
  protected void validateGetOrderErrorScenario() throws Exception {
    // Get is read-only; no persistence to verify.
  }

  /**
   * Validates the "not found" scenario — backend IS called but entity doesn't exist.
   * When REST backend is present, it fails first and subsequent backends (SOAP, GRPC) are NOT called.
   * When GRPC is the first/only WireMock backend, it IS called and returns NOT_FOUND.
   */
  protected void validateGetOrderNotFoundScenario() throws Exception {
#if($backendRestOperations.contains("GEO"))
    wireMock.verify(1, getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end
#if($backendSoapOperations.contains("GEO"))
#if($backendRestOperations.contains("GEO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#else
    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end
#end
#if($backendGrpcOperations.contains("GEO"))
#if($backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
#else
    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
#end
#end
  }

  /**
   * Validates that backends did NOT receive any request during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateGetOrderBadRequestScenario() throws Exception {
#if($backendRestOperations.contains("GEO"))
    wireMock.verify(0, getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end
#if($backendSoapOperations.contains("GEO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end
#if($backendGrpcOperations.contains("GEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
#end
  }

#if($backendRestOperations.contains("GEO"))
  /**
   * Validates the error scenario when the REST backend returned an error.
   * REST backend was called but returned error; SOAP and GRPC should NOT have been called.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    wireMock.verify(1, getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));

#if($backendSoapOperations.contains("GEO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end
#if($backendGrpcOperations.contains("GEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
#end
  }
#end

#if($backendSoapOperations.contains("GEO"))
  /**
   * Validates the error scenario when the SOAP backend returned a fault.
   * REST was called successfully; SOAP returned fault; GRPC should NOT have been called.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("GEO"))
    wireMock.verify(1, getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchase-service-soap")));

#if($backendGrpcOperations.contains("GEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
#end
  }
#end

#if($backendGrpcOperations.contains("GEO"))
  /**
   * Validates the error scenario when the GRPC backend returned an error.
   * REST and SOAP were called successfully; GRPC returned error.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("GEO"))
    wireMock.verify(1, getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("GEO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchase-service-soap")));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase")));
  }
#end

  /**
   * Validates that no data was persisted — Get is read-only so this is a no-op.
   */
  protected void validateNoDataPersisted() throws Exception {
    // Get is read-only; no persistence to verify.
  }

}

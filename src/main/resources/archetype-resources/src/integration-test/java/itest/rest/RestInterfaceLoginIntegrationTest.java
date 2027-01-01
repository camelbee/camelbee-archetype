#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.rest;

import static ${package}.utils.testdata.BaseDomainTestDataProducer.TXID_FOR_SUCCESS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import ${package}.itest.CreateOrderIntegrationTest;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.apache.camel.builder.NotifyBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
#if( $framework.equals("QUARKUS"))
import ${package}.itest.IntegrationTestProfile;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
#end

/**
 * Integration test for the login of the REST interface: an order is only created with a valid token and the right role.
 */
#if( $framework.equals("SPRINGBOOT"))
class RestInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class RestInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#end

  private static final int UNAUTHORIZED = 401;
  private static final int FORBIDDEN = 403;

  @BeforeAll
  public void setup() throws Exception {
    super.setup();
  }

  @Test
  void given_ValidToken_When_CreatingAnOrder_Then_OrderIsCreated() throws Exception {
    setupCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS);
    NotifyBuilder createdOrders = watchCreatedOrders();

    assertThat(createOrder(obtainAccessToken(CLIENT_ID, CLIENT_SECRET))).isBetween(200, 299);

    assertThat(createdOrders.matches(15, TimeUnit.SECONDS)).isTrue();
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
        validateCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS));
  }

  @Test
  void given_NoToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(null, UNAUTHORIZED);
  }

  @Test
  void given_WrongToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused("wrong-token", UNAUTHORIZED);
  }

  @Test
  void given_TokenWithWrongSignature_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(tokenWithWrongSignature(), UNAUTHORIZED);
  }

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_AccessIsDenied() throws Exception {
    assertRefused(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET), FORBIDDEN);
  }

  private void assertRefused(String token, int status) throws Exception {
    NotifyBuilder createdOrders = watchCreatedOrders();

    assertThat(createOrder(token)).isEqualTo(status);

    assertNoOrderCreated(createdOrders);
  }

  private int createOrder(String token) throws Exception {
#if($interfaceRestDetails.contains("JSON"))
    String contentType = "application/json";
    String file = "json/createorder/createorder-success-request.json";
#elseif($interfaceRestDetails.contains("XML"))
    String contentType = "application/xml";
    String file = "xml/createorder/createorder-success-request.xml";
#elseif($interfaceRestDetails.contains("PROTO"))
    String contentType = "application/x-protobuf";
    String file = "proto/createorder/createorder-success-request.pb";
#elseif($interfaceRestDetails.contains("AVRO"))
    String contentType = "avro/binary";
    String file = "avro/createorder/createorder-success-request.avro";
#end
    String port = camelContext.resolvePropertyPlaceholders(
#if( $framework.equals("SPRINGBOOT"))
        "{{local.server.port}}");
#elseif( $framework.equals("QUARKUS"))
        "{{quarkus.http.test-port}}");
#end
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/camelbee-service/orders"))
        .header("Content-Type", contentType)
        .header("Accept", contentType)
        .header("transactionId", TXID_FOR_SUCCESS)
        .POST(HttpRequest.BodyPublishers.ofByteArray(readResourceBinary(BASE_PATH_API + file)));
    if (token != null) {
      request.header("Authorization", "Bearer " + token);
    }
    try (HttpClient client = HttpClient.newHttpClient()) {
      return client.send(request.build(), BodyHandlers.discarding()).statusCode();
    }
  }
}

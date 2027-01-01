#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.graphql;

import static ${package}.utils.testdata.BaseDomainTestDataProducer.TXID_FOR_SUCCESS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import tools.jackson.databind.JsonNode;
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
 * Integration test for the login of the GraphQL interface: an order is only created with a valid token and the right role.
 * GraphQL answers with status 200 and an error in the body.
 */
#if( $framework.equals("SPRINGBOOT"))
class GraphqlInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GraphqlInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#end

  private static final String INVALID_TOKEN = "ERROR-JWT-001";
  private static final String VALIDATION_FAILED = "ERROR-JWT-002";
  private static final String ACCESS_DENIED = "ERROR-JWT-005";

  @BeforeAll
  public void setup() throws Exception {
    super.setup();
  }

  @Test
  void given_ValidToken_When_CreatingAnOrder_Then_OrderIsCreated() throws Exception {
    setupCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS);
    NotifyBuilder createdOrders = watchCreatedOrders();

    assertThat(createOrder(obtainAccessToken(CLIENT_ID, CLIENT_SECRET)).path("errors").isEmpty()).isTrue();

    assertThat(createdOrders.matches(15, TimeUnit.SECONDS)).isTrue();
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
        validateCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS));
  }

  @Test
  void given_NoToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(null, INVALID_TOKEN);
  }

  @Test
  void given_WrongToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused("wrong-token", VALIDATION_FAILED);
  }

  @Test
  void given_TokenWithWrongSignature_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(tokenWithWrongSignature(), VALIDATION_FAILED);
  }

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_AccessIsDenied() throws Exception {
    assertRefused(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET), ACCESS_DENIED);
  }

  private void assertRefused(String token, String errorCode) throws Exception {
    NotifyBuilder createdOrders = watchCreatedOrders();

    JsonNode response = createOrder(token);

    assertThat(response.at("/errors/0/extensions/errorCode").asString()).isEqualTo(errorCode);
    assertNoOrderCreated(createdOrders);
  }

  private JsonNode createOrder(String token) throws Exception {
    String port = camelContext.resolvePropertyPlaceholders(
#if( $framework.equals("SPRINGBOOT"))
        "{{local.server.port}}");
#elseif( $framework.equals("QUARKUS"))
        "{{quarkus.http.test-port}}");
#end
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/graphql"))
        .header("Content-Type", "application/json")
        .header("Accept", "application/json")
        .header("transactionId", TXID_FOR_SUCCESS)
        .POST(HttpRequest.BodyPublishers.ofString(
            readResource(BASE_PATH_API + "graphql/createorder/createorder-success-request.json")));
    if (token != null) {
      request.header("Authorization", "Bearer " + token);
    }
    try (HttpClient client = HttpClient.newHttpClient()) {
      return getObjectMapper().readTree(client.send(request.build(), BodyHandlers.ofString()).body());
    }
  }
}

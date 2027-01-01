#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.graphql;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import ${package}.bbtest.BlackBoxTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

/**
 * Black-box test for the login of the GraphQL interface: an order is only created with a valid token and the right role.
 * GraphQL answers with status 200 and an error in the body.
 */
public class GraphqlInterfaceLoginBlackBoxTest extends BlackBoxTest {

  private static final String GRAPHQL_URL = "/graphql";
  private static final String INVALID_TOKEN = "ERROR-JWT-001";
  private static final String VALIDATION_FAILED = "ERROR-JWT-002";
  private static final String ACCESS_DENIED = "ERROR-JWT-005";

  @Test
  void given_NoToken_When_CreatingAnOrder_Then_Refused() {
    assertRefused(null, INVALID_TOKEN);
  }

  @Test
  void given_WrongToken_When_CreatingAnOrder_Then_Refused() {
    assertRefused("wrong-token", VALIDATION_FAILED);
  }

  @Test
  void given_TokenWithWrongSignature_When_CreatingAnOrder_Then_Refused() {
    assertRefused(tokenWithWrongSignature(), VALIDATION_FAILED);
  }

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_AccessIsDenied() {
    assertRefused(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET), ACCESS_DENIED);
  }

  private void assertRefused(String token, String errorCode) {
    var request = given()
        .contentType(ContentType.JSON)
        .accept(ContentType.JSON)
        .header("transactionId", TXID_FOR_SUCCESS)
        .body(readResource("/data/inttest/api/graphql/createorder/createorder-success-request.json"));
    if (token != null) {
      request.header("Authorization", "Bearer " + token);
    }

    var response = request.when().post(GRAPHQL_URL).jsonPath();

    assertThat(response.getString("errors[0].extensions.errorCode")).isEqualTo(errorCode);
    assertThat(response.getString("data.createOrder")).isNull();
  }
}

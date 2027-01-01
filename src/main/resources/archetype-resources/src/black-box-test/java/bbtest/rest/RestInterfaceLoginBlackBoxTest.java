#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.rest;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import ${package}.bbtest.BlackBoxTest;
import org.junit.jupiter.api.Test;

/**
 * Black-box test for the login of the REST interface: an order is only created with a valid token and the right role.
 */
public class RestInterfaceLoginBlackBoxTest extends BlackBoxTest {

  private static final String ORDER_BASE_URL = "/camelbee-service/orders";
  private static final int UNAUTHORIZED = 401;
  private static final int FORBIDDEN = 403;

  @Test
  void given_NoToken_When_CreatingAnOrder_Then_Unauthorized() {
    assertThat(createOrder(null)).isEqualTo(UNAUTHORIZED);
  }

  @Test
  void given_WrongToken_When_CreatingAnOrder_Then_Unauthorized() {
    assertThat(createOrder("wrong-token")).isEqualTo(UNAUTHORIZED);
  }

  @Test
  void given_TokenWithWrongSignature_When_CreatingAnOrder_Then_Unauthorized() {
    assertThat(createOrder(tokenWithWrongSignature())).isEqualTo(UNAUTHORIZED);
  }

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_Forbidden() {
    assertThat(createOrder(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET))).isEqualTo(FORBIDDEN);
  }

  private int createOrder(String token) {
    var request = given().header("transactionId", TXID_FOR_SUCCESS);
    if (token != null) {
      request.header("Authorization", "Bearer " + token);
    }
#if($interfaceRestDetails.contains("JSON"))
    request.contentType("application/json").accept("application/json")
        .body(readResource("/data/inttest/api/json/createorder/createorder-success-request.json"));
#elseif($interfaceRestDetails.contains("XML"))
    request.contentType("application/xml").accept("application/xml")
        .body(readResource("/data/inttest/api/xml/createorder/createorder-success-request.xml"));
#elseif($interfaceRestDetails.contains("PROTO"))
    request.contentType("application/x-protobuf").accept("application/x-protobuf")
        .body(readResourceBinary("/data/inttest/api/proto/createorder/createorder-success-request.pb"));
#elseif($interfaceRestDetails.contains("AVRO"))
    request.contentType("avro/binary").accept("avro/binary")
        .body(readResourceBinary("/data/inttest/api/avro/createorder/createorder-success-request.avro"));
#end
    return request.when().post(ORDER_BASE_URL).statusCode();
  }
}

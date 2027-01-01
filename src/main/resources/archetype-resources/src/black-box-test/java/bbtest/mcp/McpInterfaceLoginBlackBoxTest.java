#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.bbtest.BlackBoxTest;
import ${package}.utils.clients.McpTestClient;
import org.junit.jupiter.api.Test;

/**
 * Black-box test for the login of the MCP interface: a tool only works with a valid token and the right role.
 */
public class McpInterfaceLoginBlackBoxTest extends BlackBoxTest {

  private static final String INVALID_TOKEN = "Invalid authentication token";
  private static final String VALIDATION_FAILED = "Authentication token validation failed";
  private static final String ACCESS_DENIED = "Access denied";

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

  private void assertRefused(String token, String message) {
    var mcpClient = new McpTestClient(token);
    try {
      var result = mcpClient.callToolWithOrderNamed("createOrder", "order",
          "/data/inttest/api/mcp/createorder/createorder-success-request.json", TXID_FOR_SUCCESS);

      assertThat(result.isError()).isTrue();
      assertThat(result.content().toString()).contains(message);
    } finally {
      mcpClient.close();
    }
  }
}

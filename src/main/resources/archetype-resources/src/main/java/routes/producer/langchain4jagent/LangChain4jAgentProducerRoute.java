#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "LANGCHAIN4JAGENT")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.langchain4jagent;

import org.apache.camel.builder.RouteBuilder;
import ${package}.constants.Constants;
import ${package}.model.domain.Order;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * LangChain4j Agent Route.
 *
 * <p>The {@code CRO} (CreateOrder) path is a scaffold demonstrating a single request/response agent
 * invocation — the natural shape for a stateless reasoning call. Repurpose this route's prompt-building
 * step for a real chat/enrichment flow; the agent bean itself (chat model, optional RAG, optional MCP
 * tool-calling) is configured in {@code LangChain4jAgentConfig}.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
public class LangChain4jAgentProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderLangchain4jagent").routeId("createOrderLangchain4jagentRoute")
        .process(e -> {
          // The component wants an AiAgentBody; a String body is converted to one (user message)
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          e.getIn().setBody("A new order was created: " + order + ". Briefly acknowledge it in one sentence.");
        })
        .to("langchain4j-agent:camelbeeAgent?agent=${symbol_pound}langchain4jAgent"
#if($backendDetails.contains("MCP"))
            + "&mcpServer.camelbee.transportType=streamableHttp&mcpServer.camelbee.url={{${serviceName.toLowerCase()}.langchain4jagent.mcp.url}}"
#end
            )
        .process(e -> {
          // Demo response shape: keep the original Order, carry the agent's text reply as a header
          // so integration/black-box tests can assert on it without changing the Order contract.
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          e.getIn().setHeader("agentReply", e.getIn().getBody(String.class));
          e.getIn().setBody(order);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
    // CPD-ON
#end
  }
}

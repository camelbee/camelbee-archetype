#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.mapper.api.GraphqlOrderMapper;
import ${package}.mapper.api.GraphqlOrderMapperImpl;
import ${package}.model.api.graphql.Order;
import lombok.SneakyThrows;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates GraphQL mutations and queries for test scenarios in JSON format.
 */
public class GraphqlOrderDataProducerApi {

  GraphqlOrderMapper graphqlOrderMapper = new GraphqlOrderMapperImpl();

  public static void main(String[] args) {
    new GraphqlOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($interfaceGraphqlOperations.contains("CRO"))
    generateCreateOrderMutations();
#end
#if($interfaceGraphqlOperations.contains("CRB"))
    generateCreateOrdersBatchMutations();
#end
#if($interfaceGraphqlOperations.contains("DEO"))
    generateDeleteOrderMutations();
#end
#if($interfaceGraphqlOperations.contains("REO"))
    generateReplaceOrderMutations();
#end
#if($interfaceGraphqlOperations.contains("UPO"))
    generateUpdateOrderMutations();
#end
#if($interfaceGraphqlOperations.contains("GEO"))
    generateGetOrderQueries();
#end
#if($interfaceGraphqlOperations.contains("LSO"))
    generateListOrderQueries();
#end
  }

#if($interfaceGraphqlOperations.contains("CRO"))
  private void generateCreateOrderMutations() {
    List<RequestResponseScenario> scenarios = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();
    scenarios.forEach(s -> {
      Order order = graphqlOrderMapper.domainToGraphqlOrder(s.getOrder());
      String mutation = GraphQLMutationBuilder.buildCreateOrderMutation(order);
      writeMutationToFile("createorder", s.getName(), mutation);
    });
  }
#end

#if($interfaceGraphqlOperations.contains("CRB"))
  private void generateCreateOrdersBatchMutations() {
    List<RequestResponseScenario> scenarios = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();
    scenarios.forEach(s -> {
      List<Order> orders = s.getOrders().stream().map(graphqlOrderMapper::domainToGraphqlOrder).toList();
      String mutation = GraphQLMutationBuilder.buildCreateOrdersBatchMutation(orders);
      writeMutationToFile("createordersbatch", s.getName(), mutation);
    });
  }
#end

#if($interfaceGraphqlOperations.contains("DEO"))
  private void generateDeleteOrderMutations() {
    List<RequestResponseScenario> scenarios = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();
    scenarios.forEach(s -> {
      Order order = graphqlOrderMapper.domainToGraphqlOrder(s.getOrder());
      String mutation = GraphQLMutationBuilder.buildDeleteOrderMutation(order.getId(), order.getSalesChannel());
      writeMutationToFile("deleteorder", s.getName(), mutation);
    });
  }
#end

#if($interfaceGraphqlOperations.contains("REO"))
  private void generateReplaceOrderMutations() {
    List<RequestResponseScenario> scenarios = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();
    scenarios.forEach(s -> {
      Order order = graphqlOrderMapper.domainToGraphqlOrder(s.getOrder());
      String mutation = GraphQLMutationBuilder.buildReplaceOrderMutation(order);
      writeMutationToFile("replaceorder", s.getName(), mutation);
    });
  }
#end

#if($interfaceGraphqlOperations.contains("UPO"))
  private void generateUpdateOrderMutations() {
    List<RequestResponseScenario> scenarios = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();
    scenarios.forEach(s -> {
      Order order = graphqlOrderMapper.domainToGraphqlOrder(s.getOrder());
      String mutation = GraphQLMutationBuilder.buildUpdateOrderMutation(order);
      writeMutationToFile("updateorder", s.getName(), mutation);
    });
  }
#end

#if($interfaceGraphqlOperations.contains("GEO"))
  private void generateGetOrderQueries() {
    List<RequestResponseScenario> scenarios = GetOrderDomainTestDataProducer.generateGetOrderRequests();
    scenarios.forEach(s -> {
      Order order = graphqlOrderMapper.domainToGraphqlOrder(s.getOrder());

      Map<String, Object> graphqlRequest = new HashMap<>();
      String query = """
          query GetOrder($id: String!, $salesChannel: String!) {
            order(id: $id, salesChannel: $salesChannel) {
              id
              salesChannel
              status
              orderDate
              lastUpdateTimestamp
              items {
                id
                productId
                productName
                quantity
                price
              }
            }
          }""";

      Map<String, Object> variables = new HashMap<>();
      variables.put("id", order.getId());
      variables.put("salesChannel", order.getSalesChannel());

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        ObjectMapper prettyMapper = new ObjectMapper();
        prettyMapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
        String jsonContent = prettyMapper.writeValueAsString(graphqlRequest);
        writeMutationToFile("getorder", s.getName(), jsonContent);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    });
  }
#end

#if($interfaceGraphqlOperations.contains("LSO"))
  private void generateListOrderQueries() {
    List<RequestResponseScenario> scenarios = ListOrdersDomainTestDataProducer.generateListOrdersRequests();

    scenarios.forEach(s -> {
      Map<String, Object> graphqlRequest = new HashMap<>();
      String query = """
          query ListOrders($salesChannel: String!, $page: Int!, $pageSize: Int!, $cursor: String) {
            orders(salesChannel: $salesChannel, pagination: { page: $page, pageSize: $pageSize, cursor: $cursor }) {
              orders {
                id
                salesChannel
                status
                orderDate
                lastUpdateTimestamp
                items {
                  id
                  productId
                  productName
                  quantity
                  price
                }
              }
              currentPage
              totalPages
              totalOrders
              pageSize
              nextCursor
            }
          }""";

      Map<String, Object> variables = new HashMap<>();

      // Get salesChannel from the scenario's order, with fallback
      String salesChannel = "DEFAULT";
      if (s.getOrder() != null && s.getOrder().getSalesChannel() != null) {
        salesChannel = s.getOrder().getSalesChannel();
      }

      variables.put("salesChannel", salesChannel);
      variables.put("page", s.getPage() != null ? Integer.parseInt(s.getPage()) : 1);
      variables.put("pageSize", s.getPageSize() != null ? Integer.parseInt(s.getPageSize()) : 20);

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        ObjectMapper prettyMapper = new ObjectMapper();
        prettyMapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
        String jsonContent = prettyMapper.writeValueAsString(graphqlRequest);
        writeMutationToFile("listorders", s.getName(), jsonContent);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    });
  }
#end

  @SneakyThrows
  public void writeMutationToFile(String folder, String fileName, String graphqlContent) {
    String fullFolderPath = "src/integration-test/resources/data/inttest/api/graphql/" + folder;
    Files.createDirectories(Paths.get(fullFolderPath));
    try (FileOutputStream out = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      out.write(graphqlContent.getBytes());
      System.out.printf("GraphQL JSON written to %s/%s.json%n", folder, fileName);
    }
  }

#if($interfaceGraphqlOperations.contains("CRO") || $interfaceGraphqlOperations.contains("CRB") || $interfaceGraphqlOperations.contains("DEO") || $interfaceGraphqlOperations.contains("REO") || $interfaceGraphqlOperations.contains("UPO"))
  public static class GraphQLMutationBuilder {

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
      mapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
    }

#if($interfaceGraphqlOperations.contains("CRO"))
    public static String buildCreateOrderMutation(Order order) {
      Map<String, Object> graphqlRequest = new HashMap<>();

      String query = """
          mutation CreateOrder($order: OrderInput!) {
            createOrder(order: $order) {
              id
              salesChannel
              status
              orderDate
              lastUpdateTimestamp
              items {
                id
                productId
                productName
                quantity
                price
              }
            }
          }""";

      Map<String, Object> variables = new HashMap<>();
      variables.put("order", convertOrderToVariables(order));

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        return mapper.writeValueAsString(graphqlRequest);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    }
#end

#if($interfaceGraphqlOperations.contains("CRB"))
    public static String buildCreateOrdersBatchMutation(List<Order> orders) {
      Map<String, Object> graphqlRequest = new HashMap<>();

      String query = """
          mutation CreateOrdersBatch($orders: [OrderInput!]!) {
            createOrdersBatch(orders: $orders) {
              id
              salesChannel
              status
              orderDate
              lastUpdateTimestamp
              items {
                id
                productId
                productName
                quantity
                price
              }
            }
          }""";

      Map<String, Object> variables = new HashMap<>();
      variables.put("orders", orders.stream().map(order -> convertOrderToVariables(order)).toList());

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        return mapper.writeValueAsString(graphqlRequest);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    }
#end

#if($interfaceGraphqlOperations.contains("DEO"))
    public static String buildDeleteOrderMutation(String id, String salesChannel) {
      Map<String, Object> graphqlRequest = new HashMap<>();

      String query = """
          mutation DeleteOrder($id: String!, $salesChannel: String!) {
            deleteOrder(id: $id, salesChannel: $salesChannel)
          }""";

      Map<String, Object> variables = new HashMap<>();
      variables.put("id", id);
      variables.put("salesChannel", salesChannel);

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        return mapper.writeValueAsString(graphqlRequest);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    }
#end

#if($interfaceGraphqlOperations.contains("REO"))
    public static String buildReplaceOrderMutation(Order order) {
      Map<String, Object> graphqlRequest = new HashMap<>();

      String query = """
          mutation ReplaceOrder($id: String!, $order: OrderInput!) {
            replaceOrder(id: $id, order: $order) {
              id
              salesChannel
              status
              orderDate
              lastUpdateTimestamp
              items {
                id
                productId
                productName
                quantity
                price
              }
            }
          }""";

      Map<String, Object> variables = new HashMap<>();
      variables.put("id", order.getId());
      variables.put("order", convertOrderToVariables(order));

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        return mapper.writeValueAsString(graphqlRequest);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    }
#end

#if($interfaceGraphqlOperations.contains("UPO"))
    public static String buildUpdateOrderMutation(Order order) {
      Map<String, Object> graphqlRequest = new HashMap<>();

      String query = """
          mutation UpdateOrder($id: String!, $order: OrderInput!) {
            updateOrder(id: $id, order: $order) {
              id
              salesChannel
              status
              orderDate
              lastUpdateTimestamp
              items {
                id
                productId
                productName
                quantity
                price
              }
            }
          }""";

      Map<String, Object> variables = new HashMap<>();
      variables.put("id", order.getId());
      variables.put("order", convertOrderToVariables(order));

      graphqlRequest.put("query", query);
      graphqlRequest.put("variables", variables);

      try {
        return mapper.writeValueAsString(graphqlRequest);
      } catch (Exception e) {
        throw new RuntimeException("Error creating GraphQL JSON", e);
      }
    }
#end

    // Helper method to convert Order to variables format
    private static Map<String, Object> convertOrderToVariables(Order order) {
      Map<String, Object> orderVar = new HashMap<>();

      // Include order ID if requested (for updates/replaces)
      if (order.getId() != null) {
        orderVar.put("id", order.getId());
      }

      if (order.getSalesChannel() != null) {
        orderVar.put("salesChannel", order.getSalesChannel());
      }
      if (order.getStatus() != null) {
        // Use name() to get the actual enum constant name (PENDING, CONFIRMED, etc.)
        orderVar.put("status", order.getStatus().name());
      }
      if (order.getOrderDate() != null) {
        orderVar.put("orderDate", order.getOrderDate().toString()); // Format as ISO date string
      }
      if (order.getItems() != null) {
        List<Map<String, Object>> items = order.getItems().stream().map(item -> {
          Map<String, Object> itemVar = new HashMap<>();

          // Include item ID (for updates, this helps identify existing items)
          // If no ID exists and this is for an update operation, generate one
          if (item.getId() != null) {
            itemVar.put("id", item.getId());
          } else if (item.getProductId() != null) {
            // For update operations, generate a predictable ID based on productId
            itemVar.put("id", "item-" + item.getProductId());
          }

          if (item.getProductId() != null)
            itemVar.put("productId", item.getProductId());
          if (item.getProductName() != null)
            itemVar.put("productName", item.getProductName());
          if (item.getQuantity() != null)
            itemVar.put("quantity", item.getQuantity());
          if (item.getPrice() != null)
            itemVar.put("price", item.getPrice());
          return itemVar;
        }).toList();
        orderVar.put("items", items);
      }

      return orderVar;
    }
  }
#end
}
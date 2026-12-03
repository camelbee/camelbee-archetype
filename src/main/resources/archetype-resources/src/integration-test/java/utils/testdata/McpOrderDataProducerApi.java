#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.mapper.api.McpOrderMapper;
import ${package}.mapper.api.McpOrderMapperImpl;
import ${package}.model.api.mcp.Order;
import ${package}.utils.JsonSerDe;
import lombok.SneakyThrows;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;


/**
 * Generates test JSON messages for different order scenarios,
 * intended for use as JSON-RPC request arguments in MCP tool calls.
 */
public class McpOrderDataProducerApi {

  McpOrderMapper mcpOrderMapper = new McpOrderMapperImpl();
  private static final ObjectMapper mapper = new ObjectMapper();

  public static void main(String[] args) {
    new McpOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {

    // Generate order management arguments for tool calls
#if($interfaceMcpOperations.contains("CRO"))
    generateCreateOrderRequests();
#end
#if($interfaceMcpOperations.contains("CRB"))
    generateCreateOrdersRequests();
#end
#if($interfaceMcpOperations.contains("DEO"))
    generateDeleteOrderRequests();
#end
#if($interfaceMcpOperations.contains("REO"))
    generateReplaceOrderRequests();
#end
#if($interfaceMcpOperations.contains("UPO"))
    generateUpdateOrderRequests();
#end
  }


#if($interfaceMcpOperations.contains("CRO"))
  private void generateCreateOrderRequests() {
    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = mcpOrderMapper.domainToMcpOrder(o.getOrder());
      writeToFile("createorder", o.getName(), order);
    });
  }
#end

#if($interfaceMcpOperations.contains("CRB"))
  private void generateCreateOrdersRequests() {
    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {
      List<Order> orders = o.getOrders().stream().map(mcpOrderMapper::domainToMcpOrder).toList();
      writeToFile("createordersbatch", o.getName(), orders);
    });
  }
#end

#if($interfaceMcpOperations.contains("DEO"))
  private void generateDeleteOrderRequests() {
    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = mcpOrderMapper.domainToMcpOrder(o.getOrder());
      writeToFile("deleteorder", o.getName(), order);
    });
  }
#end

#if($interfaceMcpOperations.contains("REO"))
  private void generateReplaceOrderRequests() {
    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = mcpOrderMapper.domainToMcpOrder(o.getOrder());
      writeToFile("replaceorder", o.getName(), order);
    });
  }
#end

#if($interfaceMcpOperations.contains("UPO"))
  private void generateUpdateOrderRequests() {
    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = mcpOrderMapper.domainToMcpOrder(o.getOrder());
      writeToFile("updateorder", o.getName(), order);
    });
  }
#end


  @SneakyThrows
  public void writeToFile(String folder, String fileName, Order jsonObject) {

    JsonSerDe<Order> jsonSerDe = new JsonSerDe<>(new TypeReference<Order>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/mcp/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Json data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @SneakyThrows
  public void writeToFile(String folder, String fileName, List<Order> jsonObject) {

    JsonSerDe<List<Order>> jsonSerDe = new JsonSerDe<>(new TypeReference<List<Order>>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/mcp/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Json data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

}

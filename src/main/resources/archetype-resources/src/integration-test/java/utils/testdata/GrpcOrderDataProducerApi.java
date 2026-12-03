#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.util.JsonFormat;
import ${package}.mapper.api.GrpcOrderMapper;
import ${package}.mapper.api.GrpcOrderMapperImpl;
import ${package}.order.grpc.Order;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import lombok.SneakyThrows;
import java.util.UUID;

/**
 * Generates test Proto messages for various order scenarios.
 */
public class GrpcOrderDataProducerApi {

  GrpcOrderMapper grpcOrderMapper = new GrpcOrderMapperImpl();

  // Define printer once as static field
  private static final JsonFormat.Printer JSON_PRINTER = JsonFormat.printer()
      .includingDefaultValueFields()
      .preservingProtoFieldNames();

  public static void main(String[] args) {
    new GrpcOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($interfaceGrpcOperations.contains("CRO"))
    generateCreateOrderRequests();
#end
#if($interfaceGrpcOperations.contains("CRB"))
    generateCreateOrdersRequests();
#end
#if($interfaceGrpcOperations.contains("DEO"))
    generateDeleteOrderRequests();
#end
#if($interfaceGrpcOperations.contains("REO"))
    generateReplaceOrderRequests();
#end
#if($interfaceGrpcOperations.contains("UPO"))
    generateUpdateOrderRequests();
#end
#if($interfaceGrpcOperations.contains("GEO"))
    generateGetOrderRequests();
#end
 #if($interfaceGrpcOperations.contains("LSO"))
    generateListOrderRequests();
#end
  }

#if($interfaceGrpcOperations.contains("CRO"))
  private void generateCreateOrderRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {

      Order order = grpcOrderMapper.domainToProtoOrder(o.getOrder());

      ${package}.order.grpc.CreateOrderRequest createOrderRequest = ${package}.order.grpc.CreateOrderRequest.newBuilder()
          .setOrder(order)
          .setTransactionId(UUID.randomUUID().toString()).build();

      writeToFile("createorder", o.getName(), createOrderRequest);
    });

  }
#end

#if($interfaceGrpcOperations.contains("CRB"))
  private void generateCreateOrdersRequests() {

    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {

      ${package}.order.grpc.CreateOrdersBatchRequest.Builder createOrdersBatchRequest = ${package}.order.grpc.CreateOrdersBatchRequest.newBuilder()
          .setTransactionId(UUID.randomUUID().toString());

      createOrdersBatchRequest.addAllOrders(o.getOrders().stream().map(grpcOrderMapper::domainToProtoOrder).toList());

      writeToFile("createordersbatch", o.getName(), createOrdersBatchRequest.build());
    });

  }
#end

#if($interfaceGrpcOperations.contains("DEO"))
  private void generateDeleteOrderRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {

      Order order = grpcOrderMapper.domainToProtoOrder(o.getOrder());

      ${package}.order.grpc.DeleteOrderRequest deleteOrderRequest = ${package}.order.grpc.DeleteOrderRequest.newBuilder()
          .setId(order.getId())
          .setSalesChannel(order.getSalesChannel())
          .setTransactionId(UUID.randomUUID().toString()).build();

      writeToFile("deleteorder", o.getName(), deleteOrderRequest);
    });

  }
#end

#if($interfaceGrpcOperations.contains("REO"))
  private void generateReplaceOrderRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {

      Order order = grpcOrderMapper.domainToProtoOrder(o.getOrder());

      ${package}.order.grpc.ReplaceOrderRequest replaceOrderRequest = ${package}.order.grpc.ReplaceOrderRequest.newBuilder()
          .setId(order.getId())
          .setOrder(order)
          .setTransactionId(UUID.randomUUID().toString()).build();

      writeToFile("replaceorder", o.getName(), replaceOrderRequest);
    });

  }
#end

#if($interfaceGrpcOperations.contains("UPO"))
  private void generateUpdateOrderRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {

      Order order = grpcOrderMapper.domainToProtoOrder(o.getOrder());

      ${package}.order.grpc.UpdateOrderRequest updateOrderRequest = ${package}.order.grpc.UpdateOrderRequest.newBuilder()
          .setId(order.getId())
          .setOrder(order)
          .setTransactionId(UUID.randomUUID().toString()).build();

      writeToFile("updateorder", o.getName(), updateOrderRequest);
    });
  }
#end

#if($interfaceGrpcOperations.contains("GEO"))
  private void generateGetOrderRequests() {
    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = grpcOrderMapper.domainToProtoOrder(o.getOrder());

      ${package}.order.grpc.GetOrderRequest getOrderRequest = ${package}.order.grpc.GetOrderRequest.newBuilder()
          .setId(order.getId())
          .setSalesChannel(order.getSalesChannel())
          .setTransactionId(UUID.randomUUID().toString()).build();

      writeToFile("getorder", o.getName(), getOrderRequest);
    });
  }
#end

#if($interfaceGrpcOperations.contains("LSO"))
  private void generateListOrderRequests() {
    List<RequestResponseScenario> orderFiles = ListOrdersDomainTestDataProducer.generateListOrdersRequests();

    orderFiles.stream().forEach(o -> {
      Order order = grpcOrderMapper.domainToProtoOrder(o.getOrder());

      ${package}.order.grpc.ListOrdersRequest listOrdersRequest = ${package}.order.grpc.ListOrdersRequest.newBuilder()
          .setSalesChannel(order.getSalesChannel())
          .setPage(Integer.parseInt(o.getPage()))
          .setPageSize(Integer.parseInt(o.getPageSize()))
          .setTransactionId(UUID.randomUUID().toString()).build();

      writeToFile("listorders", o.getName(), listOrdersRequest);
    });
  }
#end


  @SneakyThrows
  private void writeToFile(String folder, String fileName, GeneratedMessageV3 message) {

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/grpc/" + folder;
    Files.createDirectories(Paths.get(fullFolderPath));

    String filePath = fullFolderPath + "/" + fileName + ".pb.json";

    try (FileWriter writer = new FileWriter(filePath)) {
      String json = JSON_PRINTER.print(message);
      writer.write(json);
      System.out.printf("✓ JSON written to %s%n", filePath);
    } catch (IOException e) {
      System.err.printf("✗ Failed to write JSON: %s%n", e.getMessage());
      throw e;
    }

    filePath = fullFolderPath + "/" + fileName + ".pb";

    try (FileOutputStream output = new FileOutputStream(filePath)) {
      message.writeTo(output);
      System.out.printf("✓ Binary data written to %s%n", filePath);
    } catch (IOException e) {
      System.err.printf("✗ Failed to write binary: %s%n", e.getMessage());
      throw e;
    }

  }


}

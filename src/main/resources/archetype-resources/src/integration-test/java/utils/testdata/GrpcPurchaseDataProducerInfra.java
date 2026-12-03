#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.util.JsonFormat;
import ${package}.mapper.infra.GrpcPurchaseMapper;
import ${package}.mapper.infra.GrpcPurchaseMapperImpl;
import ${package}.purchase.grpc.Purchase;
import ${package}.purchase.grpc.Purchases;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import lombok.SneakyThrows;

/**
 * Generates test Proto messages for various order scenarios.
 */
public class GrpcPurchaseDataProducerInfra {

  GrpcPurchaseMapper grpcPurchaseMapper = new GrpcPurchaseMapperImpl();

  // Define printer once as static field
  private static final JsonFormat.Printer JSON_PRINTER = JsonFormat.printer()
      .preservingProtoFieldNames()
      .omittingInsignificantWhitespace(); ;

  public static void main(String[] args) {
    new GrpcPurchaseDataProducerInfra().generateAllFiles();
  }

  public void generateAllFiles() {

#if($backendGrpcOperations.contains("CRO"))
    generateCreatePurchaseRequests();
    generateCreateOrderForPurchaseResponses();
#end
#if($backendGrpcOperations.contains("DEO"))
    generateDeletePurchaseRequests();
#end
#if($backendGrpcOperations.contains("REO"))
    generateReplacePurchaseRequests();
    generateReplaceOrderForPurchaseResponses();
#end
#if($backendGrpcOperations.contains("UPO"))
    generateUpdatePurchaseRequests();
    generateUpdateOrderForPurchaseResponses();
#end
#if($backendGrpcOperations.contains("GEO"))
    generateGetPurchaseRequests();
    generateGetOrderForPurchaseResponses();
#end
#if($backendGrpcOperations.contains("LSO"))
    generateListPurchasesRequests();
    generateListOrdersResponse();
#end
  }

#if($backendGrpcOperations.contains("CRO"))

  private void generateCreatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.CreatePurchaseRequest createPurchaseRequest = ${package}.purchase.grpc.CreatePurchaseRequest.newBuilder()
          .setPurchase(purchase)
          .setTransactionId(o.getTransactionId()).build();

      writeToFile("createpurchase", o.getName().replace("createorder", "createpurchase"), createPurchaseRequest, false);
    });

  }

  private void generateCreateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.CreatePurchaseResponse createPurchaseResponse = ${package}.purchase.grpc.CreatePurchaseResponse.newBuilder()
          .setPurchase(purchase).build();

      writeToFile("createpurchase", o.getName(), createPurchaseResponse, true);
    });

  }
#end

#if($backendGrpcOperations.contains("DEO"))
  private void generateDeletePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {

      ${package}.purchase.grpc.DeletePurchaseRequest deletePurchaseRequest = ${package}.purchase.grpc.DeletePurchaseRequest.newBuilder()
          .setId(o.getOrder().getId() != null ? o.getOrder().getId():"")
          .setSalesChannel(o.getOrder().getSalesChannel())
          .setTransactionId(o.getTransactionId()).build();

      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), deletePurchaseRequest, false);
    });

  }
#end

#if($backendGrpcOperations.contains("REO"))
  private void generateReplacePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.ReplacePurchaseRequest replacePurchaseRequest = ${package}.purchase.grpc.ReplacePurchaseRequest.newBuilder()
          .setPurchase(purchase)
          .setId(o.getOrder().getId())
          .setTransactionId(o.getTransactionId()).build();

      writeToFile("replacepurchase", o.getName().replace("replaceorder", "replacepurchase"), replacePurchaseRequest, false);
    });

  }

  private void generateReplaceOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.ReplacePurchaseResponse replacePurchaseResponse = ${package}.purchase.grpc.ReplacePurchaseResponse.newBuilder()
          .setPurchase(purchase).build();

      writeToFile("replacepurchase", o.getName(), replacePurchaseResponse, true);
    });

  }
#end

#if($backendGrpcOperations.contains("UPO"))
  private void generateUpdatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.UpdatePurchaseRequest updatePurchaseRequest = ${package}.purchase.grpc.UpdatePurchaseRequest.newBuilder()
          .setPurchase(purchase)
          .setId(o.getOrder().getId())
          .setTransactionId(o.getTransactionId()).build();

      writeToFile("updatepurchase", o.getName().replace("updateorder", "updatepurchase"), updatePurchaseRequest, false);
    });

  }

  private void generateUpdateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.UpdatePurchaseResponse updatePurchaseResponse = ${package}.purchase.grpc.UpdatePurchaseResponse.newBuilder()
          .setPurchase(purchase).build();

      writeToFile("updatepurchase", o.getName(), updatePurchaseResponse, true);
    });

  }
#end

#if($backendGrpcOperations.contains("GEO"))
  private void generateGetPurchaseRequests() {

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderRequests();

    orderFiles.stream().forEach(o -> {

      ${package}.purchase.grpc.GetPurchaseRequest getPurchaseRequest = ${package}.purchase.grpc.GetPurchaseRequest.newBuilder()
          .setId(o.getOrder().getId() != null ? o.getOrder().getId():"")
          .setSalesChannel(o.getOrder().getSalesChannel())
          .setTransactionId(o.getTransactionId())
          .build();

      writeToFile("getpurchase", o.getName(), getPurchaseRequest, true);
    });

  }

  private void generateGetOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = grpcPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());

      ${package}.purchase.grpc.GetPurchaseResponse getPurchaseResponse = ${package}.purchase.grpc.GetPurchaseResponse.newBuilder()
          .setPurchase(purchase).build();

      writeToFile("getpurchase", o.getName(), getPurchaseResponse, true);
    });

  }
#end

#if($backendGrpcOperations.contains("LSO"))
  private void generateListPurchasesRequests() {

    List<RequestResponseScenario> orderFiles = ListOrdersDomainTestDataProducer.generateListOrdersRequests();

    orderFiles.stream().forEach(o -> {

      ${package}.purchase.grpc.ListPurchasesRequest listPurchasesRequest =
          ${package}.purchase.grpc.ListPurchasesRequest.newBuilder()
              .setPage(Integer.parseInt(o.getPage()))
              .setPageSize(Integer.parseInt(o.getPageSize()))
              .setSalesChannel(o.getSalesChannel() != null ? o.getSalesChannel():"")
              .setTransactionId(o.getTransactionId())
              .build();

      writeToFile("listpurchases", o.getName(), listPurchasesRequest, false);
    });

  }

  private void generateListOrdersResponse() {

    for (int page = 1; page < 5; page++) {
      List<RequestResponseScenario> ordersFiles = ListOrdersDomainTestDataProducer.generateListOrdersResponse(page);

      ordersFiles.stream().forEach(o -> {

        Purchases.Builder purchasesBuilder = Purchases.newBuilder();

        purchasesBuilder.addAllPurchase(o.getOrders().stream().map(grpcPurchaseMapper::domainOrderToProtoPurchase).toList());

        ${package}.purchase.grpc.ListPurchasesResponse.Builder listPurchasesResponse = ${package}.purchase.grpc.ListPurchasesResponse.newBuilder();

        listPurchasesResponse.addAllPurchases(purchasesBuilder.build().getPurchaseList());

        writeToFile("listpurchases", o.getName(), listPurchasesResponse.build(), true);
      });
    }

  }
#end

  @SneakyThrows
  private void writeToFile(String folder, String fileName, GeneratedMessageV3 message, boolean copyToWiremock) {

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/grpc/" + folder;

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

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/grpc/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".pb", wiremocFolderPath, fileName + ".pb");
      FileUtils.copyFile(fullFolderPath, fileName + ".pb.json", wiremocFolderPath, fileName + ".pb.json");
    }

  }

}

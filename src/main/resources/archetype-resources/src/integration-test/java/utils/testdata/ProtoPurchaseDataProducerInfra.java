## Velocity template with simplified operation flag calculation for backends
#set($backendsDetailsList = $backendsDetails.split(","))
#set($backendsOperationsList = $backendsOperations.split(","))

##
## Define target format
#set($targetFormat = "PROTO")
##
## Initialize flags for each operation
#set($protoLSOenabled = false)
#set($protoCROenabled = false)
#set($protoDEOenabled = false)
#set($protoREOenabled = false)
#set($protoUPOenabled = false)
#set($protoGEOenabled = false)
#set($protoCRBenabled = false)
##
## Get the number of backends
#set($backendsCount = $backendsDetailsList.size())
##
## Check for operations requiring AVRO
## Handle all backends with a single approach
#set($lastIndex = $backendsCount - 1)
#foreach($i in [0..$lastIndex])
#set($backendFormat = $backendsDetailsList.get($i))
#set($backendOps = $backendsOperationsList.get($i))
##
## Check if this backend uses AVRO
#if($backendFormat.equals("PROTO"))
## Check which operations it supports and set flags
#if($backendOps.contains("LSO"))
#set($protoLSOenabled = true)
#end
#if($backendOps.contains("CRO"))
#set($protoCROenabled = true)
#end
#if($backendOps.contains("DEO"))
#set($protoDEOenabled = true)
#end
#if($backendOps.contains("REO"))
#set($protoREOenabled = true)
#end
#if($backendOps.contains("UPO"))
#set($protoUPOenabled = true)
#end
#if($backendOps.contains("GEO"))
#set($protoGEOenabled = true)
#end
#if($backendOps.contains("CRB"))
#set($protoCRBenabled = true)
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.util.JsonFormat;
import ${package}.mapper.infra.ProtoInfraErrorMapper;
import ${package}.mapper.infra.ProtoInfraErrorMapperImpl;
import ${package}.mapper.infra.ProtoPurchaseMapper;
import ${package}.mapper.infra.ProtoPurchaseMapperImpl;
import ${package}.model.infra.proto.Error;
import ${package}.model.infra.proto.Purchase;
import ${package}.model.infra.proto.Purchases;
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
public class ProtoPurchaseDataProducerInfra {

  ProtoPurchaseMapper protoPurchaseMapper = new ProtoPurchaseMapperImpl();
  ProtoInfraErrorMapper protoErrorMapper = new ProtoInfraErrorMapperImpl();

  // Define printer once as static field
  private static final JsonFormat.Printer JSON_PRINTER = JsonFormat.printer()
      .includingDefaultValueFields()
      .preservingProtoFieldNames();

  public static void main(String[] args) {
    new ProtoPurchaseDataProducerInfra().generateAllFiles();
  }

## Generate the conditional method calls
  public void generateAllFiles() {
#if($protoLSOenabled)
      generateListOrdersResponse();
#end
##
#if($protoCROenabled)
    generateCreatePurchaseRequests();
    generateCreateOrderForPurchaseResponses();
#end
##
#if($protoDEOenabled)
    generateDeletePurchaseRequests();
    generateDeleteOrderForPurchaseResponses();
#end
##
#if($protoREOenabled)
    generateReplacePurchaseRequests();
    generateReplaceOrderForPurchaseResponses();
#end
##
#if($protoUPOenabled)
      generateUpdatePurchaseRequests();
    generateUpdateOrderForPurchaseResponses();
#end
##
#if($protoGEOenabled)
      generateGetOrderForPurchaseResponses();
#end
  }

#if($protoCROenabled)
  private void generateCreatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName().replace("createorder", "createpurchase"), purchase, false);
    });

  }


  private void generateCreateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = CreateOrderDomainTestDataProducer.generateCreateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = protoErrorMapper.domainErrorToProtoError(o.getError());
      writeToFile("createpurchase", o.getName(), error, true);
    });

  }
#end

#if($protoDEOenabled)
  private void generateDeletePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), purchase, false);
    });

  }

  private void generateDeleteOrderForPurchaseResponses() {

    List<RequestResponseScenario> errorFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = protoErrorMapper.domainErrorToProtoError(o.getError());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), error, true);
    });

  }
#end

#if($protoREOenabled)
  private void generateReplacePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName().replace("replaceorder", "replacepurchase"), purchase, false);
    });

  }

  private void generateReplaceOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = protoErrorMapper.domainErrorToProtoError(o.getError());
      writeToFile("replacepurchase", o.getName(), error, true);
    });

  }
#end

#if($protoUPOenabled)
  private void generateUpdatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName().replace("updateorder", "updatepurchase"), purchase, false);
    });

  }

  private void generateUpdateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = protoErrorMapper.domainErrorToProtoError(o.getError());
      writeToFile("updatepurchase", o.getName(), error, true);
    });

  }
#end

#if($protoGEOenabled)
  private void generateGetOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = protoPurchaseMapper.domainOrderToProtoPurchase(o.getOrder());
      writeToFile("getpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = GetOrderDomainTestDataProducer.generateGetOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = protoErrorMapper.domainErrorToProtoError(o.getError());
      writeToFile("getpurchase", o.getName(), error, true);
    });

  }
#end

#if($protoLSOenabled)
  private void generateListOrdersResponse() {

    for (int page = 1; page < 5; page++) {
      List<RequestResponseScenario> ordersFiles = ListOrdersDomainTestDataProducer.generateListOrdersResponse(page);

      ordersFiles.stream().forEach(o -> {

        Purchases.Builder purchasesBuilder = Purchases.newBuilder();

        purchasesBuilder.addAllPurchase(o.getOrders().stream().map(protoPurchaseMapper::domainOrderToProtoPurchase).toList());

        writeToFile("listpurchases", o.getName(), purchasesBuilder.build(), true);
      });
    }

    List<RequestResponseScenario> errorFiles = ListOrdersDomainTestDataProducer.generateListOrdersErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = protoErrorMapper.domainErrorToProtoError(o.getError());
      writeToFile("listpurchases", o.getName(), error, true);
    });
  }
#end

  @SneakyThrows
  private void writeToFile(String folder, String fileName, GeneratedMessageV3 message, boolean copyToWiremock) {

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/proto/" + folder;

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
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/proto/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".pb", wiremocFolderPath, fileName + ".pb");
      FileUtils.copyFile(fullFolderPath, fileName + ".pb.json", wiremocFolderPath, fileName + ".pb.json");
    }

  }

}

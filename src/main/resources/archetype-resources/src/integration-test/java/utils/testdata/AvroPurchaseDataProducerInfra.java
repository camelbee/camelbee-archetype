## Velocity template with simplified operation flag calculation for backends
#set($backendsDetailsList = $backendsDetails.split(","))
#set($backendsOperationsList = $backendsOperations.split(","))

##
## Define target format
#set($targetFormat = "AVRO")
##
## Initialize flags for each operation
#set($avroLSOenabled = false)
#set($avroCROenabled = false)
#set($avroDEOenabled = false)
#set($avroREOenabled = false)
#set($avroUPOenabled = false)
#set($avroGEOenabled = false)
#set($avroCRBenabled = false)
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
#if($backendFormat.equals("AVRO"))
## Check which operations it supports and set flags
#if($backendOps.contains("LSO"))
#set($avroLSOenabled = true)
#end
#if($backendOps.contains("CRO"))
#set($avroCROenabled = true)
#end
#if($backendOps.contains("DEO"))
#set($avroDEOenabled = true)
#end
#if($backendOps.contains("REO"))
#set($avroREOenabled = true)
#end
#if($backendOps.contains("UPO"))
#set($avroUPOenabled = true)
#end
#if($backendOps.contains("GEO"))
#set($avroGEOenabled = true)
#end
#if($backendOps.contains("CRB"))
#set($avroCRBenabled = true)
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.mapper.infra.AvroInfraErrorMapper;
import ${package}.mapper.infra.AvroInfraErrorMapperImpl;
import ${package}.mapper.infra.AvroPurchaseMapper;
import ${package}.mapper.infra.AvroPurchaseMapperImpl;
import ${package}.model.infra.avro.Error;
import ${package}.model.infra.avro.Purchase;
import ${package}.model.infra.avro.Purchases;
import ${package}.utils.AvroSerDe;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import lombok.SneakyThrows;
import org.apache.avro.specific.SpecificRecordBase;

/**
 * Generates test Avro messages for various order scenarios.
 */
public class AvroPurchaseDataProducerInfra {

  AvroPurchaseMapper avroPurchaseMapper = new AvroPurchaseMapperImpl();
  AvroInfraErrorMapper avroErrorMapper = new AvroInfraErrorMapperImpl();

  public static void main(String[] args) {
    new AvroPurchaseDataProducerInfra().generateAllFiles();
  }

  public void generateAllFiles() {
#if($avroCROenabled)
    generateCreatePurchaseRequests();
    generateCreateOrderForPurchaseResponses();
#end
#if($avroDEOenabled)
    generateDeletePurchaseRequests();
    generateDeleteOrderForPurchaseResponses();
#end
#if($avroREOenabled)
    generateReplacePurchaseRequests();
    generateReplaceOrderForPurchaseResponses();
#end
#if($avroUPOenabled)
    generateUpdatePurchaseRequests();
    generateUpdateOrderForPurchaseResponses();
#end
#if($avroGEOenabled)
    generateGetOrderForPurchaseResponses();
#end
#if($avroLSOenabled)
    generateListOrdersResponse();
#end
  }

#if($avroCROenabled)
  private void generateCreatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName().replace("createorder", "createpurchase"), purchase, false);
    });

  }

  private void generateCreateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = CreateOrderDomainTestDataProducer.generateCreateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = avroErrorMapper.domainErrorToAvroError(o.getError());
      writeToFile("createpurchase", o.getName(), error, true);
    });

  }
#end

#if($avroDEOenabled)
  private void generateDeletePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), purchase, false);
    });

  }

  private void generateDeleteOrderForPurchaseResponses() {

    List<RequestResponseScenario> errorFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = avroErrorMapper.domainErrorToAvroError(o.getError());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), error, true);
    });

  }
#end

#if($avroREOenabled)
  private void generateReplaceOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = avroErrorMapper.domainErrorToAvroError(o.getError());
      writeToFile("replacepurchase", o.getName(), error, true);
    });

  }

  private void generateReplacePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName().replace("replaceorder", "replacepurchase"), purchase, false);
    });

  }
#end

#if($avroUPOenabled)
  private void generateUpdateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = avroErrorMapper.domainErrorToAvroError(o.getError());
      writeToFile("updatepurchase", o.getName(), error, true);
    });

  }

  private void generateUpdatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName().replace("updateorder", "updatepurchase"), purchase, false);
    });

  }
#end

#if($avroGEOenabled)
  private void generateGetOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = avroPurchaseMapper.domainOrderToAvroPurchase(o.getOrder());
      writeToFile("getpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = GetOrderDomainTestDataProducer.generateGetOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = avroErrorMapper.domainErrorToAvroError(o.getError());
      writeToFile("getpurchase", o.getName(), error, true);
    });

  }
#end

#if($avroLSOenabled)
  private void generateListOrdersResponse() {

    for (int page = 1; page < 5; page++) {
      List<RequestResponseScenario> ordersFiles = ListOrdersDomainTestDataProducer.generateListOrdersResponse(page);

      ordersFiles.stream().forEach(o -> {

        Purchases purchases = new Purchases();
        purchases.setPurchase(new ArrayList<>());
        purchases.getPurchase().addAll(o.getOrders().stream().map(avroPurchaseMapper::domainOrderToAvroPurchase).toList());

        writeToFile("listpurchases", o.getName(), purchases, true);
      });
    }

    List<RequestResponseScenario> errorFiles = ListOrdersDomainTestDataProducer.generateListOrdersErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = avroErrorMapper.domainErrorToAvroError(o.getError());
      writeToFile("listpurchases", o.getName(), error, true);
    });
  }
#end

  @SneakyThrows
  public static <T extends SpecificRecordBase> void writeToFile(String folder, String fileName, T avroObject, boolean copyToWiremock) {

    AvroSerDe<T> avroSerDe = new AvroSerDe<>((Class<T>) avroObject.getClass());

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/avro/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    String filePath = fullFolderPath + "/" + fileName + ".avro";

    try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
      outputStream.write(avroSerDe.serialize(avroObject));
      System.out.printf("✓ Binary written to %s%n", filePath);
    } catch (Exception e) {
      System.err.printf("✗ Failed to write JSON: %s%n", e.getMessage());
      throw e;
    }

    filePath = fullFolderPath + "/" + fileName + ".avro.json";

    try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
      outputStream.write(avroSerDe.serializeToJson(avroObject).getBytes());
      System.out.printf("✓ JSON data written to %s%n", filePath);
    } catch (Exception e) {
      System.err.printf("✗ Failed to write binary: %s%n", e.getMessage());
      throw e;
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/avro/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".avro", wiremocFolderPath, fileName + ".avro");
      FileUtils.copyFile(fullFolderPath, fileName + ".avro.json", wiremocFolderPath, fileName + ".avro.json");
    }
  }

}

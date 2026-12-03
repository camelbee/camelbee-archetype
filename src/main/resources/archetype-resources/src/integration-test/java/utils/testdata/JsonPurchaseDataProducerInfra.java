## Velocity template with simplified operation flag calculation for backends
#set($backendsDetailsList = $backendsDetails.split(","))
#set($backendsOperationsList = $backendsOperations.split(","))

##
## Define target format
#set($targetFormat = "JSON")
##
## Initialize flags for each operation
#set($jsonLSOenabled = false)
#set($jsonCROenabled = false)
#set($jsonDEOenabled = false)
#set($jsonREOenabled = false)
#set($jsonUPOenabled = false)
#set($jsonGEOenabled = false)
#set($jsonCRBenabled = false)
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
#if($backendFormat.equals("JSON"))
## Check which operations it supports and set flags
#if($backendOps.contains("LSO"))
#set($jsonLSOenabled = true)
#end
#if($backendOps.contains("CRO"))
#set($jsonCROenabled = true)
#end
#if($backendOps.contains("DEO"))
#set($jsonDEOenabled = true)
#end
#if($backendOps.contains("REO"))
#set($jsonREOenabled = true)
#end
#if($backendOps.contains("UPO"))
#set($jsonUPOenabled = true)
#end
#if($backendOps.contains("GEO"))
#set($jsonGEOenabled = true)
#end
#if($backendOps.contains("CRB"))
#set($jsonCRBenabled = true)
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.mapper.infra.JsonInfraErrorMapper;
import ${package}.mapper.infra.JsonInfraErrorMapperImpl;
import ${package}.mapper.infra.JsonPurchaseMapper;
import ${package}.mapper.infra.JsonPurchaseMapperImpl;
import ${package}.model.infra.json.Error;
import ${package}.model.infra.json.Purchase;
import ${package}.utils.JsonSerDe;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import lombok.SneakyThrows;

/**
 * Generates test Json messages for various order scenarios.
 */
public class JsonPurchaseDataProducerInfra {

  JsonPurchaseMapper jsonPurchaseMapper = new JsonPurchaseMapperImpl();
  JsonInfraErrorMapper jsonErrorMapper = new JsonInfraErrorMapperImpl();

  public static void main(String[] args) {
    new JsonPurchaseDataProducerInfra().generateAllFiles();
  }

  public void generateAllFiles() {
#if($jsonCROenabled)
    generateCreatePurchaseRequests();
    generateCreateOrderForPurchaseResponses();
#end
#if($jsonDEOenabled)
    generateDeletePurchaseRequests();
    generateDeleteOrderForPurchaseResponses();
#end
#if($jsonREOenabled)
    generateReplacePurchaseRequests();
    generateReplaceOrderForPurchaseResponses();
#end
#if($jsonUPOenabled)
    generateUpdatePurchaseRequests();
    generateUpdateOrderForPurchaseResponses();
#end
#if($jsonGEOenabled)
    generateGetOrderForPurchaseResponses();
#end
#if($jsonLSOenabled)
    generateListOrdersResponse();
#end
  }

#if($jsonCROenabled)
  private void generateCreatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName().replace("createorder", "createpurchase"), purchase, false);
    });

  }

  private void generateCreateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = CreateOrderDomainTestDataProducer.generateCreateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = jsonErrorMapper.domainErrorToJsonError(o.getError());
      writeToFile("createpurchase", o.getName(), error, true);
    });

  }
#end

#if($jsonDEOenabled)
  private void generateDeletePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), purchase, false);
    });

  }

  private void generateDeleteOrderForPurchaseResponses() {

    List<RequestResponseScenario> errorFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = jsonErrorMapper.domainErrorToJsonError(o.getError());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), error, true);
    });

  }
#end

#if($jsonREOenabled)
  private void generateReplacePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName().replace("replaceorder", "replacepurchase"), purchase, false);
    });

  }

  private void generateReplaceOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = jsonErrorMapper.domainErrorToJsonError(o.getError());
      writeToFile("replacepurchase", o.getName(), error, true);
    });

  }
#end

#if($jsonUPOenabled)
  private void generateUpdatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName().replace("updateorder", "updatepurchase"), purchase, false);
    });

  }

  private void generateUpdateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = jsonErrorMapper.domainErrorToJsonError(o.getError());
      writeToFile("updatepurchase", o.getName(), error, true);
    });

  }
#end

#if($jsonGEOenabled)
  private void generateGetOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = jsonPurchaseMapper.domainOrderToJsonPurchase(o.getOrder());
      writeToFile("getpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = GetOrderDomainTestDataProducer.generateGetOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = jsonErrorMapper.domainErrorToJsonError(o.getError());
      writeToFile("getpurchase", o.getName(), error, true);
    });

  }
#end

#if($jsonLSOenabled)
  private void generateListOrdersResponse() {

    for (int page = 1; page < 5; page++) {
      List<RequestResponseScenario> ordersFiles = ListOrdersDomainTestDataProducer.generateListOrdersResponse(page);

      ordersFiles.stream().forEach(o -> {

        List<Purchase> purchases = o.getOrders().stream().map(jsonPurchaseMapper::domainOrderToJsonPurchase).toList();

        writeToFile("listpurchases", o.getName(), purchases, true);
      });
    }

    List<RequestResponseScenario> errorFiles = ListOrdersDomainTestDataProducer.generateListOrdersErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = jsonErrorMapper.domainErrorToJsonError(o.getError());
      writeToFile("listpurchases", o.getName(), error, true);
    });
  }
#end

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, Purchase jsonObject, boolean copyToWiremock) {

    JsonSerDe<Purchase> jsonSerDe = new JsonSerDe<>(new TypeReference<Purchase>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/json/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/json/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".json", wiremocFolderPath, fileName + ".json");

    }
  }

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, List<Purchase> jsonObject, boolean copyToWiremock) {

    JsonSerDe<List<Purchase>> jsonSerDe = new JsonSerDe<>(new TypeReference<List<Purchase>>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/json/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/json/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".json", wiremocFolderPath, fileName + ".json");

    }
  }

  @SneakyThrows
  public void writeToFile(String folder, String fileName, Error jsonObject, boolean copyToWiremock) {

    JsonSerDe<Error> jsonSerDe = new JsonSerDe<>(new TypeReference<Error>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/json/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/json/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".json", wiremocFolderPath, fileName + ".json");

    }
  }

}

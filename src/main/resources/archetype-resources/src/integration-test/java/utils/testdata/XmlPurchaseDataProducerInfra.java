## Velocity template with simplified operation flag calculation for backends
#set($backendsDetailsList = $backendsDetails.split(","))
#set($backendsOperationsList = $backendsOperations.split(","))

##
## Define target format
#set($targetFormat = "XML")
##
## Initialize flags for each operation
#set($xmlLSOenabled = false)
#set($xmlCROenabled = false)
#set($xmlDEOenabled = false)
#set($xmlREOenabled = false)
#set($xmlUPOenabled = false)
#set($xmlGEOenabled = false)
#set($xmlCRBenabled = false)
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
#if($backendFormat.equals("XML"))
## Check which operations it supports and set flags
#if($backendOps.contains("LSO"))
#set($xmlLSOenabled = true)
#end
#if($backendOps.contains("CRO"))
#set($xmlCROenabled = true)
#end
#if($backendOps.contains("DEO"))
#set($xmlDEOenabled = true)
#end
#if($backendOps.contains("REO"))
#set($xmlREOenabled = true)
#end
#if($backendOps.contains("UPO"))
#set($xmlUPOenabled = true)
#end
#if($backendOps.contains("GEO"))
#set($xmlGEOenabled = true)
#end
#if($backendOps.contains("CRB"))
#set($xmlCRBenabled = true)
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.mapper.infra.XmlInfraErrorMapper;
import ${package}.mapper.infra.XmlInfraErrorMapperImpl;
import ${package}.mapper.infra.XmlPurchaseMapper;
import ${package}.mapper.infra.XmlPurchaseMapperImpl;
import ${package}.model.infra.xml.Error;
import ${package}.model.infra.xml.Purchase;
import ${package}.model.infra.xml.Purchases;
import ${package}.utils.XmlSerDe;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import lombok.SneakyThrows;

/**
 * Generates test Xml messages for various order scenarios.
 */
public class XmlPurchaseDataProducerInfra {

  XmlPurchaseMapper xmlPurchaseMapper = new XmlPurchaseMapperImpl();
  XmlInfraErrorMapper xmlErrorMapper = new XmlInfraErrorMapperImpl();

  public static void main(String[] args) {
    new XmlPurchaseDataProducerInfra().generateAllFiles();
  }

  public void generateAllFiles() {
#if($xmlCROenabled)
    generateCreatePurchaseRequests();
    generateCreateOrderForPurchaseResponses();
#end
#if($xmlDEOenabled)
    generateDeletePurchaseRequests();
    generateDeleteOrderForPurchaseResponses();
#end
#if($xmlREOenabled)
    generateReplacePurchaseRequests();
    generateReplaceOrderForPurchaseResponses();
#end
#if($xmlUPOenabled)
    generateUpdatePurchaseRequests();
    generateUpdateOrderForPurchaseResponses();
#end
#if($xmlGEOenabled)
    generateGetOrderForPurchaseResponses();
#end
#if($xmlLSOenabled)
    generateListOrdersResponse();
#end
  }

#if($xmlCROenabled)
  private void generateCreatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName().replace("createorder", "createpurchase"), purchase, false);
    });

  }

  private void generateCreateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("createpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = CreateOrderDomainTestDataProducer.generateCreateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = xmlErrorMapper.domainErrorToXmlError(o.getError());
      writeToFile("createpurchase", o.getName(), error, true);
    });

  }
#end

#if($xmlDEOenabled)
  private void generateDeletePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), purchase, false);
    });

  }

  private void generateDeleteOrderForPurchaseResponses() {

    List<RequestResponseScenario> errorFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = xmlErrorMapper.domainErrorToXmlError(o.getError());
      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), error, true);
    });

  }
#end

#if($xmlREOenabled)
  private void generateReplacePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName().replace("replaceorder", "replacepurchase"), purchase, false);
    });

  }

  private void generateReplaceOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("replacepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = xmlErrorMapper.domainErrorToXmlError(o.getError());
      writeToFile("replacepurchase", o.getName(), error, true);
    });

  }
#end

#if($xmlUPOenabled)
  private void generateUpdatePurchaseRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName().replace("updateorder", "updatepurchase"), purchase, false);
    });

  }

  private void generateUpdateOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("updatepurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = xmlErrorMapper.domainErrorToXmlError(o.getError());
      writeToFile("updatepurchase", o.getName(), error, true);
    });

  }
#end

#if($xmlGEOenabled)
  private void generateGetOrderForPurchaseResponses() {

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = xmlPurchaseMapper.domainOrderToXmlPurchase(o.getOrder());
      writeToFile("getpurchase", o.getName(), purchase, true);
    });

    List<RequestResponseScenario> errorFiles = GetOrderDomainTestDataProducer.generateGetOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = xmlErrorMapper.domainErrorToXmlError(o.getError());
      writeToFile("getpurchase", o.getName(), error, true);
    });

  }
#end

#if($xmlLSOenabled)
  private void generateListOrdersResponse() {

    for (int page = 1; page < 5; page++) {
      List<RequestResponseScenario> ordersFiles = ListOrdersDomainTestDataProducer.generateListOrdersResponse(page);

      ordersFiles.stream().forEach(o -> {

        Purchases purchases = new Purchases();
        purchases.getPurchase().addAll(xmlPurchaseMapper.domainOrdersToXmlPurchases(o.getOrders()));

        writeToFile("listpurchases", o.getName(), purchases, true);

      });
    }

    List<RequestResponseScenario> errorFiles = ListOrdersDomainTestDataProducer.generateListOrdersErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = xmlErrorMapper.domainErrorToXmlError(o.getError());
      writeToFile("listpurchases", o.getName(), error, true);
    });
  }
#end

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, Purchase xmlObject, boolean copyToWiremock) {

    XmlSerDe<Purchase> xmlSerDe = new XmlSerDe<>(Purchase.class);

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/xml/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(xmlSerDe.serialize(xmlObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/xml/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".xml", wiremocFolderPath, fileName + ".xml");
    }
  }

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, Purchases xmlObject, boolean copyToWiremock) {

    XmlSerDe<Purchases> xmlSerDe = new XmlSerDe<>(Purchases.class);

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/xml/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(xmlSerDe.serialize(xmlObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/xml/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".xml", wiremocFolderPath, fileName + ".xml");
    }
  }

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, Error xmlObject, boolean copyToWiremock) {

    XmlSerDe<Error> xmlSerDe = new XmlSerDe<>(Error.class);

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/xml/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(xmlSerDe.serialize(xmlObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/rest/xml/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".xml", wiremocFolderPath, fileName + ".xml");
    }
  }

}

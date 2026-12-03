#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.mapper.infra.SoapInfraErrorMapper;
import ${package}.mapper.infra.SoapInfraErrorMapperImpl;
import ${package}.mapper.infra.SoapPurchaseMapper;
import ${package}.mapper.infra.SoapPurchaseMapperImpl;
import ${package}.model.infra.soap.CreatePurchase;
import ${package}.model.infra.soap.CreatePurchaseResponse;
import ${package}.model.infra.soap.DeletePurchase;
import ${package}.model.infra.soap.DeletePurchaseResponse;
import ${package}.model.infra.soap.Error;
import ${package}.model.infra.soap.GetPurchase;
import ${package}.model.infra.soap.GetPurchaseResponse;
import ${package}.model.infra.soap.ListPurchases;
import ${package}.model.infra.soap.ListPurchasesResponse;
import ${package}.model.infra.soap.Purchase;
import ${package}.model.infra.soap.ReplacePurchase;
import ${package}.model.infra.soap.ReplacePurchaseResponse;
import ${package}.model.infra.soap.UpdatePurchase;
import ${package}.model.infra.soap.UpdatePurchaseResponse;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.FileOutputStream;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.SneakyThrows;

/**
 * Generates test Soap messages for various order scenarios.
 */
public class SoapPurchaseDataProducerInfra {

  String soapFaultBody = """
      <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Header/>
          <soap:Body>
              <soap:Fault>
                  <faultcode>soap:Server</faultcode>
                  <faultstring>Error message describing what went wrong</faultstring>
                  <detail>
                      <pur:Error xmlns:pur="http://www.camelbee.io/purchases/">
                          <code>{ERROR_CODE}</code>
                          <message>{ERROR_MESSAGE}</message>
                      </pur:Error>
                  </detail>
              </soap:Fault>
          </soap:Body>
      </soap:Envelope>
        """;

  SoapPurchaseMapper soapPurchaseMapper = new SoapPurchaseMapperImpl();
  SoapInfraErrorMapper soapErrorMapper = new SoapInfraErrorMapperImpl();

#if($backendSoapOperations.contains("CRO"))
  @XmlRootElement(name = "CreatePurchase")
  static class ExtendedCreatePurchase extends CreatePurchase {
    // No additional fields or methods are required
  }

  @XmlRootElement(name = "CreatePurchaseResponse")
  static class ExtendedCreatePurchaseResponse extends CreatePurchaseResponse {
    // No additional fields or methods are required
  }
#end

#if($backendSoapOperations.contains("DEO"))
  @XmlRootElement(name = "DeletePurchase")
  static class ExtendedDeletePurchase extends DeletePurchase {
    // No additional fields or methods are required
  }

  @XmlRootElement(name = "DeletePurchaseResponse")
  static class ExtendedDeletePurchaseResponse extends DeletePurchaseResponse {
    // No additional fields or methods are required
  }
#end

#if($backendSoapOperations.contains("UPO"))
  @XmlRootElement(name = "UpdatePurchase")
  static class ExtendedUpdatePurchase extends UpdatePurchase {
    // No additional fields or methods are required
  }

  @XmlRootElement(name = "UpdatePurchaseResponse")
  static class ExtendedUpdatePurchaseResponse extends UpdatePurchaseResponse {
    // No additional fields or methods are required
  }
#end

#if($backendSoapOperations.contains("REO"))
  @XmlRootElement(name = "ReplacePurchase")
  static class ExtendedReplacePurchase extends ReplacePurchase {
    // No additional fields or methods are required
  }

  @XmlRootElement(name = "ReplacePurchaseResponse")
  static class ExtendedReplacePurchaseResponse extends ReplacePurchaseResponse {
    // No additional fields or methods are required
  }
#end

#if($backendSoapOperations.contains("GEO"))
  @XmlRootElement(name = "GetPurchase")
  static class ExtendedGetPurchase extends GetPurchase {
    // No additional fields or methods are required
  }

  @XmlRootElement(name = "GetPurchaseResponse")
  static class ExtendedGetPurchaseResponse extends GetPurchaseResponse {
    // No additional fields or methods are required
  }
#end

#if($backendSoapOperations.contains("LSO"))
  @XmlRootElement(name = "ListPurchases")
  static class ExtendedListPurchases extends ListPurchases {
    // No additional fields or methods are required
  }

  @XmlRootElement(name = "ListPurchasesResponse")
  static class ExtendedListPurchasesResponse extends ListPurchasesResponse {
    // No additional fields or methods are required
  }
#end

  public static void main(String[] args) {
    new SoapPurchaseDataProducerInfra().generateAllFiles();
  }

  public void generateAllFiles() {
#if($backendSoapOperations.contains("CRO"))
    generateCreatePurchaseRequests();
    generateCreateOrderForPurchaseResponses();
#end
#if($backendSoapOperations.contains("DEO"))
    generateDeletePurchaseRequests();
    generateDeleteOrderForPurchaseResponses();
#end
#if($backendSoapOperations.contains("REO"))
    generateReplacePurchaseRequests();
    generateReplaceOrderForPurchaseResponses();
#end
#if($backendSoapOperations.contains("UPO"))
    generateUpdatePurchaseRequests();
    generateUpdateOrderForPurchaseResponses();
#end
#if($backendSoapOperations.contains("GEO"))
    generateGetPurchaseRequests();
    generateGetOrderForPurchaseResponses();
#end
#if($backendSoapOperations.contains("LSO"))
    generateListPurchasesRequests();
    generateListOrdersResponse();
#end
  }

#if($backendSoapOperations.contains("CRO"))
  private void generateCreatePurchaseRequests() {

    String soapCreatePurchaseRequestBody = """
        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Body>
            <ns2:CreatePurchase xmlns:ns2="http://www.camelbee.io/purchases/">
             {Purchase}
            </ns2:CreatePurchase>
          </soap:Body>
        </soap:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      CreatePurchase createPurchase = new ExtendedCreatePurchase();
      createPurchase.setPurchase(purchase);

      String createPurchaseRequest = serialize(createPurchase);
      createPurchaseRequest = getStringValueBetweenPurchaseElements("<CreatePurchase>(.*?)</CreatePurchase>", createPurchaseRequest);
      createPurchaseRequest = soapCreatePurchaseRequestBody.replace(" {Purchase}", createPurchaseRequest);

      writeToFile("createpurchase", o.getName().replace("createorder", "createpurchase"), createPurchaseRequest, false);
    });

  }

  private void generateCreateOrderForPurchaseResponses() {

    String soapCreatePurchaseResponseBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pur="http://www.camelbee.io/purchases/">
          <soapenv:Header/>
          <soapenv:Body>
            <pur:CreatePurchaseResponse>
            <!--Optional:-->
            <return>
             {Purchase}
            </return>
            </pur:CreatePurchaseResponse>
          </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      CreatePurchaseResponse createPurchaseResponse = new ExtendedCreatePurchaseResponse();
      createPurchaseResponse.setReturn(purchase);

      String createPurchase = serialize(createPurchaseResponse);
      createPurchase = getStringValueBetweenPurchaseElements("<return>(.*?)</return>", createPurchase);
      createPurchase = soapCreatePurchaseResponseBody.replace("{Purchase}", createPurchase);

      writeToFile("createpurchase", o.getName(), createPurchase, true);
    });

    List<RequestResponseScenario> errorFiles = CreateOrderDomainTestDataProducer.generateCreateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = soapErrorMapper.domainOrderToSoapError(o.getError());

      String errorSoapBody = soapFaultBody.replace("{ERROR_CODE}", error.getCode()).replace("{ERROR_MESSAGE}", error.getMessage());

      writeToFile("createpurchase", o.getName(), errorSoapBody, true);
    });

  }
#end

#if($backendSoapOperations.contains("DEO"))
  private void generateDeletePurchaseRequests() {

    String soapDeletePurchaseRequestBody = """
        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Body>
            <ns2:DeletePurchase xmlns:ns2="http://www.camelbee.io/purchases/">
             {Purchase}
            </ns2:DeletePurchase>
          </soap:Body>
        </soap:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      DeletePurchase deletePurchase = new ExtendedDeletePurchase();

      deletePurchase.setId(purchase.getId());
      deletePurchase.setSalesChannel(purchase.getSalesChannel());

      String deletePurchaseRequest = serialize(deletePurchase);
      deletePurchaseRequest = getStringValueBetweenPurchaseElements("<DeletePurchase>(.*?)</DeletePurchase>", deletePurchaseRequest);
      deletePurchaseRequest = soapDeletePurchaseRequestBody.replace(" {Purchase}", deletePurchaseRequest);

      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), deletePurchaseRequest, false);
    });

  }

  private void generateDeleteOrderForPurchaseResponses() {

    String soapDeletePurchaseResponseBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pur="http://www.camelbee.io/purchases/">
          <soapenv:Header/>
          <soapenv:Body>
            <pur:DeletePurchaseResponse/>
          </soapenv:Body>
        </soapenv:Envelope>
        """;

    writeToFile("deletepurchase", "deletepurchase-success-response", soapDeletePurchaseResponseBody, true);

    List<RequestResponseScenario> errorFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = soapErrorMapper.domainOrderToSoapError(o.getError());

      String errorSoapBody = soapFaultBody.replace("{ERROR_CODE}", error.getCode()).replace("{ERROR_MESSAGE}", error.getMessage());

      writeToFile("deletepurchase", o.getName().replace("deleteorder", "deletepurchase"), errorSoapBody, true);
    });

  }
#end

#if($backendSoapOperations.contains("REO"))
  private void generateReplacePurchaseRequests() {

    String soapReplacePurchaseRequestBody = """
        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Body>
            <ns2:ReplacePurchase xmlns:ns2="http://www.camelbee.io/purchases/">
             {Purchase}
            </ns2:ReplacePurchase>
          </soap:Body>
        </soap:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      ReplacePurchase replacePurchase = new ExtendedReplacePurchase();
      replacePurchase.setPurchase(purchase);

      String replacePurchaseRequest = serialize(replacePurchase);
      replacePurchaseRequest = getStringValueBetweenPurchaseElements("<ReplacePurchase>(.*?)</ReplacePurchase>", replacePurchaseRequest);
      replacePurchaseRequest = soapReplacePurchaseRequestBody.replace(" {Purchase}", replacePurchaseRequest);

      writeToFile("replacepurchase", o.getName().replace("replaceorder", "replacepurchase"), replacePurchaseRequest, false);
    });

  }

  private void generateReplaceOrderForPurchaseResponses() {

    String soapReplacePurchaseResponseBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pur="http://www.camelbee.io/purchases/">
          <soapenv:Header/>
          <soapenv:Body>
            <pur:ReplacePurchaseResponse>
            <!--Optional:-->
            <return>
             {Purchase}
            </return>
            </pur:ReplacePurchaseResponse>
          </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      ReplacePurchaseResponse replacePurchaseResponse = new ExtendedReplacePurchaseResponse();
      replacePurchaseResponse.setReturn(purchase);

      String replacePurchase = serialize(replacePurchaseResponse);
      replacePurchase = getStringValueBetweenPurchaseElements("<return>(.*?)</return>", replacePurchase);
      replacePurchase = soapReplacePurchaseResponseBody.replace("{Purchase}", replacePurchase);

      writeToFile("replacepurchase", o.getName(), replacePurchase, true);
    });

    List<RequestResponseScenario> errorFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = soapErrorMapper.domainOrderToSoapError(o.getError());

      String errorSoapBody = soapFaultBody.replace("{ERROR_CODE}", error.getCode()).replace("{ERROR_MESSAGE}", error.getMessage());

      writeToFile("replacepurchase", o.getName(), errorSoapBody, true);
    });

  }
#end

#if($backendSoapOperations.contains("UPO"))
  private void generateUpdatePurchaseRequests() {

    String soapReplacePurchaseRequestBody = """
        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Body>
            <ns2:UpdatePurchase xmlns:ns2="http://www.camelbee.io/purchases/">
             {Purchase}
            </ns2:UpdatePurchase>
          </soap:Body>
        </soap:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      UpdatePurchase updatePurchase = new ExtendedUpdatePurchase();
      updatePurchase.setPurchase(purchase);

      String updatePurchaseRequest = serialize(updatePurchase);
      updatePurchaseRequest = getStringValueBetweenPurchaseElements("<UpdatePurchase>(.*?)</UpdatePurchase>", updatePurchaseRequest);
      updatePurchaseRequest = soapReplacePurchaseRequestBody.replace(" {Purchase}", updatePurchaseRequest);

      writeToFile("updatepurchase", o.getName().replace("updateorder", "updatepurchase"), updatePurchaseRequest, false);
    });

  }

  private void generateUpdateOrderForPurchaseResponses() {

    String soapUpdatePurchaseResponseBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pur="http://www.camelbee.io/purchases/">
          <soapenv:Header/>
          <soapenv:Body>
            <pur:UpdatePurchaseResponse>
            <!--Optional:-->
            <return>
             {Purchase}
            </return>
            </pur:UpdatePurchaseResponse>
          </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      UpdatePurchaseResponse updatePurchaseResponse = new ExtendedUpdatePurchaseResponse();
      updatePurchaseResponse.setReturn(purchase);

      String updatePurchase = serialize(updatePurchaseResponse);
      updatePurchase = getStringValueBetweenPurchaseElements("<return>(.*?)</return>", updatePurchase);
      updatePurchase = soapUpdatePurchaseResponseBody.replace("{Purchase}", updatePurchase);

      writeToFile("updatepurchase", o.getName(), updatePurchase, true);
    });

    List<RequestResponseScenario> errorFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = soapErrorMapper.domainOrderToSoapError(o.getError());

      String errorSoapBody = soapFaultBody.replace("{ERROR_CODE}", error.getCode()).replace("{ERROR_MESSAGE}", error.getMessage());

      writeToFile("updatepurchase", o.getName(), errorSoapBody, true);
    });

  }
#end

#if($backendSoapOperations.contains("GEO"))
  private void generateGetPurchaseRequests() {

    String soapGetPurchaseRequestBody = """
        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Body>
            <ns2:GetPurchase xmlns:ns2="http://www.camelbee.io/purchases/">
             {Purchase}
            </ns2:GetPurchase>
          </soap:Body>
        </soap:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      GetPurchase getPurchase = new ExtendedGetPurchase();
      getPurchase.setId(purchase.getId());
      getPurchase.setSalesChannel("ONLINE");

      String getPurchaseRequest = serialize(getPurchase);
      getPurchaseRequest = getStringValueBetweenPurchaseElements("<GetPurchase>(.*?)</GetPurchase>", getPurchaseRequest);
      getPurchaseRequest = soapGetPurchaseRequestBody.replace(" {Purchase}", getPurchaseRequest);

      writeToFile("getpurchase", o.getName(), getPurchaseRequest, false);
    });

  }

  private void generateGetOrderForPurchaseResponses() {

    String soapGetPurchaseResponseBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pur="http://www.camelbee.io/purchases/">
          <soapenv:Header/>
          <soapenv:Body>
            <pur:GetPurchaseResponse>
            <!--Optional:-->
            <return>
             {Purchase}
            </return>
            </pur:GetPurchaseResponse>
          </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderForPurchaseResponses();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      GetPurchaseResponse getPurchaseResponse = new ExtendedGetPurchaseResponse();
      getPurchaseResponse.setReturn(purchase);

      String getPurchase = serialize(getPurchaseResponse);
      getPurchase = getStringValueBetweenPurchaseElements("<return>(.*?)</return>", getPurchase);
      getPurchase = soapGetPurchaseResponseBody.replace("{Purchase}", getPurchase);

      writeToFile("getpurchase", o.getName(), getPurchase, true);
    });

    List<RequestResponseScenario> errorFiles = GetOrderDomainTestDataProducer.generateGetOrderErrorForPurchaseErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = soapErrorMapper.domainOrderToSoapError(o.getError());

      String errorSoapBody = soapFaultBody.replace("{ERROR_CODE}", error.getCode()).replace("{ERROR_MESSAGE}", error.getMessage());

      writeToFile("getpurchase", o.getName(), errorSoapBody, true);
    });

  }
#end

#if($backendSoapOperations.contains("LSO"))
  private void generateListPurchasesRequests() {

    String soapListPurchasesRequestBody = """
        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
          <soap:Body>
            <ns2:ListPurchases xmlns:ns2="http://www.camelbee.io/purchases/">
             {Purchase}
            </ns2:ListPurchases>
          </soap:Body>
        </soap:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = ListOrdersDomainTestDataProducer.generateListOrdersRequests();

    orderFiles.stream().forEach(o -> {
      Purchase purchase = soapPurchaseMapper.domainOrderToSoapPurchase(o.getOrder());

      ListPurchases listPurchases = new ExtendedListPurchases();
      listPurchases.setSalesChannel(purchase.getSalesChannel());
      listPurchases.setPage(Integer.parseInt(o.getPage()));
      listPurchases.setPageSize(Integer.parseInt(o.getPageSize()));

      String listPurchasesRequest = serialize(listPurchases);
      listPurchasesRequest = getStringValueBetweenPurchaseElements("<ListPurchases>(.*?)</ListPurchases>", listPurchasesRequest);
      listPurchasesRequest = soapListPurchasesRequestBody.replace(" {Purchase}", listPurchasesRequest);

      writeToFile("listpurchases", o.getName(), listPurchasesRequest, false);
    });

  }

  private void generateListOrdersResponse() {

    String soapListPurchaseResponseBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:pur="http://www.camelbee.io/purchases/">
          <soapenv:Header/>
          <soapenv:Body>
            <pur:ListPurchasesResponse>
             {Purchases}
            </pur:ListPurchasesResponse>
          </soapenv:Body>
        </soapenv:Envelope>
        """;

    for (int page = 1; page < 5; page++) {
      List<RequestResponseScenario> ordersFiles = ListOrdersDomainTestDataProducer.generateListOrdersResponse(page);

      ordersFiles.stream().forEach(o -> {

        ListPurchasesResponse listPurchaseResponse = new ExtendedListPurchasesResponse();
        listPurchaseResponse.getReturn();
        listPurchaseResponse.getReturn().addAll(o.getOrders().stream().map(soapPurchaseMapper::domainOrderToSoapPurchase).toList());
        listPurchaseResponse.setTotalPages(3);
        listPurchaseResponse.setTotalPurchases(12);

        String listPurchase = serialize(listPurchaseResponse);
        listPurchase = getStringValueBetweenPurchaseElements("<ListPurchasesResponse>(.*?)</ListPurchasesResponse>", listPurchase);
        listPurchase = soapListPurchaseResponseBody.replace("{Purchases}", listPurchase);

        writeToFile("listpurchases", o.getName(), listPurchase, true);
      });
    }

    List<RequestResponseScenario> errorFiles = ListOrdersDomainTestDataProducer.generateListOrdersErrorResponse();

    errorFiles.stream().forEach(o -> {
      Error error = soapErrorMapper.domainOrderToSoapError(o.getError());

      String errorSoapBody = soapFaultBody.replace("{ERROR_CODE}", error.getCode()).replace("{ERROR_MESSAGE}", error.getMessage());

      writeToFile("listpurchases", o.getName(), errorSoapBody, true);
    });
  }
#end

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, String data, boolean copyToWiremock) {

    String fullFolderPath = "src/integration-test/resources/data/inttest/infra/soap/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(data.getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (copyToWiremock) {
      String wiremocFolderPath = "src/integration-test/resources/docker/wiremock/__files/soap/" + folder;

      FileUtils.copyFile(fullFolderPath, fileName + ".xml", wiremocFolderPath, fileName + ".xml");

    }
  }

  /**
   * Serializes an object to an XML string.
   *
   * @param object The object to serialize.
   * @return An XML string.
   * @throws JAXBException if serialization fails.
   */
  @SneakyThrows
  public static String serialize(Object object) {
    if (object == null) {
      throw new IllegalArgumentException("Object to serialize cannot be null");
    }

    JAXBContext context = JAXBContext.newInstance(object.getClass());
    Marshaller marshaller = context.createMarshaller();
    marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // Enable pretty-printing

    StringWriter writer = new StringWriter();
    marshaller.marshal(object, writer);
    return writer.toString();
  }

  private String getStringValueBetweenPurchaseElements(String regex, String data) {
    Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
    Matcher matcher = pattern.matcher(data);

    if (matcher.find()) {
      return matcher.group(1);
    } else {
      return "";
    }
  }

}

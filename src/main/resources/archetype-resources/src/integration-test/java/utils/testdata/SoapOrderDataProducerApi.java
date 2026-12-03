#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.mapper.api.SoapOrderMapper;
import ${package}.mapper.api.SoapOrderMapperImpl;
import ${package}.model.api.soap.CreateOrder;
import ${package}.model.api.soap.CreateOrdersBatch;
import ${package}.model.api.soap.DeleteOrder;
import ${package}.model.api.soap.GetOrder;
import ${package}.model.api.soap.ListOrders;
import ${package}.model.api.soap.Order;
import ${package}.model.api.soap.ReplaceOrder;
import ${package}.model.api.soap.UpdateOrder;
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
 * Generates test Json messages for various order scenarios.
 */
public class SoapOrderDataProducerApi {

  SoapOrderMapper soapOrderMapper = new SoapOrderMapperImpl();

#if($interfaceSoapOperations.contains("CRO"))
  @XmlRootElement(name = "CreateOrder")
  static class ExtendedCreateOrder extends CreateOrder {
    // No additional fields or methods are required
  }
#end

#if($interfaceSoapOperations.contains("DEO"))
  @XmlRootElement(name = "DeleteOrder")
  static class ExtendedDeleteOrder extends DeleteOrder {
    // No additional fields or methods are required
  }
#end

#if($interfaceSoapOperations.contains("UPO"))
  @XmlRootElement(name = "UpdateOrder")
  static class ExtendedUpdateOrder extends UpdateOrder {
    // No additional fields or methods are required
  }
#end

#if($interfaceSoapOperations.contains("REO"))
  @XmlRootElement(name = "ReplaceOrder")
  static class ExtendedReplaceOrder extends ReplaceOrder {
    // No additional fields or methods are required
  }
#end

#if($interfaceSoapOperations.contains("CRB"))
  @XmlRootElement(name = "CreateOrdersBatch")
  static class ExtendedCreateOrdersBatch extends CreateOrdersBatch {
    // No additional fields or methods are required
  }
#end

#if($interfaceSoapOperations.contains("GEO"))
  @XmlRootElement(name = "GetOrder")
  static class ExtendedGetOrder extends GetOrder {
    // No additional fields or methods are required
  }
#end

#if($interfaceSoapOperations.contains("LSO"))
  @XmlRootElement(name = "ListOrders")
  static class ExtendedListOrders extends ListOrders {
    // No additional fields or methods are required
  }
#end

  public static void main(String[] args) {
    new SoapOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($interfaceSoapOperations.contains("CRO"))
    generateCreateOrderRequests();
#end
#if($interfaceSoapOperations.contains("CRB"))
    generateCreateOrdersRequests();
#end
#if($interfaceSoapOperations.contains("DEO"))
    generateDeleteOrderRequests();
#end
#if($interfaceSoapOperations.contains("REO"))
    generateReplaceOrderRequests();
#end
#if($interfaceSoapOperations.contains("UPO"))
    generateUpdateOrderRequests();
#end
#if($interfaceSoapOperations.contains("GEO"))
    generateGetOrderRequests();
#end
#if($interfaceSoapOperations.contains("LSO"))
    generateListOrdersRequests();
#end
  }

#if($interfaceSoapOperations.contains("CRO"))
  private void generateCreateOrderRequests() {

    String soapCreateOrderRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:CreateOrder>
                 {Order}
              </ord:CreateOrder>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = soapOrderMapper.domainToSoapOrder(o.getOrder());

      ExtendedCreateOrder createOrder = new ExtendedCreateOrder();
      createOrder.setOrder(order);

      String createOrderRequest = serialize(createOrder);
      createOrderRequest = getStringValueBetweenOrderElements("<CreateOrder>(.*?)</CreateOrder>", createOrderRequest);
      createOrderRequest = soapCreateOrderRequestBody.replace(" {Order}", createOrderRequest);

      writeToFile("createorder", o.getName(), createOrderRequest);

    });

  }
#end

#if($interfaceSoapOperations.contains("CRB"))
  private void generateCreateOrdersRequests() {

    String soapCreateBatchOrdersRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:CreateOrdersBatch>
                 {Order}
              </ord:CreateOrdersBatch>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {

      ExtendedCreateOrdersBatch createOrdersBatch = new ExtendedCreateOrdersBatch();

      createOrdersBatch.getOrder().addAll(soapOrderMapper.domainToSoapOrders(o.getOrders()));

      String deleteOrderRequest = serialize(createOrdersBatch);
      deleteOrderRequest = getStringValueBetweenOrderElements("<CreateOrdersBatch>(.*?)</CreateOrdersBatch>", deleteOrderRequest);
      deleteOrderRequest = soapCreateBatchOrdersRequestBody.replace(" {Order}", deleteOrderRequest);

      writeToFile("createordersbatch", o.getName(), deleteOrderRequest);
    });

  }
#end

#if($interfaceSoapOperations.contains("DEO"))
  private void generateDeleteOrderRequests() {

    String soapDeleteOrderRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:DeleteOrder>
                 {Order}
              </ord:DeleteOrder>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      ExtendedDeleteOrder deleteOrder = new ExtendedDeleteOrder();
      deleteOrder.setId(o.getOrder().getId());
      deleteOrder.setSalesChannel(o.getOrder().getSalesChannel());

      String deleteOrderRequest = serialize(deleteOrder);
      deleteOrderRequest = getStringValueBetweenOrderElements("<DeleteOrder>(.*?)</DeleteOrder>", deleteOrderRequest);
      deleteOrderRequest = soapDeleteOrderRequestBody.replace(" {Order}", deleteOrderRequest);

      writeToFile("deleteorder", o.getName(), deleteOrderRequest);
    });

  }
#end

#if($interfaceSoapOperations.contains("REO"))
  private void generateReplaceOrderRequests() {

    String soapReplaceOrderRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:ReplaceOrder>
                 {Order}
              </ord:ReplaceOrder>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = soapOrderMapper.domainToSoapOrder(o.getOrder());
      ExtendedReplaceOrder replaceOrder = new ExtendedReplaceOrder();
      replaceOrder.setOrder(order);

      String replaceOrderRequest = serialize(replaceOrder);
      replaceOrderRequest = getStringValueBetweenOrderElements("<ReplaceOrder>(.*?)</ReplaceOrder>", replaceOrderRequest);
      replaceOrderRequest = soapReplaceOrderRequestBody.replace(" {Order}", replaceOrderRequest);

      writeToFile("replaceorder", o.getName(), replaceOrderRequest);
    });

  }
#end

#if($interfaceSoapOperations.contains("UPO"))
  private void generateUpdateOrderRequests() {

    String soapUpdateOrderRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:UpdateOrder>
                 {Order}
              </ord:UpdateOrder>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = soapOrderMapper.domainToSoapOrder(o.getOrder());
      ExtendedUpdateOrder updateOrder = new ExtendedUpdateOrder();
      updateOrder.setOrder(order);

      String updateOrderRequest = serialize(updateOrder);
      updateOrderRequest = getStringValueBetweenOrderElements("<UpdateOrder>(.*?)</UpdateOrder>", updateOrderRequest);
      updateOrderRequest = soapUpdateOrderRequestBody.replace(" {Order}", updateOrderRequest);

      writeToFile("updateorder", o.getName(), updateOrderRequest);
    });
  }
#end

#if($interfaceSoapOperations.contains("GEO"))
  private void generateGetOrderRequests() {

    String soapGetOrderRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:GetOrder>
                 {Order}
              </ord:GetOrder>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = GetOrderDomainTestDataProducer.generateGetOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = soapOrderMapper.domainToSoapOrder(o.getOrder());

      GetOrder getOrder = new ExtendedGetOrder();
      getOrder.setId(order.getId());
      getOrder.setSalesChannel(order.getSalesChannel());

      String getPurchaseRequest = serialize(getOrder);
      getPurchaseRequest = getStringValueBetweenOrderElements("<GetOrder>(.*?)</GetOrder>", getPurchaseRequest);
      getPurchaseRequest = soapGetOrderRequestBody.replace(" {Order}", getPurchaseRequest);

      writeToFile("getorder", o.getName(), getPurchaseRequest);
    });

  }
#end

#if($interfaceSoapOperations.contains("LSO"))
  private void generateListOrdersRequests() {

    String soapListOrdersRequestBody = """
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ord="http://www.camelbee.io/orders/">
           <soapenv:Header/>
           <soapenv:Body>
              <ord:ListOrders>
                 {Order}
              </ord:ListOrders>
           </soapenv:Body>
        </soapenv:Envelope>
        """;

    List<RequestResponseScenario> orderFiles = ListOrdersDomainTestDataProducer.generateListOrdersRequests();

    orderFiles.stream().forEach(o -> {
      Order order = soapOrderMapper.domainToSoapOrder(o.getOrder());

      ListOrders listOrders = new ExtendedListOrders();
      listOrders.setSalesChannel(order.getSalesChannel());
      listOrders.setPage(Integer.parseInt(o.getPage()));
      listOrders.setPageSize(Integer.parseInt(o.getPageSize()));
      listOrders.setCursor("");

      String listOrdersRequest = serialize(listOrders);
      listOrdersRequest = getStringValueBetweenOrderElements("<ListOrders>(.*?)</ListOrders>", listOrdersRequest);
      listOrdersRequest = soapListOrdersRequestBody.replace(" {Order}", listOrdersRequest);

      writeToFile("listorders", o.getName(), listOrdersRequest);
    });

  }
#end

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, String data) {

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/soap/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(data.getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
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

  private String getStringValueBetweenOrderElements(String regex, String data) {
    Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
    Matcher matcher = pattern.matcher(data);

    if (matcher.find()) {
      return matcher.group(1);
    } else {
      return "";
    }
  }

}

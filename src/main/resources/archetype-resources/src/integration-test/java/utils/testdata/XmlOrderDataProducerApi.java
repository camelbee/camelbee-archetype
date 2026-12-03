## Velocity template with simplified operation flag calculation for interfaces
#set($interfacesNameList = $interfaces.split(","))
#set($interfacesDetailsList = $interfacesDetails.split(","))
#set($interfacesOperationsList = $interfacesOperations.split(","))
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
#set($xmlEventLSOenabled = false)
#set($xmlEventCROenabled = false)
#set($xmlEventDEOenabled = false)
#set($xmlEventREOenabled = false)
#set($xmlEventUPOenabled = false)
#set($xmlEventGEOenabled = false)
#set($xmlEventCRBenabled = false)
##
## Get the number of interfaces
#set($interfacesCount = $interfacesDetailsList.size())
##
## Check for operations requiring AVRO
## Handle all interfaces with a single approach
#set($lastIndex = $interfacesCount - 1)
#foreach($i in [0..$lastIndex])
#set($interfaceFormats = $interfacesDetailsList.get($i))
#set($interfaceOps = $interfacesOperationsList.get($i))
#set($interfaceName = $interfacesNameList.get($i))
##
## Check if this interface supports AVRO
#if($interfaceFormats.contains("XML"))
## Check which operations it supports and set flags
#if($interfaceOps.contains("LSO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventLSOenabled = true)
#else
#set($xmlLSOenabled = true)
#end
#end
#if($interfaceOps.contains("CRO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventCROenabled = true)
#else
#set($xmlCROenabled = true)
#end
#end
#if($interfaceOps.contains("DEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventDEOenabled = true)
#else
#set($xmlDEOenabled = true)
#end
#end
#if($interfaceOps.contains("REO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventREOenabled = true)
#else
#set($xmlREOenabled = true)
#end
#end
#if($interfaceOps.contains("UPO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventUPOenabled = true)
#else
#set($xmlUPOenabled = true)
#end
#end
#if($interfaceOps.contains("GEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventGEOenabled = true)
#else
#set($xmlGEOenabled = true)
#end
#end
#if($interfaceOps.contains("CRB"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($xmlEventCRBenabled = true)
#else
#set($xmlCRBenabled = true)
#end
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.mapper.api.XmlOrderMapper;
import ${package}.mapper.api.XmlOrderMapperImpl;
import ${package}.model.api.xml.EventType;
import ${package}.model.api.xml.Order;
import ${package}.model.api.xml.OrderEvent;
import ${package}.model.api.xml.Orders;
import ${package}.utils.XmlSerDe;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.SneakyThrows;

/**
 * Generates test Json messages for various order scenarios.
 */
public class XmlOrderDataProducerApi {

  XmlOrderMapper xmlOrderMapper = new XmlOrderMapperImpl();

  public static void main(String[] args) {
    new XmlOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($xmlCROenabled)
    generateCreateOrderRequests();
#end
#if($xmlCRBenabled)
    generateCreateOrdersRequests();
#end
#if($xmlDEOenabled)
    generateDeleteOrderRequests();
#end
#if($xmlREOenabled)
    generateReplaceOrderRequests();
#end
#if($xmlUPOenabled)
    generateUpdateOrderRequests();
#end

#if($xmlEventLSOenabled || $xmlEventCROenabled || $xmlEventDEOenabled || $xmlEventREOenabled || $xmlEventUPOenabled || $xmlEventGEOenabled || $xmlEventCRBenabled)
    generateOrderEventRequests();
#end
  }

#if($xmlCROenabled)
  private void generateCreateOrderRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = xmlOrderMapper.domainToXmlOrder(o.getOrder());
      writeToFile("createorder", o.getName(), order);
    });

  }
#end

#if($xmlCRBenabled)
  private void generateCreateOrdersRequests() {

    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {

      Orders orders = new Orders();
      orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders(o.getOrders()));

      writeToFile("createordersbatch", o.getName(), orders);
    });

  }
#end

#if($xmlDEOenabled)
  private void generateDeleteOrderRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = xmlOrderMapper.domainToXmlOrder(o.getOrder());
      writeToFile("deleteorder", o.getName(), order);
    });

  }
#end

#if($xmlREOenabled)
  private void generateReplaceOrderRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = xmlOrderMapper.domainToXmlOrder(o.getOrder());
      writeToFile("replaceorder", o.getName(), order);
    });

  }
#end

#if($xmlUPOenabled)
  private void generateUpdateOrderRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = xmlOrderMapper.domainToXmlOrder(o.getOrder());
      writeToFile("updateorder", o.getName(), order);
    });
  }
#end

#if($xmlEventLSOenabled || $xmlEventCROenabled || $xmlEventDEOenabled || $xmlEventREOenabled || $xmlEventUPOenabled || $xmlEventGEOenabled || $xmlEventCRBenabled)
  // New method for generating OrderEvent test data
  private void generateOrderEventRequests() {
    // Generate events for different operation types
#if($xmlEventCROenabled)
    List<RequestResponseScenario> createOrderScenarios = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();
    createOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.CREATEORDER);
      writeToFile("orderevents/createorder", s.getName(), event);
    });
#end

#if($xmlEventCRBenabled)
    List<RequestResponseScenario> createOrdersBatchScenarios = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();
    createOrdersBatchScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForBatch(s, EventType.CREATEORDERSBATCH);
      writeToFile("orderevents/createordersbatch", s.getName(), event);
    });
#end

#if($xmlEventUPOenabled)
    List<RequestResponseScenario> updateOrderScenarios = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();
    updateOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.UPDATEORDER);
      writeToFile("orderevents/updateorder", s.getName(), event);
    });
#end

#if($xmlEventDEOenabled)
    List<RequestResponseScenario> deleteOrderScenarios = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();
    deleteOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForDelete(s, EventType.DELETEORDER);
      writeToFile("orderevents/deleteorder", s.getName(), event);
    });
#end

#if($xmlEventREOenabled)
    List<RequestResponseScenario> replaceOrderScenarios = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();
    replaceOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.REPLACEORDER);
      writeToFile("orderevents/replaceorder", s.getName(), event);
    });
#end

#if($xmlEventGEOenabled)
    List<RequestResponseScenario> getOrderScenarios = GetOrderDomainTestDataProducer.generateGetOrderRequests();
    getOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForGet(s, EventType.GETORDER);
      writeToFile("orderevents/getorder", s.getName(), event);
    });
#end

#if($xmlEventLSOenabled)
    List<RequestResponseScenario> listOrdersScenarios = ListOrdersDomainTestDataProducer.generateListOrdersRequests();
    listOrdersScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForList(s, EventType.LISTORDERS);
      writeToFile("orderevents/listorders", s.getName(), event);
    });
#end
  }

#if($xmlEventCROenabled || $xmlEventUPOenabled || $xmlEventREOenabled)
  // Helper methods to build OrderEvent objects manually
  private OrderEvent buildOrderEvent(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID().toString());
    event.setRequestId(UUID.randomUUID().toString());
    event.setTimestamp(LocalDateTime.now());

    if (scenario.getOrder() != null) {
      Order order = xmlOrderMapper.domainToXmlOrder(scenario.getOrder());
      event.setOrder(order);
      event.setSalesChannel(order.getSalesChannel());
      if (order.getId() != null) {
        event.setId(order.getId());
      }
    }

    return event;
  }
#end

#if($xmlEventCRBenabled)
  private OrderEvent buildOrderEventForBatch(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID().toString());
    event.setRequestId(UUID.randomUUID().toString());
    event.setTimestamp(LocalDateTime.now());

    if (scenario.getOrders() != null && !scenario.getOrders().isEmpty()) {
      Orders orders = new Orders();
      orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders(scenario.getOrders()));
      event.setOrders(orders);
      if (!orders.getOrder().isEmpty()) {
        event.setSalesChannel(orders.getOrder().get(0).getSalesChannel());
      }
    }

    return event;
  }
#end

#if($xmlEventDEOenabled)
  private OrderEvent buildOrderEventForDelete(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID().toString());
    event.setRequestId(UUID.randomUUID().toString());
    event.setTimestamp(LocalDateTime.now());

    if (scenario.getOrder() != null) {
      event.setId(scenario.getOrder().getId());
      event.setSalesChannel(scenario.getOrder().getSalesChannel());
    }

    return event;
  }
#end

#if($xmlEventGEOenabled)
  private OrderEvent buildOrderEventForGet(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID().toString());
    event.setRequestId(UUID.randomUUID().toString());
    event.setTimestamp(LocalDateTime.now());

    if (scenario.getOrder() != null) {
      event.setId(scenario.getOrder().getId());
      event.setSalesChannel(scenario.getOrder().getSalesChannel());
    }

    return event;
  }
#end

#if($xmlEventLSOenabled)
  private OrderEvent buildOrderEventForList(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID().toString());
    event.setRequestId(UUID.randomUUID().toString());
    event.setTimestamp(LocalDateTime.now());

    // Set pagination parameters
    if (scenario.getPage() != null) {
      event.setPage(Integer.parseInt(scenario.getPage()));
    } else {
      event.setPage(1);
    }

    if (scenario.getPageSize() != null) {
      event.setPageSize(Integer.parseInt(scenario.getPageSize()));
    } else {
      event.setPageSize(20);
    }

    if (scenario.getSalesChannel() != null) {
      event.setSalesChannel(scenario.getSalesChannel());
    } else {
      event.setSalesChannel("DEFAULT");
    }

    return event;
  }
#end

#end
  @SneakyThrows
  public static void writeToFile(String folder, String fileName, Order xmlObject) {

    XmlSerDe<Order> jsonSerDe = new XmlSerDe<>(Order.class);

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/xml/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(jsonSerDe.serialize(xmlObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @SneakyThrows
  public static void writeToFile(String folder, String fileName, Orders xmlObject) {

    XmlSerDe<Orders> jsonSerDe = new XmlSerDe<>(Orders.class);

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/xml/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(jsonSerDe.serialize(xmlObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

#if($xmlEventLSOenabled || $xmlEventCROenabled || $xmlEventDEOenabled || $xmlEventREOenabled || $xmlEventUPOenabled || $xmlEventGEOenabled || $xmlEventCRBenabled)
  // New writeToFile method for OrderEvent
  @SneakyThrows
  public static void writeToFile(String folder, String fileName, OrderEvent xmlObject) {
    XmlSerDe<OrderEvent> xmlSerDe = new XmlSerDe<>(OrderEvent.class);

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/xml/" + folder;
    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".xml")) {
      outputStream.write(xmlSerDe.serialize(xmlObject).getBytes());
      System.out.printf("XML OrderEvent data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
#end
}

## Velocity template with simplified operation flag calculation for interfaces
#set($interfacesNameList = $interfaces.split(","))
#set($interfacesDetailsList = $interfacesDetails.split(","))
#set($interfacesOperationsList = $interfacesOperations.split(","))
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
#set($jsonEventLSOenabled = false)
#set($jsonEventCROenabled = false)
#set($jsonEventDEOenabled = false)
#set($jsonEventREOenabled = false)
#set($jsonEventUPOenabled = false)
#set($jsonEventGEOenabled = false)
#set($jsonEventCRBenabled = false)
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
#if($interfaceFormats.contains("JSON"))
## Check which operations it supports and set flags
#if($interfaceOps.contains("LSO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventLSOenabled = true)
#else
#set($jsonLSOenabled = true)
#end
#end
#if($interfaceOps.contains("CRO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventCROenabled = true)
#else
#set($jsonCROenabled = true)
#end
#end
#if($interfaceOps.contains("DEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventDEOenabled = true)
#else
#set($jsonDEOenabled = true)
#end
#end
#if($interfaceOps.contains("REO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventREOenabled = true)
#else
#set($jsonREOenabled = true)
#end
#end
#if($interfaceOps.contains("UPO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventUPOenabled = true)
#else
#set($jsonUPOenabled = true)
#end
#end
#if($interfaceOps.contains("GEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventGEOenabled = true)
#else
#set($jsonGEOenabled = true)
#end
#end
#if($interfaceOps.contains("CRB"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($jsonEventCRBenabled = true)
#else
#set($jsonCRBenabled = true)
#end
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.mapper.api.JsonOrderMapper;
import ${package}.mapper.api.JsonOrderMapperImpl;
import ${package}.model.api.json.Order;
#if($jsonEventLSOenabled || $jsonEventCROenabled || $jsonEventDEOenabled || $jsonEventREOenabled || $jsonEventUPOenabled || $jsonEventGEOenabled || $jsonEventCRBenabled)
import ${package}.model.api.json.OrderEvent;
import ${package}.model.api.json.OrderEvent.EventTypeEnum;
#end
import ${package}.model.api.json.Orders;
import ${package}.utils.JsonSerDe;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.SneakyThrows;

/**
 * Generates test Json messages for various order scenarios.
 */
public class JsonOrderDataProducerApi {

  JsonOrderMapper jsonOrderMapper = new JsonOrderMapperImpl();

  public static void main(String[] args) {
    new JsonOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($jsonCROenabled)
    generateCreateOrderRequests();
#end
#if($jsonCRBenabled)
    generateCreateOrdersRequests();
#end
#if($jsonDEOenabled)
    generateDeleteOrderRequests();
#end
#if($jsonREOenabled)
    generateReplaceOrderRequests();
#end
#if($jsonUPOenabled)
    generateUpdateOrderRequests();
#end

#if($jsonEventLSOenabled || $jsonEventCROenabled || $jsonEventDEOenabled || $jsonEventREOenabled || $jsonEventUPOenabled || $jsonEventGEOenabled || $jsonEventCRBenabled)
    generateOrderEventRequests();
#end
  }

#if($jsonCROenabled)
  private void generateCreateOrderRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = jsonOrderMapper.domainToJsonOrder(o.getOrder());
      writeToFile("createorder", o.getName(), order);
    });

  }
#end

#if($jsonCRBenabled)
  private void generateCreateOrdersRequests() {

    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {

      List<Order> orders = o.getOrders().stream().map(jsonOrderMapper::domainToJsonOrder).toList();

      writeToFile("createordersbatch", o.getName(), orders);
    });

  }
#end

#if($jsonDEOenabled)
  private void generateDeleteOrderRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = jsonOrderMapper.domainToJsonOrder(o.getOrder());
      writeToFile("deleteorder", o.getName(), order);
    });

  }
#end

#if($jsonREOenabled)
  private void generateReplaceOrderRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = jsonOrderMapper.domainToJsonOrder(o.getOrder());
      writeToFile("replaceorder", o.getName(), order);
    });

  }
#end

#if($jsonUPOenabled)
  private void generateUpdateOrderRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = jsonOrderMapper.domainToJsonOrder(o.getOrder());
      writeToFile("updateorder", o.getName(), order);
    });
  }
#end

#if($jsonEventLSOenabled || $jsonEventCROenabled || $jsonEventDEOenabled || $jsonEventREOenabled || $jsonEventUPOenabled || $jsonEventGEOenabled || $jsonEventCRBenabled)
  // New method for generating OrderEvent test data
  private void generateOrderEventRequests() {
    // Generate events for different operation types
#if($jsonEventCROenabled)
    List<RequestResponseScenario> createOrderScenarios = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();
    createOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventTypeEnum.CREATEORDER);
      writeToFile("orderevents/createorder", s.getName(), event);
    });
#end

#if($jsonEventCRBenabled)
    List<RequestResponseScenario> createOrdersBatchScenarios = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();
    createOrdersBatchScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForBatch(s, EventTypeEnum.CREATEORDERSBATCH);
      writeToFile("orderevents/createordersbatch", s.getName(), event);
    });
#end

#if($jsonEventUPOenabled)
    List<RequestResponseScenario> updateOrderScenarios = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();
    updateOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventTypeEnum.UPDATEORDER);
      writeToFile("orderevents/updateorder", s.getName(), event);
    });
#end

#if($jsonEventDEOenabled)
    List<RequestResponseScenario> deleteOrderScenarios = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();
    deleteOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForDelete(s, EventTypeEnum.DELETEORDER);
      writeToFile("orderevents/deleteorder", s.getName(), event);
    });
#end

#if($jsonEventREOenabled)
    List<RequestResponseScenario> replaceOrderScenarios = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();
    replaceOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventTypeEnum.REPLACEORDER);
      writeToFile("orderevents/replaceorder", s.getName(), event);
    });
#end

#if($jsonEventGEOenabled)
   List<RequestResponseScenario> getOrderScenarios = GetOrderDomainTestDataProducer.generateGetOrderRequests();
    getOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForGet(s, EventTypeEnum.GETORDER);
      writeToFile("orderevents/getorder", s.getName(), event);
    });
#end

#if($jsonEventLSOenabled)
    List<RequestResponseScenario> listOrdersScenarios = ListOrdersDomainTestDataProducer.generateListOrdersRequests();
    listOrdersScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForList(s, EventTypeEnum.LISTORDERS);
      writeToFile("orderevents/listorders", s.getName(), event);
    });
#end
  }


#if($jsonEventCROenabled || $jsonEventUPOenabled || $jsonEventREOenabled)
  // Helper methods to build OrderEvent objects manually
  private OrderEvent buildOrderEvent(RequestResponseScenario scenario, EventTypeEnum eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID());
    event.setRequestId(UUID.randomUUID());
    event.setTimestamp(OffsetDateTime.now());

    if (scenario.getOrder() != null) {
      Order order = jsonOrderMapper.domainToJsonOrder(scenario.getOrder());
      event.setOrder(order);
      event.setSalesChannel(order.getSalesChannel());
      if (order.getId() != null) {
        event.setId(order.getId());
      }
    }

    return event;
  }
#end

#if($jsonEventCRBenabled)
  private OrderEvent buildOrderEventForBatch(RequestResponseScenario scenario, EventTypeEnum eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID());
    event.setRequestId(UUID.randomUUID());
    event.setTimestamp(OffsetDateTime.now());

    if (scenario.getOrders() != null && !scenario.getOrders().isEmpty()) {
      Orders orders = new Orders();
      orders.setOrder(scenario.getOrders().stream().map(jsonOrderMapper::domainToJsonOrder).toList());
      event.setOrders(orders);
      event.setSalesChannel(orders.getOrder().get(0).getSalesChannel());
    }

    return event;
  }
#end

  #if($jsonEventDEOenabled)
  private OrderEvent buildOrderEventForDelete(RequestResponseScenario scenario, EventTypeEnum eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID());
    event.setRequestId(UUID.randomUUID());
    event.setTimestamp(OffsetDateTime.now());

    if (scenario.getOrder() != null) {
      event.setId(scenario.getOrder().getId());
      event.setSalesChannel(scenario.getOrder().getSalesChannel());
    }

    return event;
  }
#end

  #if($jsonEventGEOenabled)
  private OrderEvent buildOrderEventForGet(RequestResponseScenario scenario, EventTypeEnum eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID());
    event.setRequestId(UUID.randomUUID());
    event.setTimestamp(OffsetDateTime.now());

    if (scenario.getOrder() != null) {
      event.setId(scenario.getOrder().getId());
      event.setSalesChannel(scenario.getOrder().getSalesChannel());
    }

    return event;
  }
#end

#if($jsonEventLSOenabled)
  private OrderEvent buildOrderEventForList(RequestResponseScenario scenario, EventTypeEnum eventType) {
    OrderEvent event = new OrderEvent();
    event.setEventType(eventType);
    event.setTransactionId(UUID.randomUUID());
    event.setRequestId(UUID.randomUUID());
    event.setTimestamp(OffsetDateTime.now());

    // Set pagination parameters
    event.setPage(scenario.getPage() != null ? Integer.parseInt(scenario.getPage()) : 1);
    event.setPageSize(scenario.getPageSize() != null ? Integer.parseInt(scenario.getPageSize()) : 20);
    event.setSalesChannel(scenario.getSalesChannel() != null ? scenario.getSalesChannel() : "DEFAULT");

    return event;
  }
#end

#end


  @SneakyThrows
  public void writeToFile(String folder, String fileName, Order jsonObject) {

    JsonSerDe<Order> jsonSerDe = new JsonSerDe<>(new TypeReference<Order>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/json/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @SneakyThrows
  public void writeToFile(String folder, String fileName, List<Order> jsonObject) {

    JsonSerDe<List<Order>> jsonSerDe = new JsonSerDe<>(new TypeReference<List<Order>>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/json/" + folder;

    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("Binary data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

#if($jsonEventLSOenabled || $jsonEventCROenabled || $jsonEventDEOenabled || $jsonEventREOenabled || $jsonEventUPOenabled || $jsonEventGEOenabled || $jsonEventCRBenabled)
  // New writeToFile method for OrderEvent
  @SneakyThrows
  public void writeToFile(String folder, String fileName, OrderEvent jsonObject) {
    JsonSerDe<OrderEvent> jsonSerDe = new JsonSerDe<>(new TypeReference<OrderEvent>() {
    });

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/json/" + folder;
    Files.createDirectories(Paths.get(fullFolderPath));

    try (FileOutputStream outputStream = new FileOutputStream(fullFolderPath + "/" + fileName + ".json")) {
      outputStream.write(jsonSerDe.serialize(jsonObject).getBytes());
      System.out.printf("JSON OrderEvent data written to %s%n", fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
#end
}

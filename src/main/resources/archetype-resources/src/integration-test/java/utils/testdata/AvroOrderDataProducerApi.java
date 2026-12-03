## Velocity template with simplified operation flag calculation for interfaces
#set($interfacesNameList = $interfaces.split(","))
#set($interfacesDetailsList = $interfacesDetails.split(","))
#set($interfacesOperationsList = $interfacesOperations.split(","))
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
#set($avroEventLSOenabled = false)
#set($avroEventCROenabled = false)
#set($avroEventDEOenabled = false)
#set($avroEventREOenabled = false)
#set($avroEventUPOenabled = false)
#set($avroEventGEOenabled = false)
#set($avroEventCRBenabled = false)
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
#if($interfaceFormats.contains("AVRO"))
## Check which operations it supports and set flags
#if($interfaceOps.contains("LSO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventLSOenabled = true)
#else
#set($avroLSOenabled = true)
#end
#end
#if($interfaceOps.contains("CRO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventCROenabled = true)
#else
#set($avroCROenabled = true)
#end
#end
#if($interfaceOps.contains("DEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventDEOenabled = true)
#else
#set($avroDEOenabled = true)
#end
#end
#if($interfaceOps.contains("REO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventREOenabled = true)
#else
#set($avroREOenabled = true)
#end
#end
#if($interfaceOps.contains("UPO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventUPOenabled = true)
#else
#set($avroUPOenabled = true)
#end
#end
#if($interfaceOps.contains("GEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventGEOenabled = true)
#else
#set($avroGEOenabled = true)
#end
#end
#if($interfaceOps.contains("CRB"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($avroEventCRBenabled = true)
#else
#set($avroCRBenabled = true)
#end
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import ${package}.mapper.api.AvroOrderMapper;
import ${package}.mapper.api.AvroOrderMapperImpl;
import ${package}.model.api.avro.EventType;
import ${package}.model.api.avro.OrderEvent;
import ${package}.model.api.avro.Order;
import ${package}.model.api.avro.Orders;
import ${package}.utils.AvroSerDe;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;
import java.util.UUID;
import lombok.SneakyThrows;
import org.apache.avro.specific.SpecificRecordBase;

/**
 * Generates test Avro messages for various order scenarios.
 */
public class AvroOrderDataProducerApi {

  AvroOrderMapper avroOrderMapper = new AvroOrderMapperImpl();

  public static void main(String[] args) {
    new AvroOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($avroCROenabled)
    generateCreateOrderRequests();
#end
#if($avroCRBenabled)
    generateCreateOrdersRequests();
#end
#if($avroDEOenabled)
    generateDeleteOrderRequests();
#end
#if($avroREOenabled)
    generateReplaceOrderRequests();
#end
#if($avroUPOenabled)
    generateUpdateOrderRequests();
#end

#if($avroEventLSOenabled || $avroEventCROenabled || $avroEventDEOenabled || $avroEventREOenabled || $avroEventUPOenabled || $avroEventGEOenabled || $avroEventCRBenabled)
    generateOrderEventRequests();
#end
  }

#if($avroCROenabled)
  private void generateCreateOrderRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = avroOrderMapper.domainToAvroOrder(o.getOrder());
      writeToFile("createorder", o.getName(), order);
    });

  }
#end

#if($avroCRBenabled)
  private void generateCreateOrdersRequests() {

    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {

      Orders orders = new Orders();
      orders.setOrder(new ArrayList<>());
      orders.getOrder().addAll(o.getOrders().stream().map(avroOrderMapper::domainToAvroOrder).toList());

      writeToFile("createordersbatch", o.getName(), orders);
    });

  }
#end

#if($avroDEOenabled)
  private void generateDeleteOrderRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = avroOrderMapper.domainToAvroOrder(o.getOrder());
      writeToFile("deleteorder", o.getName(), order);
    });

  }
#end

#if($avroREOenabled)
  private void generateReplaceOrderRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = avroOrderMapper.domainToAvroOrder(o.getOrder());
      writeToFile("replaceorder", o.getName(), order);
    });

  }
#end

#if($avroUPOenabled)
  private void generateUpdateOrderRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = avroOrderMapper.domainToAvroOrder(o.getOrder());
      writeToFile("updateorder", o.getName(), order);
    });
  }
#end

#if($avroEventLSOenabled || $avroEventCROenabled || $avroEventDEOenabled || $avroEventREOenabled || $avroEventUPOenabled || $avroEventGEOenabled || $avroEventCRBenabled)
  // New method for generating OrderEvent test data
  private void generateOrderEventRequests() {
    // Generate events for different operation types
#if($avroEventCROenabled)
    List<RequestResponseScenario> createOrderScenarios = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();
    createOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.CREATEORDER);
      writeToFile("orderevents/createorder", s.getName(), event);
    });
#end

#if($avroEventCRBenabled)
    List<RequestResponseScenario> createOrdersBatchScenarios = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();
    createOrdersBatchScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForBatch(s, EventType.CREATEORDERSBATCH);
      writeToFile("orderevents/createordersbatch", s.getName(), event);
    });
#end

#if($avroEventUPOenabled)
    List<RequestResponseScenario> updateOrderScenarios = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();
    updateOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.UPDATEORDER);
      writeToFile("orderevents/updateorder", s.getName(), event);
    });
#end

#if($avroEventDEOenabled)
    List<RequestResponseScenario> deleteOrderScenarios = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();
    deleteOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForDelete(s, EventType.DELETEORDER);
      writeToFile("orderevents/deleteorder", s.getName(), event);
    });
#end

#if($avroEventREOenabled)
    List<RequestResponseScenario> replaceOrderScenarios = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();
    replaceOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.REPLACEORDER);
      writeToFile("orderevents/replaceorder", s.getName(), event);
    });
#end

#if($avroEventGEOenabled)
   List<RequestResponseScenario> getOrderScenarios = GetOrderDomainTestDataProducer.generateGetOrderRequests();
    getOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForGet(s, EventType.GETORDER);
      writeToFile("orderevents/getorder", s.getName(), event);
    });
#end

#if($avroEventLSOenabled)
    List<RequestResponseScenario> listOrdersScenarios = ListOrdersDomainTestDataProducer.generateListOrdersRequests();
    listOrdersScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForList(s, EventType.LISTORDERS);
      writeToFile("orderevents/listorders", s.getName(), event);
    });
#end
  }

#if($avroEventCROenabled || $avroEventUPOenabled || $avroEventREOenabled)
  // Helper methods to build OrderEvent objects manually
  private OrderEvent buildOrderEvent(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(Instant.now().toEpochMilli());

    if (scenario.getOrder() != null) {
      Order order = avroOrderMapper.domainToAvroOrder(scenario.getOrder());
      eventBuilder.setOrder(order);
      if (order.getSalesChannel() != null) {
        eventBuilder.setSalesChannel(order.getSalesChannel());
      }
      if (order.getId() != null) {
        eventBuilder.setId(order.getId());
      }
    }

    return eventBuilder.build();
  }
#end

#if($avroEventCRBenabled)
  private OrderEvent buildOrderEventForBatch(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(Instant.now().toEpochMilli());

    if (scenario.getOrders() != null && !scenario.getOrders().isEmpty()) {
      List<Order> orders = scenario.getOrders().stream().map(avroOrderMapper::domainToAvroOrder).toList();
      eventBuilder.setOrders(orders);
      if (!orders.isEmpty() && orders.get(0).getSalesChannel() != null) {
        eventBuilder.setSalesChannel(orders.get(0).getSalesChannel());
      }
    }

    return eventBuilder.build();
  }
#end

#if($avroEventDEOenabled)
  private OrderEvent buildOrderEventForDelete(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(Instant.now().toEpochMilli());

    if (scenario.getOrder() != null) {
      if (scenario.getOrder().getId() != null) {
        eventBuilder.setId(scenario.getOrder().getId());
      }
      if (scenario.getOrder().getSalesChannel() != null) {
        eventBuilder.setSalesChannel(scenario.getOrder().getSalesChannel());
      }
    }

    return eventBuilder.build();
  }
#end

#if($avroEventGEOenabled)
  private OrderEvent buildOrderEventForGet(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(Instant.now().toEpochMilli());

    if (scenario.getOrder() != null) {
      if (scenario.getOrder().getId() != null) {
        eventBuilder.setId(scenario.getOrder().getId());
      }
      if (scenario.getOrder().getSalesChannel() != null) {
        eventBuilder.setSalesChannel(scenario.getOrder().getSalesChannel());
      }
    }

    return eventBuilder.build();
  }
#end

#if($avroEventLSOenabled)
  private OrderEvent buildOrderEventForList(RequestResponseScenario scenario, EventType eventType) {
    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(Instant.now().toEpochMilli());

    // Set pagination parameters
    if (scenario.getPage() != null) {
      eventBuilder.setPage(Integer.parseInt(scenario.getPage()));
    } else {
      eventBuilder.setPage(1);
    }

    if (scenario.getPageSize() != null) {
      eventBuilder.setPageSize(Integer.parseInt(scenario.getPageSize()));
    } else {
      eventBuilder.setPageSize(20);
    }

    if (scenario.getSalesChannel() != null) {
      eventBuilder.setSalesChannel(scenario.getSalesChannel());
    } else {
      eventBuilder.setSalesChannel("DEFAULT");
    }

    return eventBuilder.build();
  }
#end

#end

  @SneakyThrows
  public static <T extends SpecificRecordBase> void writeToFile(String folder, String fileName, T avroObject) {

    AvroSerDe<T> avroSerDe = new AvroSerDe<>((Class<T>) avroObject.getClass());

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/avro/" + folder;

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

  }

}

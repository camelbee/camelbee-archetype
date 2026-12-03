## Velocity template with simplified operation flag calculation for interfaces
#set($interfacesNameList = $interfaces.split(","))
#set($interfacesDetailsList = $interfacesDetails.split(","))
#set($interfacesOperationsList = $interfacesOperations.split(","))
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
#set($protoEventLSOenabled = false)
#set($protoEventCROenabled = false)
#set($protoEventDEOenabled = false)
#set($protoEventREOenabled = false)
#set($protoEventUPOenabled = false)
#set($protoEventGEOenabled = false)
#set($protoEventCRBenabled = false)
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
#if($interfaceFormats.contains("PROTO"))
## Check which operations it supports and set flags
#if($interfaceOps.contains("LSO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventLSOenabled = true)
#else
#set($protoLSOenabled = true)
#end
#end
#if($interfaceOps.contains("CRO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventCROenabled = true)
#else
#set($protoCROenabled = true)
#end
#end
#if($interfaceOps.contains("DEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventDEOenabled = true)
#else
#set($protoDEOenabled = true)
#end
#end
#if($interfaceOps.contains("REO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventREOenabled = true)
#else
#set($protoREOenabled = true)
#end
#end
#if($interfaceOps.contains("UPO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventUPOenabled = true)
#else
#set($protoUPOenabled = true)
#end
#end
#if($interfaceOps.contains("GEO"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventGEOenabled = true)
#else
#set($protoGEOenabled = true)
#end
#end
#if($interfaceOps.contains("CRB"))
#if($interfaceName.equals("WEBSOCKET") || $interfaceName.equals("SSE") || $interfaceName.equals("NETTY"))
#set($protoEventCRBenabled = true)
#else
#set($protoCRBenabled = true)
#end
#end
#end
#end
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.util.JsonFormat;
import com.google.protobuf.Timestamp;
import ${package}.mapper.api.ProtoOrderMapper;
import ${package}.mapper.api.ProtoOrderMapperImpl;
import ${package}.model.api.proto.EventType;
import ${package}.model.api.proto.Order;
import ${package}.model.api.proto.OrderEvent;
import ${package}.model.api.proto.Orders;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.time.Instant;
import java.util.UUID;
import lombok.SneakyThrows;

/**
 * Generates test Proto messages for various order scenarios.
 */
public class ProtoOrderDataProducerApi {

  ProtoOrderMapper protoOrderMapper = new ProtoOrderMapperImpl();

  // Define printer once as static field
  private static final JsonFormat.Printer JSON_PRINTER = JsonFormat.printer()
      .includingDefaultValueFields()
      .preservingProtoFieldNames();

  public static void main(String[] args) {
    new ProtoOrderDataProducerApi().generateAllFiles();
  }

  public void generateAllFiles() {
#if($protoCROenabled)
    generateCreateOrderRequests();
#end
#if($protoCRBenabled)
    generateCreateOrdersRequests();
#end
#if($protoDEOenabled)
    generateDeleteOrderRequests();
#end
#if($protoREOenabled)
    generateReplaceOrderRequests();
#end
#if($protoUPOenabled)
    generateUpdateOrderRequests();
#end

#if($protoEventLSOenabled || $protoEventCROenabled || $protoEventDEOenabled || $protoEventREOenabled || $protoEventUPOenabled || $protoEventGEOenabled || $protoEventCRBenabled)
    generateOrderEventRequests();
#end
  }

#if($protoCROenabled)
  private void generateCreateOrderRequests() {

    List<RequestResponseScenario> orderFiles = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

    orderFiles.stream().forEach(o -> {
      ${package}.model.api.proto.Order order = protoOrderMapper.domainToProtoOrder(o.getOrder());
      writeToFile("createorder", o.getName(), order);
    });

  }
#end

#if($protoCRBenabled)
  private void generateCreateOrdersRequests() {

    List<RequestResponseScenario> ordersFiles = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

    ordersFiles.stream().forEach(o -> {

      Orders.Builder ordersBuilder = Orders.newBuilder();

      ordersBuilder.addAllOrder(o.getOrders().stream().map(protoOrderMapper::domainToProtoOrder).toList());

      writeToFile("createordersbatch", o.getName(), ordersBuilder.build());
    });

  }
#end

#if($protoDEOenabled)
  private void generateDeleteOrderRequests() {

    List<RequestResponseScenario> orderFiles = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = protoOrderMapper.domainToProtoOrder(o.getOrder());
      writeToFile("deleteorder", o.getName(), order);
    });

  }
#end

#if($protoREOenabled)
  private void generateReplaceOrderRequests() {

    List<RequestResponseScenario> orderFiles = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = protoOrderMapper.domainToProtoOrder(o.getOrder());
      writeToFile("replaceorder", o.getName(), order);
    });

  }
#end

#if($protoUPOenabled)
  private void generateUpdateOrderRequests() {

    List<RequestResponseScenario> orderFiles = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

    orderFiles.stream().forEach(o -> {
      Order order = protoOrderMapper.domainToProtoOrder(o.getOrder());
      writeToFile("updateorder", o.getName(), order);
    });
  }
#end

#if($protoEventLSOenabled || $protoEventCROenabled || $protoEventDEOenabled || $protoEventREOenabled || $protoEventUPOenabled || $protoEventGEOenabled || $protoEventCRBenabled)
  // New method for generating OrderEvent test data
  private void generateOrderEventRequests() {
    // Generate events for different operation types
#if($protoEventCROenabled)
    List<RequestResponseScenario> createOrderScenarios = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();
    createOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.CREATEORDER);
      writeToFile("orderevents/createorder", s.getName(), event);
    });
#end

#if($protoEventCRBenabled)
    List<RequestResponseScenario> createOrdersBatchScenarios = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();
    createOrdersBatchScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForBatch(s, EventType.CREATEORDERSBATCH);
      writeToFile("orderevents/createordersbatch", s.getName(), event);
    });
#end

#if($protoEventUPOenabled)
    List<RequestResponseScenario> updateOrderScenarios = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();
    updateOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.UPDATEORDER);
      writeToFile("orderevents/updateorder", s.getName(), event);
    });
#end

#if($protoEventDEOenabled)
    List<RequestResponseScenario> deleteOrderScenarios = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();
    deleteOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForDelete(s, EventType.DELETEORDER);
      writeToFile("orderevents/deleteorder", s.getName(), event);
    });
#end

#if($protoEventREOenabled)
    List<RequestResponseScenario> replaceOrderScenarios = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();
    replaceOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEvent(s, EventType.REPLACEORDER);
      writeToFile("orderevents/replaceorder", s.getName(), event);
    });
#end

#if($protoEventGEOenabled)
   List<RequestResponseScenario> getOrderScenarios = GetOrderDomainTestDataProducer.generateGetOrderRequests();
    getOrderScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForGet(s, EventType.GETORDER);
      writeToFile("orderevents/getorder", s.getName(), event);
    });
#end

#if($protoEventLSOenabled)
    List<RequestResponseScenario> listOrdersScenarios = ListOrdersDomainTestDataProducer.generateListOrdersRequests();
    listOrdersScenarios.stream().forEach(s -> {
      OrderEvent event = buildOrderEventForList(s, EventType.LISTORDERS);
      writeToFile("orderevents/listorders", s.getName(), event);
    });
#end
  }

#if($protoEventCROenabled || $protoEventUPOenabled || $protoEventREOenabled)
  // Helper methods to build OrderEvent objects manually
  private OrderEvent buildOrderEvent(RequestResponseScenario scenario, EventType eventType) {
    Instant now = Instant.now();
    Timestamp timestamp = Timestamp.newBuilder()
        .setSeconds(now.getEpochSecond())
        .setNanos(now.getNano())
        .build();

    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(timestamp);

    if (scenario.getOrder() != null) {
      Order order = protoOrderMapper.domainToProtoOrder(scenario.getOrder());
      eventBuilder.setOrder(order);
      if (!order.getSalesChannel().isEmpty()) {
        eventBuilder.setSalesChannel(order.getSalesChannel());
      }
      if (!order.getId().isEmpty()) {
        eventBuilder.setId(order.getId());
      }
    }

    return eventBuilder.build();
  }
#end

#if($protoEventCRBenabled)
  private OrderEvent buildOrderEventForBatch(RequestResponseScenario scenario, EventType eventType) {
    Instant now = Instant.now();
    Timestamp timestamp = Timestamp.newBuilder()
        .setSeconds(now.getEpochSecond())
        .setNanos(now.getNano())
        .build();

    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(timestamp);

    if (scenario.getOrders() != null && !scenario.getOrders().isEmpty()) {
      Orders.Builder ordersBuilder = Orders.newBuilder();
      ordersBuilder.addAllOrder(scenario.getOrders().stream().map(protoOrderMapper::domainToProtoOrder).toList());
      eventBuilder.setOrders(ordersBuilder.build());

      Order firstOrder = ordersBuilder.getOrder(0);
      if (!firstOrder.getSalesChannel().isEmpty()) {
        eventBuilder.setSalesChannel(firstOrder.getSalesChannel());
      }
    }

    return eventBuilder.build();
  }
#end

#if($protoEventDEOenabled)
  private OrderEvent buildOrderEventForDelete(RequestResponseScenario scenario, EventType eventType) {
    Instant now = Instant.now();
    Timestamp timestamp = Timestamp.newBuilder()
        .setSeconds(now.getEpochSecond())
        .setNanos(now.getNano())
        .build();

    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(timestamp);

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

#if($protoEventGEOenabled)
  private OrderEvent buildOrderEventForGet(RequestResponseScenario scenario, EventType eventType) {
    Instant now = Instant.now();
    Timestamp timestamp = Timestamp.newBuilder()
        .setSeconds(now.getEpochSecond())
        .setNanos(now.getNano())
        .build();

    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(timestamp);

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

#if($protoEventLSOenabled)
  private OrderEvent buildOrderEventForList(RequestResponseScenario scenario, EventType eventType) {
    Instant now = Instant.now();
    Timestamp timestamp = Timestamp.newBuilder()
        .setSeconds(now.getEpochSecond())
        .setNanos(now.getNano())
        .build();

    OrderEvent.Builder eventBuilder = OrderEvent.newBuilder()
        .setEventType(eventType)
        .setTransactionId(UUID.randomUUID().toString())
        .setRequestId(UUID.randomUUID().toString())
        .setTimestamp(timestamp);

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
  private void writeToFile(String folder, String fileName, GeneratedMessageV3 message) {

    String fullFolderPath = "src/integration-test/resources/data/inttest/api/proto/" + folder;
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

  }

}

#parse("/__docker_compose_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#if($interfaces.contains("GRPC"))
package ${package}.utils.clients;

import ${package}.order.grpc.OrderServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * gRPC client for black-box tests.
 * Connects to the gRPC server and calls OrderService methods.
 */
public class GrpcClient {

  private static final Logger log = LoggerFactory.getLogger(GrpcClient.class);
  private static final String GRPC_HOST = "localhost";
  private static final int GRPC_PORT = 8199;

  private ManagedChannel channel;
  private OrderServiceGrpc.OrderServiceBlockingStub blockingStub;

  /**
   * Connects to the gRPC server.
   */
  public void connect() {
    channel = ManagedChannelBuilder.forAddress(GRPC_HOST, GRPC_PORT)
        .usePlaintext()
        .build();
    blockingStub = OrderServiceGrpc.newBlockingStub(channel);
    log.info("gRPC client connected to {}:{}", GRPC_HOST, GRPC_PORT);
  }

  /**
   * Returns the blocking stub for direct method calls.
   */
  public OrderServiceGrpc.OrderServiceBlockingStub getStub() {
    if (blockingStub == null) {
      connect();
    }
    return blockingStub;
  }

  /**
   * Closes the gRPC channel.
   */
  public void close() {
    if (channel != null) {
      try {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
        channel.shutdownNow();
        Thread.currentThread().interrupt();
      }
    }
  }

  public String readResource(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) { throw new RuntimeException(e); }
  }
}
#end

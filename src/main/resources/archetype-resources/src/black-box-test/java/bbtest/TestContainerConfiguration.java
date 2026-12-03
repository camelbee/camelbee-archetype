#parse("/__ftp_flags_helper.vm")
#parse("/__docker_compose_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/**
 * TestContainers configuration for black-box tests.
 * Starts the application as a Docker container alongside backend services.
 *
 * <p>Uses {@code .withLocalCompose(true)} which means Docker Compose manages port mappings
 * directly (as defined in the compose file), not TestContainers. Ports are fixed, not random.</p>
 *
 * <p><b>Prerequisites:</b> The application must be packaged before running black-box tests,
 * as the Docker image is built from the artifacts in {@code target/}.</p>
 *
 * <pre>
 * # Build the application first
 * ./mvnw package -DskipTests
 *
 * # Then run black-box tests
 * ./mvnw verify -Pblack-box-test
#if( $framework.contains("QUARKUS"))
 *
 * # For native mode
 * ./mvnw package -Pnative -DskipTests
 * ./mvnw verify -Pblack-box-test -Dbbtest.native=true
#end
 * </pre>
 */
public class TestContainerConfiguration {

#if( $framework.contains("QUARKUS"))
  private static final String COMPOSE_FILE = System.getProperty("bbtest.native", "false").equals("true")
      ? "src/black-box-test/resources/compose-blackbox-native.yml"
      : "src/black-box-test/resources/compose-blackbox.yml";
#else
  private static final String COMPOSE_FILE = "src/black-box-test/resources/compose-blackbox.yml";
#end

  /** Application port as defined in the compose file. */
  private static final int APP_PORT = 8080;

#if( $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
  /** Keycloak port as defined in compose-backends.yml (8085:8080). */
  private static final int KEYCLOAK_PORT = 8085;
#end

  /** Maximum time to wait for the application health endpoint. */
  private static final Duration APP_STARTUP_TIMEOUT = Duration.ofMinutes(10);

  public static final DockerComposeContainer ENV = new DockerComposeContainer(
      new File(COMPOSE_FILE))
      //.withLocalCompose(true)
      .withOptions("--compatibility");

  static {

#if( $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
    ENV.withExposedService("keycloak", 8080, Wait.forListeningPort());
#end

#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
    ENV.withExposedService("qpid-broker", 5672, Wait.forLogMessage(".*" + "Qpid Broker Ready" + ".*", 1));
#end

## cassandra-init is a one-shot container (exits after schema creation).
## Same socat issue as flyway — Docker Compose depends_on handles ordering.

#if($backends.contains("CACHE") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY")))
    ENV.withExposedService("cache", 6379, Wait.forListeningPort());
#elseif($backends.contains("CACHE") && $backendsDetails.contains("INFINISPAN"))
    ENV.withExposedService("cache", 11222, Wait.forListeningPort());
#end
## Caffeine is an in-JVM cache — no container to wait for.

#if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("OLLAMA"))
    ENV.withExposedService("ollama", 11434, Wait.forListeningPort());
#end
#if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("MCP"))
    ENV.withExposedService("mcp-server", 3001, Wait.forListeningPort());
#end
#if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendsDetails.contains("QDRANT"))
## qdrant-init is a one-shot container — Docker Compose depends_on handles ordering.
    ENV.withExposedService("qdrant", 6333, Wait.forListeningPort());
#end
#if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendsDetails.contains("WEAVIATE"))
    ENV.withExposedService("weaviate", 8080, Wait.forListeningPort());
#end
#if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendsDetails.contains("PGVECTOR"))
    ENV.withExposedService("pgvector", 5432, Wait.forListeningPort());
#end
## INMEMORY embedding store is in-JVM — no container to wait for.

#if($interfaces.contains("EMAIL") || $backends.contains("EMAIL"))
    ENV.withExposedService("inbucket", 2500, Wait.forLogMessage(".*" + "POP3 listening on tcp4" + ".*", 1));
#end

#if($hasFtpInterface || $hasFtpBackend)
    // Wait on the control port (21) only — port 20 is the ACTIVE-mode data SOURCE port and
    // never listens, so waiting on it times out.
    ENV.withExposedService("ftp-server", 21, Wait.forListeningPort());
#end

#if($interfaces.contains("SFTP") || $backends.contains("SFTP"))
    ENV.withExposedService("sftp-server", 22, Wait.forListeningPort());
#end

## Flyway services are one-shot containers (exit after migration).
## With withLocalCompose(true), withExposedService creates socat ambassador containers
## that fail because the flyway container has already exited.
## Docker Compose handles ordering via depends_on: condition: service_completed_successfully.

#if($interfaces.contains("JMS") || $backends.contains("JMS"))
    ENV.withExposedService("artemis", 61616, Wait.forLogMessage(".*" + "Artemis Console available" + ".*", 1));
#end

#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
    ENV.withExposedService("broker", 9092, Wait.forListeningPort());
#end

#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
    ENV.withExposedService("mongodb", 27017, Wait.forLogMessage(".*" + "mongod startup complete" + ".*", 1));
#end

#if($interfaces.contains("AWSSQS") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $interfaces.contains("AWSDYNAMODB") || $backends.contains("AWSDYNAMODB") || $interfaces.contains("AWSS3") || $backends.contains("AWSS3"))
    ENV.withExposedService("localstack", 4566,
        Wait.forLogMessage(".*LOCALSTACK_INIT_COMPLETE.*", 1)
            .withStartupTimeout(Duration.ofMinutes(3)));
#end

#if($interfaces.contains("MQTT") || $backends.contains("MQTT"))
    ENV.withExposedService("mosquitto", 9092, Wait.forLogMessage(".*" + "mosquitto version" + ".*", 1));
    ENV.withExposedService("mosquitto", 9092, Wait.forLogMessage(".*" + "running" + ".*", 1));
#end

#if($interfaces.contains("RABBITMQ") || $backends.contains("RABBITMQ"))
    ENV.withExposedService("rabbitmq", 15672, Wait.forListeningPort());
#end

#if($backends.contains("REST") || $backends.contains("SOAP"))
    ENV.withExposedService("wiremock", 8080, Wait.forListeningPort());
#end

#if($interfaces.contains("SSE") || $backends.contains("SSE"))
    ENV.withExposedService("sse", 8094, Wait.forListeningPort()).withExposedService("sse", 8093, Wait.forListeningPort());
#end

#if($interfaces.contains("NETTY") || $backends.contains("NETTY"))
    ENV.withExposedService("netty", 8092, Wait.forListeningPort()).withExposedService("netty", 8093, Wait.forListeningPort());
#end

    ENV.start();

    // Wait for the application health endpoint (uses fixed port from compose file).
    // Quarkus: use /health/live (liveness only) — Camel registers route health checks as
    // readiness probes, and those call blocking operations (e.g. Kafka lock, Cassandra CQL)
    // on the vert.x event loop thread, which hangs the HTTP response entirely.
    // Liveness is a lightweight "HTTP server is up" check with no Camel involvement.
    // SpringBoot: /health works fine because health checks run on a separate thread pool.
#if( $framework.contains("QUARKUS"))
    waitForHealthEndpoint("http://localhost:" + APP_PORT + "/health/live", APP_STARTUP_TIMEOUT);
#else
    waitForHealthEndpoint("http://localhost:" + APP_PORT + "/health", APP_STARTUP_TIMEOUT);
#end

  }

  /**
   * Waits for the application health endpoint to return HTTP 200.
   */
  private static void waitForHealthEndpoint(String url, Duration timeout) {
    long deadline = System.currentTimeMillis() + timeout.toMillis();
    while (System.currentTimeMillis() < deadline) {
      try {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(20000);
        int responseCode = connection.getResponseCode();
        connection.disconnect();
        if (responseCode == 200) {
          return;
        }
      } catch (Exception e) {
        // Not ready yet
      }
      try {
        Thread.sleep(5000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException("Interrupted while waiting for health endpoint", e);
      }
    }
    throw new RuntimeException("Timed out waiting for health endpoint: " + url);
  }

  /**
   * Returns the application port (fixed, as defined in compose file).
   */
  public static int getAppPort() {
    return APP_PORT;
  }

  /**
   * Returns the application host.
   */
  public static String getAppHost() {
    return "localhost";
  }

#if( $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
  /**
   * Returns the keycloak port (fixed, as defined in compose-backends.yml).
   */
  public static int getKeycloakPort() {
    return KEYCLOAK_PORT;
  }

  /**
   * Returns the keycloak host.
   */
  public static String getKeycloakHost() {
    return "localhost";
  }
#end

}
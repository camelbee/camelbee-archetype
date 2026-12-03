#parse("/__ftp_flags_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($allBackendTech = 'AMQP,AWSDYNAMODB,AWSS3,AWSSNS,AWSSQS,CASSANDRA,EMAIL,FTP,SFTP,JMS,SQL,JPA,KAFKA,MONGODB,MQTT,NETTY,RABBITMQ,REST,SOAP,GRPC')
## CACHE is excluded from $allBackendTech — only Redis/Valkey/Infinispan need a container; Caffeine is in-JVM.
#set($allFrontEndTech = 'AMQP,AWSDYNAMODB,AWSS3,AWSSQS,CASSANDRA,EMAIL,FTP,SFTP,JMS,SQL,JPA,KAFKA,MONGODB,MQTT,NETTY,RABBITMQ')  ## REST and SOAP is removed, we dont need any continers when exposing them
#set($backendsArray = $backends.split(","))
#set($interfacesArray = $interfaces.split(","))

#set($foundBackend = false)

#foreach($backend in $backendsArray)
  #if($allBackendTech.contains($$backend))
    #set($foundBackend = true)
  #end
#end


#set($foundInterface = false)

#foreach($interface in $interfacesArray)
  #if($allFrontEndTech.contains($interface))
    #set($foundInterface = true)
  #end
#end

## CACHE only needs a container for Redis/Valkey/Infinispan (Caffeine is in-JVM).
#if($backends.contains("CACHE") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY") || $backendsDetails.contains("INFINISPAN")))
  #set($foundBackend = true)
#end
## LANGCHAIN4JAGENT always needs a container (WireMock for OPENAI/ANTHROPIC/MISTRALAI, ollama for OLLAMA).
#if($backends.contains("LANGCHAIN4JAGENT"))
  #set($foundBackend = true)
#end
## LANGCHAIN4JEMBEDDING needs a container for Qdrant/Weaviate/PgVector (INMEMORY is in-JVM).
#if($backends.contains("LANGCHAIN4JEMBEDDING") && ($backendsDetails.contains("QDRANT") || $backendsDetails.contains("WEAVIATE") || $backendsDetails.contains("PGVECTOR")))
  #set($foundBackend = true)
#end
package ${package}.itest;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import java.io.File;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.LogMessageWaitStrategy;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

public class TestContainerConfiguration implements QuarkusTestResourceLifecycleManager {

#if( $foundInterface || $foundBackend || $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))

  @Container
  static final DockerComposeContainer ENV = new DockerComposeContainer(
      new File("src/integration-test/resources/compose-backends.yml"))
      .withOptions("--compatibility");

  static {

  #if( $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
    ENV.withExposedService("keycloak", 8080, Wait.forListeningPort());
  #end

  #if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
    ENV.withExposedService("qpid-broker", 5672, Wait.forLogMessage(".*" + "Qpid Broker Ready" + ".*", 1));
  #end

  #if($interfaces.contains("CASSANDRA") || $backends.contains("CASSANDRA"))
      ENV.withExposedService("cassandra-init", 9042, Wait.forLogMessage(".*" + "CASSANDRA_INIT_COMPLETE" + ".*", 1).withStartupTimeout(Duration
          .ofMinutes(5)));
  #end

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

#if($interfaces.contains("SQL") || $backends.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("JPA"))

#if( $interfacesDetails.contains("MARIADB") || $backendsDetails.contains("MARIADB"))
      ENV.waitingFor("flyway-mariadb", Wait.forLogMessage(".*" + "Database is ready" + ".*", 1));
#end
#if( $interfacesDetails.contains("ORACLE") || $backendsDetails.contains("ORACLE"))
      ENV.waitingFor("flyway-oracle", Wait.forLogMessage(".*" + "Database is ready" + ".*", 1));
#end
#if( $interfacesDetails.contains("POSTGRESQL") || $backendsDetails.contains("POSTGRESQL"))
      ENV.waitingFor("flyway-postgresql", Wait.forLogMessage(".*" + "Database is ready" + ".*", 1));
#end
#if( $interfacesDetails.contains("MYSQL") || $backendsDetails.contains("MYSQL"))
      ENV.waitingFor("flyway-mysql", Wait.forLogMessage(".*" + "Database is ready" + ".*", 1));
#end
#if( $interfacesDetails.contains("MSSQL") || $backendsDetails.contains("MSSQL"))
      ENV.waitingFor("flyway-mssql", Wait.forLogMessage(".*" + "Database is ready" + ".*", 1));
#end
#if( $interfacesDetails.contains("DB2") || $backendsDetails.contains("DB2"))
      ENV.waitingFor("flyway-db2", Wait.forLogMessage(".*" + "Database is ready" + ".*", 1).withStartupTimeout(Duration.ofMinutes(6)));
#end

#end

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

  #if($backends.contains("CACHE") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY")))
    ENV.withExposedService("cache", 6379,
        Wait.forLogMessage(".*Ready to accept connections.*", 1).withStartupTimeout(Duration.ofMinutes(2)));
  #end

  #if($backends.contains("CACHE") && $backendsDetails.contains("INFINISPAN"))
    ENV.withExposedService("cache", 11222,
        Wait.forLogMessage(".*ISPN080001.*", 1).withStartupTimeout(Duration.ofMinutes(2)));
  #end

  #if($backends.contains("REST") || $backends.contains("SOAP") || ($backends.contains("LANGCHAIN4JAGENT") && ($backendsDetails.contains("OPENAI") || $backendsDetails.contains("ANTHROPIC") || $backendsDetails.contains("MISTRALAI"))))
     ENV.withExposedService("wiremock", 8080, Wait.forListeningPort());
  #end

  #if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("OLLAMA"))
      ENV.waitingFor("ollama", Wait.forLogMessage(".*OLLAMA_INIT_COMPLETE.*", 1).withStartupTimeout(Duration.ofMinutes(10)));
  #end

  #if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("MCP"))
      ENV.withExposedService("mcp-server", 3001, Wait.forListeningPort());
  #end

  #if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendsDetails.contains("QDRANT"))
      ENV.waitingFor("qdrant-init", Wait.forLogMessage(".*QDRANT_INIT_COMPLETE.*", 1).withStartupTimeout(Duration.ofMinutes(2)));
  #end

  #if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendsDetails.contains("WEAVIATE"))
      ENV.withExposedService("weaviate", 8080, Wait.forListeningPort());
      ENV.waitingFor("weaviate-init", Wait.forLogMessage(".*WEAVIATE_INIT_COMPLETE.*", 1).withStartupTimeout(Duration.ofMinutes(2)));
  #end

  #if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendsDetails.contains("PGVECTOR"))
      ENV.withExposedService("pgvector", 5432,
          Wait.forLogMessage(".*database system is ready to accept connections.*", 2).withStartupTimeout(Duration.ofMinutes(2)));
  #end

  #if($interfaces.contains("SSE") || $backends.contains("SSE"))
      ENV.withExposedService("sse", 8094, Wait.forListeningPort()).withExposedService("sse", 8093, Wait.forListeningPort());
   #end

  #if($interfaces.contains("NETTY") || $backends.contains("NETTY"))
      ENV.withExposedService("netty", 8092, Wait.forListeningPort()).withExposedService("netty", 8093, Wait.forListeningPort());
  #end

  }

#end


  @Override
  public Map<String, String> start() {
    var configOverrides = new HashMap<String, String>();
#if( $foundInterface || $foundBackend || $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))

    ENV.start();
#end

    return configOverrides;
  }


  @Override
  public void stop() {
    // Managed by the @Container and @Testcontainer tag
  }

}

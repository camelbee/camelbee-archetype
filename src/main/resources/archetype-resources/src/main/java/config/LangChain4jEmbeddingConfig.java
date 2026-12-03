#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
#if($backendLangChain4jEmbeddingDetails.contains("QDRANT"))
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
#elseif($backendLangChain4jEmbeddingDetails.contains("WEAVIATE"))
import dev.langchain4j.store.embedding.weaviate.WeaviateEmbeddingStore;
#elseif($backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
#elseif($backendLangChain4jEmbeddingDetails.contains("INMEMORY"))
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
#elseif( $framework.equals("QUARKUS"))
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.eclipse.microprofile.config.inject.ConfigProperty;
#end

/**
 * LangChain4j Embedding configuration.
 *
 * <p>Produces the {@link EmbeddingModel} and {@link EmbeddingStore} beans consumed by
 * {@code LangChain4jEmbeddingProducerRoute} (and, when LANGCHAIN4JAGENT is also selected, by
 * {@code LangChain4jAgentConfig}'s RAG retrieval augmentor).
 *
 * <p>The embedding model is always {@link AllMiniLmL6V2EmbeddingModel} — a bundled ONNX model
 * requiring no API key — regardless of which vector-store vendor is selected. Only the store
 * bean varies by vendor (${backendLangChain4jEmbeddingDetails}).
 */
#if( $framework.equals("SPRINGBOOT"))
@Configuration
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
public class LangChain4jEmbeddingConfig {

#if($backendLangChain4jEmbeddingDetails.contains("QDRANT"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.qdrant.host:localhost}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.qdrant.host", defaultValue = "localhost")
#end
  String qdrantHost;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.qdrant.port:6334}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.qdrant.port", defaultValue = "6334")
#end
  int qdrantPort;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.qdrant.collection-name:${serviceName.toLowerCase()}-purchases}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.qdrant.collection-name", defaultValue = "${serviceName.toLowerCase()}-purchases")
#end
  String qdrantCollectionName;
#elseif($backendLangChain4jEmbeddingDetails.contains("WEAVIATE"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.weaviate.host:localhost:8087}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.weaviate.host", defaultValue = "localhost:8087")
#end
  String weaviateHost;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.weaviate.object-class:Purchase}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.weaviate.object-class", defaultValue = "Purchase")
#end
  String weaviateObjectClass;
#elseif($backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.pgvector.host:localhost}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.pgvector.host", defaultValue = "localhost")
#end
  String pgVectorHost;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.pgvector.port:5433}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.pgvector.port", defaultValue = "5433")
#end
  int pgVectorPort;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.pgvector.database:vectordb}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.pgvector.database", defaultValue = "vectordb")
#end
  String pgVectorDatabase;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.pgvector.user:postgres}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.pgvector.user", defaultValue = "postgres")
#end
  String pgVectorUser;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.pgvector.password:postgres}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.pgvector.password", defaultValue = "postgres")
#end
  String pgVectorPassword;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jembedding.pgvector.table:embeddings}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jembedding.pgvector.table", defaultValue = "embeddings")
#end
  String pgVectorTable;
#end

  /**
   * Embedding model bean — always the bundled ONNX AllMiniLmL6V2 model (no API key, no network
   * call), regardless of which vector-store vendor is selected.
   *
   * @return a configured {@link EmbeddingModel}
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @ApplicationScoped
  @Startup
  @Named("embeddingModel")
#end
  EmbeddingModel embeddingModel() {
    // Lazily construct the ONNX model on first use. Constructing AllMiniLmL6V2EmbeddingModel
    // loads native libraries (DJL tokenizers, ONNX Runtime) via JNI, and a JNI library cannot
    // be loaded twice in different classloaders — @QuarkusTest restarts the application in a
    // fresh classloader per test class. Unit tests resolve this bean when Camel starts the
    // routes but never invoke it, so the model (and its native libraries) only loads where
    // embeddings are actually computed: integration tests and runtime.
    return new LazyAllMiniLmL6V2EmbeddingModel();
  }

  static class LazyAllMiniLmL6V2EmbeddingModel implements EmbeddingModel {

    private volatile EmbeddingModel delegate;

    private EmbeddingModel delegate() {
      if (delegate == null) {
        synchronized (this) {
          if (delegate == null) {
            delegate = new AllMiniLmL6V2EmbeddingModel();
          }
        }
      }
      return delegate;
    }

    public dev.langchain4j.model.output.Response<dev.langchain4j.data.embedding.Embedding> embed(String text) {
      return delegate().embed(text);
    }

    public dev.langchain4j.model.output.Response<dev.langchain4j.data.embedding.Embedding> embed(TextSegment textSegment) {
      return delegate().embed(textSegment);
    }

    @Override
    public dev.langchain4j.model.output.Response<java.util.List<dev.langchain4j.data.embedding.Embedding>> embedAll(
        java.util.List<TextSegment> textSegments) {
      return delegate().embedAll(textSegments);
    }
  }

  /**
   * Embedding store bean for vendor {@code ${backendLangChain4jEmbeddingDetails}}.
   *
   * @return a configured {@link EmbeddingStore}
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @ApplicationScoped
  @Startup
  @Named("embeddingStore")
#end
  EmbeddingStore<TextSegment> embeddingStore() {
#if($backendLangChain4jEmbeddingDetails.contains("QDRANT"))
    return QdrantEmbeddingStore.builder()
        .host(qdrantHost)
        .port(qdrantPort)
        .collectionName(qdrantCollectionName)
        .build();
#elseif($backendLangChain4jEmbeddingDetails.contains("WEAVIATE"))
    return WeaviateEmbeddingStore.builder()
        .scheme("http")
        .host(weaviateHost)
        .objectClass(weaviateObjectClass)
        .avoidDups(true)
        .consistencyLevel("ALL")
        // Required for orderId/salesChannel to come back on search() results at all — without an
        // explicit metadataKeys list the GraphQL query never requests those fields. (This client
        // is a beta artifact whose search() also does not apply EmbeddingSearchRequest.filter() as
        // a server-side WHERE clause at all — see LangChain4jEmbeddingProducerRoute's client-side
        // filtering, which is what actually makes GEO/LSO exact-match correctly for this vendor.)
        .metadataKeys(java.util.List.of("orderId", "salesChannel"))
        .build();
#elseif($backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))
    return PgVectorEmbeddingStore.builder()
        .host(pgVectorHost)
        .port(pgVectorPort)
        .database(pgVectorDatabase)
        .user(pgVectorUser)
        .password(pgVectorPassword)
        .table(pgVectorTable)
        .dimension(384) // AllMiniLmL6V2's output dimension
        // The table is pre-provisioned by docker/pgvector/init-pgvector.sql — createTable(true)
        // would open a DB connection at bean construction, which breaks unit tests (no container).
        .createTable(false)
        .build();
#elseif($backendLangChain4jEmbeddingDetails.contains("INMEMORY"))
    return new InMemoryEmbeddingStore<>();
#end
  }
}

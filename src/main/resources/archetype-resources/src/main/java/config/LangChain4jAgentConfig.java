#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import dev.langchain4j.model.chat.ChatModel;
#if($backendLangChain4jAgentDetails.contains("OPENAI"))
import dev.langchain4j.model.openai.OpenAiChatModel;
#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))
import dev.langchain4j.model.anthropic.AnthropicChatModel;
#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))
import dev.langchain4j.model.mistralai.MistralAiChatModel;
#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))
import dev.langchain4j.model.ollama.OllamaChatModel;
#end
import org.apache.camel.component.langchain4j.agent.api.Agent;
import org.apache.camel.component.langchain4j.agent.api.AgentConfiguration;
import org.apache.camel.component.langchain4j.agent.api.AgentWithoutMemory;
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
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
 * LangChain4j Agent configuration.
 *
 * <p>Produces the {@link ChatModel} and {@link Agent} beans consumed by
 * {@code LangChain4jAgentProducerRoute} via {@code langchain4j-agent:...?agent=${symbol_pound}langchain4jAgent}.
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
 *
 * <p>Since the LANGCHAIN4JEMBEDDING backend is also selected, a {@link RetrievalAugmentor} is wired
 * from its embedding store/model beans, giving this agent RAG (retrieval-augmented generation)
 * automatically. This is a deliberate cross-backend wiring.
#end
 */
#if( $framework.equals("SPRINGBOOT"))
@Configuration
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
public class LangChain4jAgentConfig {

#if($backendLangChain4jAgentDetails.contains("OPENAI"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.openai.api-key:demo}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.openai.api-key", defaultValue = "demo")
#end
  String openAiApiKey;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.openai.model-name:gpt-4o-mini}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.openai.model-name", defaultValue = "gpt-4o-mini")
#end
  String openAiModelName;

  // Overridable so tests can point the agent at a WireMock stub of the chat-completions API
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.openai.base-url:http://localhost:8091/openai/v1}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.openai.base-url", defaultValue = "http://localhost:8091/openai/v1")
#end
  String openAiBaseUrl;
#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.anthropic.api-key:demo}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.anthropic.api-key", defaultValue = "demo")
#end
  String anthropicApiKey;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.anthropic.model-name:claude-haiku-4-5-20251001}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.anthropic.model-name", defaultValue = "claude-haiku-4-5-20251001")
#end
  String anthropicModelName;

  // Overridable so tests can point the agent at a WireMock stub of the messages API
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.anthropic.base-url:http://localhost:8091/anthropic/v1}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.anthropic.base-url", defaultValue = "http://localhost:8091/anthropic/v1")
#end
  String anthropicBaseUrl;
#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.mistralai.api-key:demo}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.mistralai.api-key", defaultValue = "demo")
#end
  String mistralAiApiKey;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.mistralai.model-name:mistral-small-latest}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.mistralai.model-name", defaultValue = "mistral-small-latest")
#end
  String mistralAiModelName;

  // Overridable so tests can point the agent at a WireMock stub of the chat-completions API
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.mistralai.base-url:http://localhost:8091/mistralai/v1}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.mistralai.base-url", defaultValue = "http://localhost:8091/mistralai/v1")
#end
  String mistralAiBaseUrl;
#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.ollama.base-url:http://localhost:11434}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.ollama.base-url", defaultValue = "http://localhost:11434")
#end
  String ollamaBaseUrl;

#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{${serviceName.toLowerCase()}.langchain4jagent.ollama.model-name:llama3.2:1b}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "${serviceName.toLowerCase()}.langchain4jagent.ollama.model-name", defaultValue = "llama3.2:1b")
#end
  String ollamaModelName;
#end

  /**
   * Chat model bean used by the LangChain4j agent.
   *
   * @return a configured {@link ChatModel}
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @ApplicationScoped
  @Startup
#end
  ChatModel langchain4jAgentChatModel() {
#if($backendLangChain4jAgentDetails.contains("OPENAI"))
    return OpenAiChatModel.builder()
        .baseUrl(openAiBaseUrl)
        .apiKey(openAiApiKey)
        .modelName(openAiModelName)
        .temperature(0.3)
        .maxTokens(2000)
        .build();
#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))
    return AnthropicChatModel.builder()
        .baseUrl(anthropicBaseUrl)
        .apiKey(anthropicApiKey)
        .modelName(anthropicModelName)
        .temperature(0.3)
        .maxTokens(2000)
        .build();
#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))
    return MistralAiChatModel.builder()
        .baseUrl(mistralAiBaseUrl)
        .apiKey(mistralAiApiKey)
        .modelName(mistralAiModelName)
        .temperature(0.3)
        .maxTokens(2000)
        .build();
#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))
    return OllamaChatModel.builder()
        .baseUrl(ollamaBaseUrl)
        .modelName(ollamaModelName)
        .temperature(0.3)
        // The langchain4j default is 60s — too tight for a CPU-bound local model whose first
        // call also pays the model-load cost (and MCP tool-calling makes 2+ calls per request).
        .timeout(java.time.Duration.ofMinutes(5))
        .build();
#end
  }

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
  /**
   * Retrieval augmentor built from the LANGCHAIN4JEMBEDDING backend's store/model beans — gives
   * this agent RAG automatically whenever both backends are selected together.
   *
   * @param embeddingModel the embedding model bean produced for the LANGCHAIN4JEMBEDDING backend
   * @param embeddingStore the embedding store bean produced for the LANGCHAIN4JEMBEDDING backend
   * @return a {@link RetrievalAugmentor} backed by similarity search over the embedding store
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @ApplicationScoped
#end
  RetrievalAugmentor langchain4jAgentRetrievalAugmentor(EmbeddingModel embeddingModel,
      EmbeddingStore<TextSegment> embeddingStore) {

    var retriever = EmbeddingStoreContentRetriever.builder()
        .embeddingModel(embeddingModel)
        .embeddingStore(embeddingStore)
        .maxResults(3)
        .minScore(0.6)
        .build();

    return DefaultRetrievalAugmentor.builder()
        .contentRetriever(retriever)
        .build();
  }
#end

  /**
   * Agent bean referenced by the producer route's
   * {@code langchain4j-agent:...?agent=${symbol_pound}langchain4jAgent} endpoint. Stateless (no chat
   * memory) — switch to {@code AgentWithMemory} + {@code AgentConfiguration.withChatMemoryProvider(...)}
   * (session id via the {@code CamelLangChain4jAgentMemoryId} header) for multi-turn chat.
   *
   * @param langchain4jAgentChatModel the chat model bean produced above
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
   * @param langchain4jAgentRetrievalAugmentor the RAG retrieval augmentor bean produced above
#end
   * @return a configured {@link Agent}
   */
#if( $framework.equals("SPRINGBOOT"))
  @Bean
#elseif( $framework.equals("QUARKUS"))
  @Produces
  @ApplicationScoped
  @Named("langchain4jAgent")
#end
  Agent langchain4jAgent(ChatModel langchain4jAgentChatModel#if($backends.contains("LANGCHAIN4JEMBEDDING")), RetrievalAugmentor langchain4jAgentRetrievalAugmentor#end) {

    AgentConfiguration configuration = new AgentConfiguration()
        .withChatModel(langchain4jAgentChatModel);
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
    configuration.withRetrievalAugmentor(langchain4jAgentRetrievalAugmentor);
#end

    return new AgentWithoutMemory(configuration);
  }
}

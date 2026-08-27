package com.utkarsh.startupvalidation.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2q.AllMiniLmL6V2QuantizedEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangChainConfig {

    @Bean
    public ChatLanguageModel chatLanguageModel(@Value("${gemini.api.key}") String apiKey) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/openai/")
                .modelName("gemini-3.5-flash")
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2QuantizedEmbeddingModel();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password) {
        
        // Extract host, port, dbname from jdbc:postgresql://host:port/dbname...
        // For simplicity, assuming a standard setup or using PgVectorEmbeddingStore builder
        // In a real application, you'd parse the URL or pass individual components.
        
        String cleanUrl = url.replace("jdbc:postgresql://", "");
        String[] parts = cleanUrl.split("/");
        String hostAndPort = parts[0];
        String database = parts[1].split("\\?")[0];
        String host = hostAndPort;
        int port = 5432;
        if(hostAndPort.contains(":")) {
            host = hostAndPort.split(":")[0];
            port = Integer.parseInt(hostAndPort.split(":")[1]);
        }

        return PgVectorEmbeddingStore.builder()
                .host(host)
                .port(port)
                .database(database)
                .user(username)
                .password(password)
                .table("vector_store")
                .dimension(384) // AllMiniLmL6V2 dimension
                .build();
    }

    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(5)
                .minScore(0.7)
                .build();
    }

    @Bean
    public WebSearchEngine webSearchEngine(@Value("${tavily.api.key:YOUR_TAVILY_API_KEY}") String tavilyApiKey) {
        if (tavilyApiKey == null || tavilyApiKey.isEmpty() || tavilyApiKey.equals("YOUR_TAVILY_API_KEY")) {
            System.err.println("WARNING: Tavily API Key is missing. Web search will fail if called.");
            return TavilyWebSearchEngine.builder().apiKey("dummy_key_to_prevent_startup_crash").build();
        }
        return TavilyWebSearchEngine.builder()
                .apiKey(tavilyApiKey)
                .build();
    }
}

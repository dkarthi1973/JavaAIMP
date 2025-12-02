package com.aimp.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Configuration for Ollama AI integration
 * Provides multiple LLM models for different use cases with 5-minute timeout
 */
@Configuration
public class OllamaConfig {

    @Value("${spring.ai.ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${spring.ai.ollama.timeout.read:300}")
    private int readTimeoutSeconds;

    @Value("${spring.ai.ollama.timeout.connect:10}")
    private int connectTimeoutSeconds;

    @Bean
    public OllamaApi ollamaApi() {
        // Create HttpClient with configured timeouts for long-running LLM operations
        // Read timeout: 5 minutes (300 seconds) for LLM response generation
        // Connect timeout: 10 seconds for initial connection
        HttpClient httpClient = HttpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutSeconds * 1000)
            .responseTimeout(Duration.ofSeconds(readTimeoutSeconds))
            .doOnConnected(conn ->
                conn.addHandlerLast(new ReadTimeoutHandler(readTimeoutSeconds, TimeUnit.SECONDS))
                    .addHandlerLast(new WriteTimeoutHandler(readTimeoutSeconds, TimeUnit.SECONDS))
            );

        // Create WebClient with the configured HttpClient (for reactive calls)
        WebClient.Builder webClientBuilder = WebClient.builder()
            .baseUrl(ollamaBaseUrl)
            .clientConnector(new ReactorClientHttpConnector(httpClient));

        // Create RestClient for blocking calls (also needs timeout)
        org.springframework.web.client.RestClient.Builder restClientBuilder =
            org.springframework.web.client.RestClient.builder()
                .baseUrl(ollamaBaseUrl);

        // OllamaApi constructor requires both RestClient.Builder and WebClient.Builder
        return new OllamaApi(ollamaBaseUrl, restClientBuilder, webClientBuilder);
    }

    /**
     * Llama3.1 Chat Client - For general-purpose reasoning and user interaction
     */
    @Bean(name = "llamaChatClient")
    public ChatClient llamaChatClient(OllamaApi ollamaApi) {
        OllamaChatModel chatModel = OllamaChatModel.builder()
            .withOllamaApi(ollamaApi)
            .withDefaultOptions(OllamaOptions.create()
                .withModel("llama3.1")
                .withTemperature(0.7)
                .withTopP(0.9))
            .build();

        return ChatClient.builder(chatModel).build();
    }

    /**
     * Mistral Chat Client - For code generation and playbook creation
     */
    @Bean(name = "mistralChatClient")
    public ChatClient mistralChatClient(OllamaApi ollamaApi) {
        OllamaChatModel chatModel = OllamaChatModel.builder()
            .withOllamaApi(ollamaApi)
            .withDefaultOptions(OllamaOptions.create()
                .withModel("mistral")
                .withTemperature(0.5)
                .withTopP(0.8))
            .build();

        return ChatClient.builder(chatModel).build();
    }

    /**
     * DeepSeek-R1 Chat Client - For complex reasoning and multi-step planning
     */
    @Bean(name = "deepseekChatClient")
    public ChatClient deepseekChatClient(OllamaApi ollamaApi) {
        OllamaChatModel chatModel = OllamaChatModel.builder()
            .withOllamaApi(ollamaApi)
            .withDefaultOptions(OllamaOptions.create()
                .withModel("deepseek-r1")
                .withTemperature(0.6)
                .withTopP(0.85))
            .build();

        return ChatClient.builder(chatModel).build();
    }

    /**
     * General-purpose Chat Client (default to Llama3.1)
     */
    @Bean(name = "defaultChatClient")
    public ChatClient defaultChatClient(OllamaApi ollamaApi) {
        return llamaChatClient(ollamaApi);
    }
}

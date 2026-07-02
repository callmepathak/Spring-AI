package com.sachin.learn_spring_ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(10)
                .build();
    }
}
/*
ChatClient is Spring AI's high-level API for interacting with an LLM.
We configure it as a Spring bean so it can be reused across the application,
use the configured ChatModel, support features like tool calling and prompt
customization, and avoid manually handling HTTP requests, authentication,
and response parsing.
 */

/*
An Advisor is like a middleware or interceptor.

It can:
log requests
modify prompts
add memory
add authentication
monitor responses
 */
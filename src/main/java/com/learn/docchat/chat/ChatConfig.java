package com.learn.docchat.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ChatConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, VectorStore vectorStore, RagProperties rag) {
        SearchRequest search = SearchRequest.builder()
                .topK(rag.topK())
                .similarityThreshold(rag.similarityThreshold())
                .build();
        return builder
                .defaultSystem("Answer only from the provided context. If the answer is not there, say you don't know.")
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).searchRequest(search).build())
                .build();
    }
}

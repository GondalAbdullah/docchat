package com.learn.docchat.document;

import java.io.File;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class VectorStoreConfig {

    @Bean
    DocumentStore vectorStore(EmbeddingModel embeddingModel, @Value("${docchat.store-file}") File file) {
        DocumentStore store = new DocumentStore(embeddingModel);
        if (file.exists()) {
            store.load(file);
        }
        return store;
    }
}

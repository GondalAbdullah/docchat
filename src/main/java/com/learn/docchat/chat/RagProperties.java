package com.learn.docchat.chat;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("docchat")
public record RagProperties(int topK, double similarityThreshold) {
}

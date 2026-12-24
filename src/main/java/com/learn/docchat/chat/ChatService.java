package com.learn.docchat.chat;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatAnswer ask(String question) {
        ChatResponse response = chatClient.prompt().user(question).call().chatResponse();
        List<Document> found = response.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        List<Source> sources = found == null ? List.of() : found.stream()
                .map(d -> new Source(String.valueOf(d.getMetadata().get("source")), d.getScore(), d.getText()))
                .toList();
        return new ChatAnswer(response.getResult().getOutput().getText(), sources);
    }

    public record ChatAnswer(String answer, List<Source> sources) {
    }

    public record Source(String file, Double score, String text) {
    }
}

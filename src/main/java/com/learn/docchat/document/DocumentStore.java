package com.learn.docchat.document;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.ai.content.Content;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;

/** SimpleVectorStore has no public way to see what it holds, so this subclass reads its protected map. */
public class DocumentStore extends SimpleVectorStore {

    public DocumentStore(EmbeddingModel embeddingModel) {
        super(SimpleVectorStore.builder(embeddingModel));
    }

    /** File name to number of chunks, sorted by name. No embedding call. */
    public Map<String, Integer> chunksPerSource() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Content chunk : store.values()) {
            counts.merge(String.valueOf(chunk.getMetadata().get("source")), 1, Integer::sum);
        }
        return counts;
    }
}

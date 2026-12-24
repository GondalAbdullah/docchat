package com.learn.docchat.document;

import java.io.File;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/** The "load" half of RAG: read, split, embed, store. Also lists and deletes stored files. */
@Service
public class DocumentService {

    private final DocumentStore vectorStore;
    private final File storeFile;
    private final TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(400).build();

    public DocumentService(DocumentStore vectorStore, @Value("${docchat.store-file}") File storeFile) {
        this.storeFile = storeFile;
        this.vectorStore = vectorStore;
    }

    public int ingest(String filename, Resource file) {
        List<Document> chunks = splitter.apply(read(filename, file));
        if (chunks.isEmpty()) {
            throw new IllegalArgumentException("No text found. Scanned PDFs contain pictures, not text.");
        }
        chunks.forEach(chunk -> chunk.getMetadata().put("source", filename));

        // Uploading the same file again replaces it instead of storing it twice
        removeChunks(filename);
        vectorStore.add(chunks); // calls the embedding model, then inserts rows
        save();
        return chunks.size();
    }

    public List<StoredFile> list() {
        return vectorStore.chunksPerSource().entrySet().stream()
                .map(e -> new StoredFile(e.getKey(), e.getValue()))
                .toList();
    }

    /** Returns false when no file with that name is stored. */
    public boolean delete(String filename) {
        if (!vectorStore.chunksPerSource().containsKey(filename)) {
            return false;
        }
        removeChunks(filename);
        save();
        return true;
    }

    public record StoredFile(String file, int chunks) {
    }

    private void removeChunks(String filename) {
        vectorStore.delete(new FilterExpressionBuilder().eq("source", filename).build());
    }

    private void save() {
        storeFile.getAbsoluteFile().getParentFile().mkdirs();
        vectorStore.save(storeFile);
    }

    private List<Document> read(String filename, Resource file) {
        String name = filename.toLowerCase();
        if (name.endsWith(".pdf")) {
            return new PagePdfDocumentReader(file).get();
        }
        if (name.endsWith(".txt") || name.endsWith(".md")) {
            return new TextReader(file).get();
        }
        throw new IllegalArgumentException("Only .pdf, .txt and .md files are supported.");
    }
}

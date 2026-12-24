package com.learn.docchat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.util.List;

import com.learn.docchat.document.DocumentService;
import com.learn.docchat.document.DocumentService.StoredFile;
import com.learn.docchat.document.DocumentStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.core.io.ByteArrayResource;

/** No Spring, no network, no key: a fake embedding model lets a real store add, list and delete. */
class DocumentServiceTest {

    /** Returns the same tiny vector for any text, which is enough for storing and deleting. */
    static class FakeEmbeddingModel implements EmbeddingModel {
        @Override
        public EmbeddingResponse call(EmbeddingRequest request) {
            List<Embedding> vectors = new java.util.ArrayList<>();
            for (int i = 0; i < request.getInstructions().size(); i++) {
                vectors.add(new Embedding(new float[] {1, 0, 0}, i));
            }
            return new EmbeddingResponse(vectors);
        }

        @Override
        public float[] embed(Document document) {
            return new float[] {1, 0, 0};
        }
    }

    @TempDir
    File dir;

    private DocumentService newService(DocumentStore store) {
        return new DocumentService(store, new File(dir, "vectors.json"));
    }

    private static ByteArrayResource text(String s) {
        return new ByteArrayResource(s.getBytes());
    }

    @Test
    void storesChunksWithTheirSource() {
        DocumentService service = newService(new DocumentStore(new FakeEmbeddingModel()));

        int count = service.ingest("handbook.txt", text("23 paid holiday days"));

        assertThat(count).isEqualTo(1);
        assertThat(service.list()).containsExactly(new StoredFile("handbook.txt", 1));
    }

    @Test
    void rejectsOtherFileTypes() {
        DocumentService service = newService(new DocumentStore(new FakeEmbeddingModel()));

        assertThatThrownBy(() -> service.ingest("photo.png", new ByteArrayResource(new byte[0])))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(service.list()).isEmpty();
    }

    @Test
    void uploadingTheSameNameReplacesInsteadOfAdding() {
        DocumentService service = newService(new DocumentStore(new FakeEmbeddingModel()));

        service.ingest("a.txt", text("The first version of the file."));
        service.ingest("a.txt", text("The second version of the file."));

        assertThat(service.list()).containsExactly(new StoredFile("a.txt", 1));
    }

    @Test
    void deleteRemovesOnlyThatFileAndSavesTheStore() {
        DocumentService service = newService(new DocumentStore(new FakeEmbeddingModel()));
        service.ingest("a.txt", text("apples"));
        service.ingest("b.md", text("bananas"));

        assertThat(service.delete("a.txt")).isTrue();

        assertThat(service.list()).containsExactly(new StoredFile("b.md", 1));
        // A fresh store loaded from disk sees the deletion too, so it survives a restart
        DocumentStore reloaded = new DocumentStore(new FakeEmbeddingModel());
        reloaded.load(new File(dir, "vectors.json"));
        assertThat(reloaded.chunksPerSource()).containsOnlyKeys("b.md");
    }

    @Test
    void deletingAnUnknownFileReportsFalse() {
        DocumentService service = newService(new DocumentStore(new FakeEmbeddingModel()));

        assertThat(service.delete("missing.txt")).isFalse();
    }
}

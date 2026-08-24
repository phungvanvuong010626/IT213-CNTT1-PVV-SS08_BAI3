package com.example.ss08_bai3.sevice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RAGRetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RAGRetrievalService.class);

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final double defaultSimilarityThreshold;
    private final int defaultTopK;
    private final String fallbackMessage;

    public RAGRetrievalService(
            VectorStore vectorStore,
            ChatModel chatModel,
            @Value("${crm.rag.similarity-threshold:0.75}") double defaultSimilarityThreshold,
            @Value("${crm.rag.top-k:3}") int defaultTopK,
            @Value("${crm.rag.fallback-message:Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi.}") String fallbackMessage) {
        this.vectorStore = Objects.requireNonNull(vectorStore, "VectorStore must not be null");
        this.chatClient = ChatClient.builder(chatModel).build();
        this.defaultSimilarityThreshold = defaultSimilarityThreshold;
        this.defaultTopK = defaultTopK;
        this.fallbackMessage = fallbackMessage;
    }

    public String retrieveAndAnswer(String query) {
        return retrieveAndAnswer(query, this.defaultSimilarityThreshold, this.defaultTopK);
    }

    public String retrieveAndAnswer(String query, double similarityThreshold, int topK) {
        log.info("Received user query: '{}' with threshold: {} and topK: {}", query, similarityThreshold, topK);

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                .build();

        List<Document> matchedDocuments = this.vectorStore.similaritySearch(searchRequest);

        if (matchedDocuments == null || matchedDocuments.isEmpty()) {
            log.warn("Defensive RAG triggered: No documents exceeded similarity threshold {}. LLM call skipped to prevent hallucination.", similarityThreshold);
            return this.fallbackMessage;
        }

        log.info("Found {} relevant documents meeting similarity criteria. Invoking LLM with contextual grounding...", matchedDocuments.size());

        String context = matchedDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));

        String systemPrompt = "Bạn là trợ lý AI chuyên nghiệp của Rikkei CRM. "
                + "Bạn chỉ được phép trả lời dựa trên thông tin ngữ cảnh được cung cấp dưới đây. "
                + "Nếu thông tin không có trong ngữ cảnh, tuyệt đối không tự suy đoán hoặc bịa đặt.";

        String userPrompt = String.format("Ngữ cảnh tham chiếu:\n%s\n\nCâu hỏi của khách hàng: %s", context, query);

        return this.chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();
    }
}

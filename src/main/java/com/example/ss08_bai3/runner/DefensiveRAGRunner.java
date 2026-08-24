package com.example.ss08_bai3.runner;

import com.example.ss08_bai3.sevice.RAGRetrievalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DefensiveRAGRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DefensiveRAGRunner.class);

    private final RAGRetrievalService ragRetrievalService;

    public DefensiveRAGRunner(RAGRetrievalService ragRetrievalService) {
        this.ragRetrievalService = ragRetrievalService;
    }

    @Override
    public void run(String... args) {
        log.info("Testing Defensive RAG Retrieval Mechanism...");

        String offTopicQuery = "Làm thế nào để học Java hiệu quả và xin việc?";
        log.info("Executing Scenario 1 (Off-topic Query): '{}'", offTopicQuery);
        try {
            String response1 = ragRetrievalService.retrieveAndAnswer(offTopicQuery);
            log.info("Scenario 1 Result: {}", response1);
        } catch (Exception e) {
            log.error("Scenario 1 execution error: {}", e.getMessage());
        }

        String validCrmQuery = "Quy trình và thời gian hoàn tiền cho khách hàng được thực hiện như thế nào?";
        log.info("Executing Scenario 2 (Valid CRM Query): '{}'", validCrmQuery);
        try {
            String response2 = ragRetrievalService.retrieveAndAnswer(validCrmQuery);
            log.info("Scenario 2 Result: {}", response2);
        } catch (Exception e) {
            log.error("Scenario 2 execution error: {}", e.getMessage());
        }
    }
}

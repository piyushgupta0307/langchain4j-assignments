package com.example.assignment4;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

public class PolicyAssistantApp {

    private static final String CHAT_MODEL = System.getenv().getOrDefault("OLLAMA_CHAT_MODEL", "llama3.2:3b");
    private static final String EMBEDDING_MODEL = "nomic-embed-text";
    private static final int CHUNK_SIZE = 400;
    private static final int CHUNK_OVERLAP = 50;
    private static final int TOP_RESULTS = 3;
    private static final double MIN_SCORE = 0.3;

    private static final List<String> POLICY_DOCUMENTS = List.of(
            """
            Leave Policy:
            Employees are entitled to 20 days of paid annual leave per year.
            Leave requests must be submitted through the HR portal at least 5 working days in advance.
            Sick leave requires a medical certificate if the absence exceeds 2 consecutive days.
            Unused leave can be carried over up to a maximum of 10 days into the next calendar year.
            """,
            """
            Attendance Policy:
            The standard working hours are 9:00 AM to 6:00 PM, Monday through Friday.
            Employees must mark attendance using the biometric system at the office entrance.
            A grace period of 15 minutes is allowed for late arrival.
            More than 3 late arrivals in a month are considered a policy violation.
            """,
            """
            Work From Home Policy:
            Employees may work from home up to 3 days per week with prior manager approval.
            WFH requests must be raised in the HR portal at least 2 days in advance.
            Employees must be reachable on official communication channels during working hours.
            WFH is not permitted on days with mandatory team meetings or client visits.
            """,
            """
            Employee Benefits:
            All employees receive health insurance coverage for themselves and dependents.
            The company provides a transport allowance of up to 5000 per month.
            Employees are eligible for a performance bonus reviewed annually.
            Professional development budget of 25000 per year is available for courses and certifications.
            """);

    private static String buildPrompt(String context, String question) {
        return """
                You are a Company Policy Assistant. Answer the employee's question using ONLY the
                information in the context below. If the answer is not present in the context, reply
                with "This information is not available in the company policy documents."

                Context:
                %s

                Question: %s
                """.formatted(context, question);
    }

    public static void main(String[] args) {
        ChatModel chatModel = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName(CHAT_MODEL)
                .timeout(Duration.ofMinutes(5))
                .build();
        EmbeddingModel embeddingModel = OllamaEmbeddingModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName(EMBEDDING_MODEL)
                .build();

        // 1-4. Load documents, split into chunks, embed, and store in vector store
        DocumentSplitter splitter = DocumentSplitters.recursive(CHUNK_SIZE, CHUNK_OVERLAP);
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        int chunks = 0;
        for (String policy : POLICY_DOCUMENTS) {
            List<TextSegment> segments = splitter.split(Document.from(policy));
            for (TextSegment segment : segments) {
                Embedding embedding = embeddingModel.embed(segment).content();
                embeddingStore.add(embedding, segment);
                chunks++;
            }
        }
        System.out.println("Indexed " + chunks + " policy chunks (chat model: " + CHAT_MODEL
                + ", embedding model: " + EMBEDDING_MODEL + ").\n");

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Company Policy Assistant ===");
        System.out.println("Ask questions about company policies.");
        System.out.println("Type 'exit' to quit.\n");

        while (true) {
            System.out.print("Question: ");
            String question = scanner.nextLine().trim();
            if (question.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                break;
            }
            if (question.isEmpty()) {
                continue;
            }

            try {
                // 5. Retrieve relevant document chunks
                Embedding queryEmbedding = embeddingModel.embed(question).content();
                EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(TOP_RESULTS)
                        .minScore(MIN_SCORE)
                        .build();
                List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(searchRequest).matches();

                // 6. Generate answer using retrieved content as context
                if (matches.isEmpty()) {
                    System.out.println("\nThis information is not available in the company policy documents.\n");
                    continue;
                }

                StringBuilder context = new StringBuilder();
                for (EmbeddingMatch<TextSegment> match : matches) {
                    context.append(match.embedded().text()).append("\n---\n");
                }

                System.out.print("Assistant: ");
                System.out.println(chatModel.chat(buildPrompt(context.toString(), question)));
                System.out.println();
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage() + "\n");
            }
        }
    }
}

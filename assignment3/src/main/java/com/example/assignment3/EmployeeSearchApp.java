package com.example.assignment3;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EmployeeSearchApp {

    private static final String EMBEDDING_MODEL = "nomic-embed-text";
    private static final int TOP_RESULTS = 3;

    record Employee(String id, String name, String department, String designation, String skills) {
        String toSearchableText() {
            return "Employee ID: " + id + ". Name: " + name + ". Department: " + department
                    + ". Designation: " + designation + ". Skills: " + skills + ".";
        }

        @Override
        public String toString() {
            return String.format("  - %s (%s) | %s | %s | Skills: %s",
                    name, id, designation, department, skills);
        }
    }

    private static final List<Employee> EMPLOYEES = List.of(
            new Employee("EMP-001", "Alice Johnson", "Engineering", "Senior Java Developer",
                    "Java, Spring Boot, Microservices, Kafka"),
            new Employee("EMP-002", "Bob Smith", "Data Science", "Data Scientist",
                    "Python, Machine Learning, TensorFlow, SQL"),
            new Employee("EMP-003", "Carol Davis", "HR", "HR Manager",
                    "Recruitment, Employee Relations, Payroll"),
            new Employee("EMP-004", "David Lee", "Engineering", "DevOps Engineer",
                    "AWS, Docker, Kubernetes, CI/CD, Terraform"),
            new Employee("EMP-005", "Eva Martinez", "Marketing", "Content Strategist",
                    "Content Marketing, SEO, Social Media, Analytics"),
            new Employee("EMP-006", "Frank Wilson", "Finance", "Financial Analyst",
                    "Excel, Financial Modeling, SAP, Budgeting"),
            new Employee("EMP-007", "Grace Kim", "Engineering", "Frontend Developer",
                    "React, TypeScript, CSS, Accessibility"),
            new Employee("EMP-008", "Henry Brown", "Sales", "Sales Executive",
                    "CRM, Negotiation, B2B Sales, Lead Generation"));

    public static void main(String[] args) {
        EmbeddingModel embeddingModel = OllamaEmbeddingModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName(EMBEDDING_MODEL)
                .build();

        // 1. Convert employee information into embeddings and store them
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        for (Employee employee : EMPLOYEES) {
            String text = employee.toSearchableText();
            Embedding embedding = embeddingModel.embed(text).content();
            embeddingStore.add(embedding, TextSegment.from(text));
        }
        System.out.println("Indexed " + EMPLOYEES.size() + " employee records (model: "
                + EMBEDDING_MODEL + ").\n");

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Employee Information Search ===");
        System.out.println("Ask in natural language, e.g. 'Who knows machine learning?'");
        System.out.println("Type 'exit' to quit.\n");

        while (true) {
            System.out.print("Query: ");
            String query = scanner.nextLine().trim();
            if (query.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                break;
            }
            if (query.isEmpty()) {
                continue;
            }

            try {
                Embedding queryEmbedding = embeddingModel.embed(query).content();
                EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(TOP_RESULTS)
                        .minScore(0.0)
                        .build();

                List<EmbeddingMatch<TextSegment>> matches =
                        embeddingStore.search(searchRequest).matches();

                System.out.println("\nMost relevant employees:");
                if (matches.isEmpty()) {
                    System.out.println("  No matching employees found.");
                } else {
                    List<Employee> matched = new ArrayList<>();
                    for (EmbeddingMatch<TextSegment> match : matches) {
                        String segmentText = match.embedded().text();
                        // Find the employee whose searchable text produced this segment
                        EMPLOYEES.stream()
                                .filter(e -> e.toSearchableText().equals(segmentText))
                                .findFirst()
                                .ifPresent(matched::add);
                    }
                    matched.forEach(System.out::println);
                }
                System.out.println();
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage() + "\n");
            }
        }
    }
}

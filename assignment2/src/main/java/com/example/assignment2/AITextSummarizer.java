package com.example.assignment2;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.time.Duration;
import java.util.Locale;
import java.util.Scanner;

public class AITextSummarizer {

    private static final String MODEL_NAME = System.getenv().getOrDefault("OLLAMA_CHAT_MODEL", "llama3.2:3b");

    private static final String SHORT_LENGTH = "very short (about 3-5 bullet points)";
    private static final String MEDIUM_LENGTH = "medium (about 6-10 bullet points)";
    private static final String DETAILED_LENGTH = "detailed (a comprehensive bullet-point summary covering all major points)";

    private static String buildPrompt(String text, String lengthDescription) {
        return """
                You are a professional text summarizer. Summarize the following text.

                Requirements:
                - Provide the summary as bullet points (%s).
                - After the summary, add a section "Keywords:" listing the most important keywords.
                - After that, add a section "Key Takeaways:" with the 3 most important takeaways.

                Text:
                %s
                """.formatted(lengthDescription, text);
    }

    public static void main(String[] args) {
        ChatModel chatModel = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName(MODEL_NAME)
                .timeout(Duration.ofMinutes(5))
                .build();

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== AI Text Summarizer (model: " + MODEL_NAME + ") ===");
        System.out.println("Type 'exit' to quit.\n");

        while (true) {
            System.out.println("Paste the text to summarize, one line at a time.");
            System.out.println("Type 'END' on a line by itself when finished (or 'exit' to quit).");

            StringBuilder textBuilder = new StringBuilder();
            while (true) {
                String line = scanner.nextLine();
                if (line.trim().equalsIgnoreCase("exit")) {
                    System.out.println("Goodbye!");
                    return;
                }
                if (line.trim().equalsIgnoreCase("END")) {
                    break;
                }
                textBuilder.append(line).append('\n');
            }

            String text = textBuilder.toString().trim();
            if (text.isEmpty()) {
                System.out.println("No text provided. Try again.\n");
                continue;
            }

            System.out.print("Summary length - short, medium, or detailed? ");
            String choice = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
            String lengthDescription = switch (choice) {
                case "short" -> SHORT_LENGTH;
                case "detailed" -> DETAILED_LENGTH;
                default -> MEDIUM_LENGTH;
            };

            System.out.println("\nGenerating summary...\n");
            try {
                System.out.println(chatModel.chat(buildPrompt(text, lengthDescription)));
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
            System.out.println("\n----------------------------------------\n");
        }
    }
}

package com.example.assignment1;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.time.Duration;
import java.util.Scanner;

public class AIChatApp {

    private static final String MODEL_NAME = System.getenv().getOrDefault("OLLAMA_CHAT_MODEL", "llama3.2:3b");

    public static void main(String[] args) {
        ChatModel chatModel = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName(MODEL_NAME)
                .timeout(Duration.ofMinutes(5))
                .build();

        System.out.println("=============================================");
        System.out.println("  AI Chat Application (model: " + MODEL_NAME + ")");
        System.out.println("  Type 'exit' to quit.");
        System.out.println("=============================================");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("\nYou: ");
            String question = scanner.nextLine().trim();

            if (question.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                break;
            }
            if (question.isEmpty()) {
                continue;
            }

            System.out.print("AI:  ");
            try {
                System.out.println(chatModel.chat(question));
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
    }
}

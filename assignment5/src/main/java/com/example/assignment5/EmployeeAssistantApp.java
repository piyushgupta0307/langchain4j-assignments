package com.example.assignment5;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;

import java.time.Duration;
import java.util.UUID;
import java.util.Scanner;

public class EmployeeAssistantApp {

    private static final String MODEL_NAME = System.getenv().getOrDefault("OLLAMA_CHAT_MODEL", "qwen2.5:3b");

    public static void main(String[] args) {
        ChatModel chatModel = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName(MODEL_NAME)
                .timeout(Duration.ofMinutes(5))
                .build();

        EmployeeTools tools = new EmployeeTools();
        String sessionId = UUID.randomUUID().toString();

        EmployeeAssistant assistant = AiServices.builder(EmployeeAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(20))
                .tools(tools)
                .build();

        System.out.println("=== AI-Powered Employee Assistant (model: " + MODEL_NAME + ") ===");
        System.out.println("Employee IDs: EMP-001, EMP-002, EMP-003");
        System.out.println("Type 'exit' to quit.\n");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("You: ");
            String message = scanner.nextLine().trim();
            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                break;
            }
            if (message.isEmpty()) {
                continue;
            }

            try {
                System.out.println("Assistant: " + assistant.chat(sessionId, message));
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
    }
}

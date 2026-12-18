# LangChain4j – Hands-on Assignments

Five console-based Java applications built with LangChain4j and a local Ollama LLM.

## Prerequisites

- Java 17+ and Maven
- Ollama running locally (`ollama serve`)
- Models pulled:
  - `ollama pull llama3.2:3b`   — chat model (Assignments 1, 2, 4)
  - `ollama pull qwen2.5:3b`   — chat model with reliable tool calling (Assignment 5)
  - `ollama pull nomic-embed-text` — embeddings (Assignments 3, 4)

## Run

```bash
mvn compile
mvn exec:java -pl assignment1   # AI Chat Application
mvn exec:java -pl assignment2   # AI Text Summarizer
mvn exec:java -pl assignment3   # Employee Search (embeddings)
mvn exec:java -pl assignment4   # Policy Q&A (RAG)
mvn exec:java -pl assignment5   # Employee Assistant (tools + memory)
```

Type `exit` to quit each app. Assignment 2 ends text input with `END` on its own line.

The chat model can be overridden with the `OLLAMA_CHAT_MODEL` environment variable
(e.g. `OLLAMA_CHAT_MODEL=qwen2.5:3b mvn exec:java -pl assignment1`).

## Structure

| Module       | Main class                                    | Concepts |
|--------------|-----------------------------------------------|----------|
| assignment1  | `com.example.assignment1.AIChatApp`           | `OllamaChatModel`, multi-turn console chat |
| assignment2  | `com.example.assignment2.AITextSummarizer`    | Prompt engineering, summary lengths, keywords |
| assignment3  | `com.example.assignment3.EmployeeSearchApp`   | `OllamaEmbeddingModel`, `InMemoryEmbeddingStore`, semantic search |
| assignment4  | `com.example.assignment4.PolicyAssistantApp`  | RAG: `DocumentSplitter`, chunking, retrieval, grounded answers |
| assignment5  | `com.example.assignment5.EmployeeAssistantApp`| `AiServices`, `@Tool`, `@SystemMessage`, `ChatMemory` |

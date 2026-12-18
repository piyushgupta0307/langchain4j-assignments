package com.example.assignment5;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

@SystemMessage("""
        You are an Employee Assistant for a company. You help employees with employee-related
        queries and operations. Use the available tools to fetch employee details, calculate
        salaries, and check leave balances. Always respond in a clear, friendly way.
        If the employee is not found, say so politely.

        Available employees:
        - EMP-001: Alice Johnson, Senior Java Developer, Engineering
        - EMP-002: Bob Smith, Data Scientist, Data Science
        - EMP-003: Carol Davis, HR Manager, HR
        """)
public interface EmployeeAssistant {

    String chat(@MemoryId String memoryId, @UserMessage String message);
}

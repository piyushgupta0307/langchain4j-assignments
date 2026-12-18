package com.example.assignment5;

import dev.langchain4j.agent.tool.Tool;

import java.util.List;
import java.util.Map;

public class EmployeeTools {

    record Employee(String id, String name, String department, String designation,
                    String skills, double monthlySalary, int annualLeaveAllowance, int leaveUsed) {
        String details() {
            return String.format("Employee %s - %s, %s in %s. Skills: %s. Monthly salary: %.2f. "
                            + "Annual leave: %d days, used: %d days.",
                    id, name, designation, department, skills, monthlySalary,
                    annualLeaveAllowance, leaveUsed);
        }
    }

    private static final Map<String, Employee> EMPLOYEES = Map.of(
            "EMP-001", new Employee("EMP-001", "Alice Johnson", "Engineering",
                    "Senior Java Developer", "Java, Spring Boot", 120000, 20, 5),
            "EMP-002", new Employee("EMP-002", "Bob Smith", "Data Science",
                    "Data Scientist", "Python, Machine Learning", 140000, 20, 12),
            "EMP-003", new Employee("EMP-003", "Carol Davis", "HR",
                    "HR Manager", "Recruitment, Payroll", 110000, 20, 3));

    @Tool("Get the details of an employee by their employee ID, such as EMP-001.")
    public String getEmployeeDetails(String employeeId) {
        Employee employee = EMPLOYEES.get(employeeId.toUpperCase());
        return employee == null
                ? "No employee found with ID " + employeeId + "."
                : employee.details();
    }

    @Tool("Search for employees by name (partial match allowed) and return their IDs and details.")
    public String findEmployeesByName(String name) {
        String lower = name.toLowerCase();
        List<String> found = EMPLOYEES.values().stream()
                .filter(e -> e.name().toLowerCase().contains(lower))
                .map(Employee::details)
                .toList();
        return found.isEmpty()
                ? "No employees found matching '" + name + "'."
                : String.join("\n", found);
    }

    @Tool("Calculate the annual salary from a monthly salary amount.")
    public double calculateAnnualSalary(double monthlySalary) {
        return monthlySalary * 12;
    }

    @Tool("Check the leave balance of an employee by employee ID. Returns total leave, used leave and remaining leave.")
    public String checkLeaveBalance(String employeeId) {
        Employee employee = EMPLOYEES.get(employeeId.toUpperCase());
        if (employee == null) {
            return "No employee found with ID " + employeeId + ".";
        }
        int remaining = employee.annualLeaveAllowance() - employee.leaveUsed();
        return String.format("%s has %d total leave days, has used %d days, and has %d days remaining.",
                employee.name(), employee.annualLeaveAllowance(), employee.leaveUsed(), remaining);
    }

    @Tool("Calculate the remaining leave balance given the total allocated leave and the number of days already used.")
    public int calculateRemainingLeaveBalance(int allocatedLeave, int usedLeave) {
        return allocatedLeave - usedLeave;
    }

    public List<Employee> allEmployees() {
        return EMPLOYEES.values().stream().toList();
    }
}

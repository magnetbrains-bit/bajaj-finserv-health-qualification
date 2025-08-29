package com.example.qualification;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class QualificationApplication {

    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String REG_NO = "REG12347";
    private static final String NAME = "John Doe";
    private static final String EMAIL = "john@example.com";

    public static void main(String[] args) {
        SpringApplication.run(QualificationApplication.class, args);
    }

    @Bean
    public CommandLineRunner runOnStartup(WebClient.Builder webClientBuilder) {
        return args -> {
            System.out.println("Starting Bajaj Finserv Health Qualification Process...");
            
            WebClient webClient = webClientBuilder.build();

            // Step 1: Generate webhook
            Map<String, String> generateWebhookBody = new HashMap<>();
            generateWebhookBody.put("name", NAME);
            generateWebhookBody.put("regNo", REG_NO);
            generateWebhookBody.put("email", EMAIL);

            try {
                System.out.println("Sending POST request to generate webhook...");
                Map<String, String> generateResponse = webClient.post()
                        .uri(GENERATE_WEBHOOK_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(generateWebhookBody))
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block();

                if (generateResponse == null) {
                    System.err.println("Failed to get a valid response from generateWebhook.");
                    return;
                }

                String webhookUrl = generateResponse.get("webhook");
                String accessToken = generateResponse.get("accessToken");

                if (webhookUrl == null || accessToken == null) {
                    System.err.println("Missing webhook URL or access token in response: " + generateResponse);
                    return;
                }

                System.out.println("Webhook URL received: " + webhookUrl);
                System.out.println("Access Token received: " + accessToken);

                // Step 2: Determine question based on registration number
                int lastTwoDigits = Integer.parseInt(REG_NO.substring(REG_NO.length() - 2));
                String finalQuery;
                String questionDescription;

                if (lastTwoDigits % 2 != 0) {
                    // Question 1: Find the top 10 most sold products
                    finalQuery = "SELECT TOP 10 p.ProductName, SUM(sod.OrderQty) AS TotalSold " +
                                "FROM Sales.SalesOrderDetail sod " +
                                "JOIN Production.Product p ON sod.ProductID = p.ProductID " +
                                "GROUP BY p.ProductName " +
                                "ORDER BY TotalSold DESC";
                    questionDescription = "Question 1 (Odd): Find the top 10 most sold products";
                } else {
                    // Question 2: Find all employees hired more than 5 years ago
                    finalQuery = "SELECT e.EmployeeID, e.FirstName, e.LastName, e.HireDate, e.JobTitle " +
                                "FROM HumanResources.Employee e " +
                                "WHERE DATEDIFF(year, e.HireDate, GETDATE()) >= 5 " +
                                "ORDER BY e.HireDate ASC";
                    questionDescription = "Question 2 (Even): Find all employees hired more than 5 years ago";
                }

                System.out.println("Assigned: " + questionDescription);
                System.out.println("Generated SQL Query: " + finalQuery);

                // Step 3: Submit solution to webhook
                Map<String, String> submitSolutionBody = new HashMap<>();
                submitSolutionBody.put("finalQuery", finalQuery);

                System.out.println("Submitting solution to webhook...");
                webClient.post()
                        .uri(webhookUrl)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(submitSolutionBody))
                        .retrieve()
                        .toBodilessEntity()
                        .block();

                System.out.println("✅ Solution submitted successfully!");
                System.out.println("Process completed successfully.");

            } catch (Exception e) {
                System.err.println("❌ An error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
} 
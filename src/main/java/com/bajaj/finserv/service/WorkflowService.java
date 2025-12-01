package com.bajaj.finserv.service;

import com.bajaj.finserv.dto.GenerationRequest;
import com.bajaj.finserv.dto.SubmissionRequest;
import com.bajaj.finserv.dto.WebhookResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class WorkflowService {

    private final RestTemplate restTemplate;

    @Autowired
    private ApplicationContext applicationContext;


    private static final String STUDENT_NAME = "Kolli Sai Charan Reddy";
    private static final String REG_NO = "22BCB7109"; 
    private static final String EMAIL = "saicharanreddykolli@gmail.com";
    

    private static final String SQL_SOLUTION = 
        "WITH EmployeeStats AS (" +
        "    SELECT " +
        "        d.DEPARTMENT_NAME, " +
        "        CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
        "        TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
        "        SUM(p.AMOUNT) AS TOTAL_SALARY, " +
        "        DENSE_RANK() OVER (PARTITION BY d.DEPARTMENT_NAME ORDER BY SUM(p.AMOUNT) DESC) as rnk " +
        "    FROM EMPLOYEE e " +
        "    JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
        "    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
        "    WHERE DAY(p.PAYMENT_TIME) <> 1 " +
        "    GROUP BY d.DEPARTMENT_NAME, e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB " +
        ") " +
        "SELECT " +
        "    DEPARTMENT_NAME, " +
        "    TOTAL_SALARY AS SALARY, " +
        "    EMPLOYEE_NAME, " +
        "    AGE " +
        "FROM EmployeeStats " +
        "WHERE rnk = 1"; 

    private static final String GENERATE_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public WorkflowService() {
        this.restTemplate = new RestTemplate();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void executeWorkflow() {
        try {
            log.info("Starting the workflow...");

            // Generating the webhook first
            WebhookResponse webhookData = generateWebhook();
            if (webhookData == null) {
                log.error("Failed to retrieve webhook data. Aborting.");
                return;
            }

            String webhookUrl = webhookData.getWebhook();
            String accessToken = webhookData.getAccessToken();

            log.info("Received Webhook URL: {}", webhookUrl);
            log.info("Received Access Token: {}", accessToken);

            // Submitting the final solution
            submitSolution(webhookUrl, accessToken);

            log.info("Shutting down application...");
            SpringApplication.exit(applicationContext, () -> 0);

        } catch (Exception e) {
            log.error("An error occurred during the workflow execution", e);
        }
    }

    private WebhookResponse generateWebhook() {
        log.info("Sending request to generate webhook...");

        GenerationRequest requestPayload = new GenerationRequest(STUDENT_NAME, REG_NO, EMAIL);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerationRequest> entity = new HttpEntity<>(requestPayload, headers);

        try {
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                    GENERATE_URL, 
                    entity, 
                    WebhookResponse.class
            );
            return response.getBody();
        } catch (Exception e) {
            log.error("Error generating webhook: {}", e.getMessage());
            return null;
        }
    }

    private void submitSolution(String webhookUrl, String accessToken) {
        log.info("Submitting SQL solution...");

        SubmissionRequest submissionPayload = new SubmissionRequest(SQL_SOLUTION);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken); // Setting the auth token

        HttpEntity<SubmissionRequest> entity = new HttpEntity<>(submissionPayload, headers);

        try {
            // Posting the solution to the webhook URL received earlier
            ResponseEntity<String> response = restTemplate.postForEntity(
                    webhookUrl, 
                    entity, 
                    String.class
            );
            
            log.info("Submission response: {}", response.getBody());
            log.info("Workflow completed successfully.");
            
        } catch (Exception e) {
            log.error("Error submitting solution: {}", e.getMessage());
        }
    }
}

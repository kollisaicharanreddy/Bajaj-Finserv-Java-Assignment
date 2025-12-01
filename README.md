# Bajaj Finserv Health Assessment - Java

This Spring Boot application automates the process of generating a webhook, solving a SQL problem (placeholder), and submitting the solution as per the assessment requirements.

## Prerequisites

- Java 17 or higher
- Maven

## Configuration

Before running the application, you **MUST** update the following in `src/main/java/com/bajaj/finserv/service/WorkflowService.java`:

1.  **User Details**:
    ```java
    private static final String STUDENT_NAME = "Kolli Sai Charan Reddy ";
    private static final String REG_NO = "22BCB7109"; 
    private static final String EMAIL = "saicharanreddykolli@gmail.com";
    ```

2.  **SQL Solution**:
    
    ```java
    private static final String SQL_SOLUTION = "WITH EmployeeStats AS (" +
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
    ```

## How to Run

1.  **Build the project**:
    ```bash
    mvn clean install
    ```

2.  **Run the application**:
    ```bash
    mvn spring-boot:run
    ```
    Or run the generated JAR file:
    ```bash
    java -jar target/finserv-test-0.0.1-SNAPSHOT.jar
    ```

## Workflow

1.  **Startup**: The application automatically triggers on startup.
2.  **Generate Webhook**: Sends a POST request to generate a webhook and receive an access token.
3.  **Submit Solution**: Sends the SQL solution to the received webhook URL using the access token.
4.  **Logs**: Check the console logs for "Workflow completed successfully" or any error messages.

## Sample Execution Output

Here is the log output from a successful run:

```text
INFO ... : Starting the workflow...
INFO ... : Sending request to generate webhook...
INFO ... : Received Webhook URL: https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA
INFO ... : Received Access Token: eyJhbGciOiJIUzI1NiJ9...
INFO ... : Submitting SQL solution...
INFO ... : Submission response: {"success":true,"message":"Webhook processed successfully"}
INFO ... : Workflow completed successfully.
INFO ... : Shutting down application...
```

![Execution Screenshot](s1.png)

## Project Structure

-   `src/main/java/com/bajaj/finserv/BajajApplication.java`: Main entry point.
-   `src/main/java/com/bajaj/finserv/service/WorkflowService.java`: Contains the core logic (API calls, workflow).
-   `src/main/java/com/bajaj/finserv/dto/`: Data Transfer Objects for API requests and responses.

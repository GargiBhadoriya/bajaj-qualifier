package com.bajaj.qualifier.bajajqualifier;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class TaskRunner implements ApplicationRunner {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String genUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        String requestJson = "{\n" +
                "  \"name\": \"John Doe\",\n" +
                "  \"regNo\": \"REG12347\",\n" +
                "  \"email\": \"john@example.com\"\n" +
                "}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

        ResponseEntity<String> response = restTemplate.exchange(genUrl, HttpMethod.POST, entity, String.class);

        // Print full response for debugging
        System.out.println("generateWebhook response status: " + response.getStatusCode());
        System.out.println("generateWebhook response body: " + response.getBody());

        JsonNode jsonNode = mapper.readTree(response.getBody());
        String webhookUrl = jsonNode.get("webhook").asText();
        String accessToken = jsonNode.get("accessToken").asText();

        System.out.println("Resolved webhookUrl: " + webhookUrl);
        System.out.println("Resolved accessToken (first 30 chars): " + (accessToken.length() > 30 ? accessToken.substring(0,30) + "..." : accessToken));

        // example finalQuery (replace with your solved SQL)
        String regNo = "REG12347";
        int lastTwo = Integer.parseInt(regNo.substring(regNo.length() - 2));
        String finalQuery ="";
        if (lastTwo % 2 == 0) {
            finalQuery = "/* Question 2 SQL (not used) */";
        } else {
            finalQuery =
                    "SELECT p.amount AS SALARY, " +
                            "CONCAT(e.first_name, ' ', e.last_name) AS NAME, " +
                            "TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS AGE, " +
                            "d.department_name AS DEPARTMENT_NAME " +
                            "FROM payments p " +
                            "JOIN employee e ON p.emp_id = e.emp_id " +
                            "JOIN department d ON e.department = d.department_id " +
                            "WHERE DAY(p.payment_time) <> 1 " +
                            "AND p.amount = ( " +
                            "  SELECT MAX(amount) " +
                            "  FROM payments " +
                            "  WHERE DAY(payment_time) <> 1 " +
                            ");";
        }


        String solutionJson = "{ \"finalQuery\": \"" + finalQuery.replace("\"", "\\\"") + "\" }";

        // Prepare auth headers - IMPORTANT: follow API instruction exactly
        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setContentType(MediaType.APPLICATION_JSON);

        // -------------------------------
        // Preferred per instructions: put raw token as value of Authorization header
        authHeaders.set("Authorization", accessToken);
        // If that still gives 401, uncomment the next line and comment the previous line
        // authHeaders.setBearerAuth(accessToken); // this will send "Authorization: Bearer <token>"
        // -------------------------------

        HttpEntity<String> solutionEntity = new HttpEntity<>(solutionJson, authHeaders);

        try {
            ResponseEntity<String> submitResponse = restTemplate.exchange(webhookUrl, HttpMethod.POST, solutionEntity, String.class);
            System.out.println("Submission response status: " + submitResponse.getStatusCode());
            System.out.println("Submission response body: " + submitResponse.getBody());
        } catch (HttpClientErrorException ex) {
            // Print status + body to help debugging
            System.err.println("Submit failed -> status: " + ex.getStatusCode());
            System.err.println("Submit failed -> response body: " + ex.getResponseBodyAsString());
            throw ex; // rethrow if you want the app to fail as before
        }
    }
}

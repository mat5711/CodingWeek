package model;

import java.io.InputStream;
import java.net.http.*;
import java.net.URI;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LLMClient {
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
    private final String apiKey;

    public LLMClient(String apiKey) {
        this.apiKey = apiKey;
    }

    public LLMClient() {
        // read .env in resouce file
        Properties prop = new Properties();
        try (InputStream input = LLMClient.class.getClassLoader().getResourceAsStream(".env")) {
            if (input == null) {
                throw new RuntimeException("No .env file found");
            }
            prop.load(input);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.apiKey = prop.getProperty("GEMINI_KEY");
        if (this.apiKey == null) {
            //System.out.println("API key not found in .env file");
        }
    }

    public String sendPrompt(String prompt) throws Exception {
        // Construct the request payload
        Map<String, Object> requestPayload = new HashMap<>();
        /*
         curl "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions" \
-H "Content-Type: application/json" \
-H "Authorization: Bearer GEMINI_API_KEY" \
-d '{
    "model": "gemini-1.5-flash",
    "messages": [
        {"role": "user", "content": "Explain to me how AI works"}
    ]
    }'
         */
        requestPayload.put("model", "gemini-1.5-flash"); // Change model name if needed
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        requestPayload.put("messages", messages);


        // Serialize the payload to JSON
        ObjectMapper mapper = new ObjectMapper();
        String requestBody = mapper.writeValueAsString(requestPayload);

        // Create HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        // Send request and handle response
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // show response
       // System.out.println(response.body());

        /*
        {"choices":[{"finish_reason":"stop","index":0,"message":{"content":"COULEUR;3\n","role":"assistant"}}],"created":1736432094,"model":"gemini-1.5-flash","object":"chat.completion","usage":{"completion_tokens":6,"prompt_tokens":98,"total_tokens":104}}

         */

        // Parse response JSON

        Map<String, Object> responsePayload = mapper.readValue(response.body(), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) responsePayload.get("choices");
        Map<String, Object> choice = choices.get(0);
        Map<String, Object> messageResponse = (Map<String, Object>) choice.get("message");
        return (String) messageResponse.get("content");


    }
}
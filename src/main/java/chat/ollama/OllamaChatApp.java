package chat.ollama;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Scanner;

public class OllamaChatApp {

    private static final String BASE_URL = "http://localhost:11434";

    // סדר עדיפות של מודלים
    private static final List<String> MODELS = List.of("llama3", "phi");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HttpClient client = HttpClient.newHttpClient();

        System.out.println("🤖 Ask me anything (type 'exit' to quit)");

        while (true) {
            System.out.print("You: ");
            String prompt = scanner.nextLine();

            if ("exit".equalsIgnoreCase(prompt)) {
                break;
            }

            String answer = callWithFallback(client, prompt);
            System.out.println("AI: " + answer);
        }

        scanner.close();
    }

    private static String callWithFallback(HttpClient client, String prompt) {
        for (String model : MODELS) {
            try {
                String response = callModel(client, model, prompt);

                // אם יש error בתשובה – ננסה מודל הבא
                if (response.contains("\"error\"")) {
                    System.out.println("⚠️ Model failed: " + model);
                    continue;
                }

                return extractResponse(response);

            } catch (Exception e) {
                System.out.println("⚠️ Exception with model: " + model);
            }
        }

        return "❌ All models failed";
    }

    private static String callModel(HttpClient client, String model, String prompt) throws Exception {
        String requestBody = """
            {
              "model": "%s",
              "prompt": "%s",
              "stream": false
            }
            """.formatted(model, prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/generate"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return response.body();
    }

    private static String extractResponse(String json) {
        int start = json.indexOf("\"response\":\"") + 12;
        int end = json.indexOf("\"", start);
        if (start > 11 && end > start) {
            return json.substring(start, end)
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"");
        }
        return json;
    }
}
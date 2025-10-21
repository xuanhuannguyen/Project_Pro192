// filename: ChatbotService.java
// Code này giữ nguyên như phiên bản trước, đã có sẵn CookieManager để quản lý session.

package Program.Service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ChatbotService {

    private final HttpClient client;
    private final Gson gson = new Gson();
    private final String backendApiUrl = "http://localhost:5000/chat";

    public ChatbotService() {
        CookieManager cookieManager = new CookieManager();
        cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
        this.client = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .build();
    }
    
    public String getBotReply(String userMessage) throws IOException, InterruptedException {
        String jsonPayload = gson.toJson(new ChatRequest(userMessage));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(backendApiUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
            if (jsonResponse != null && jsonResponse.has("reply")) {
                return jsonResponse.get("reply").getAsString();
            } else {
                return "Lỗi: Phản hồi từ server không hợp lệ.";
            }
        } else {
            throw new IOException("Lỗi từ server: " + response.statusCode() + " - " + response.body());
        }
    }

    private static class ChatRequest {
        final String question;
        ChatRequest(String question) {
            this.question = question;
        }
    }
}
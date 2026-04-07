package monitor;

import org.openqa.selenium.json.Json;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GridMonitor {
    private static final String GRID_URL = "http://192.168.1.100:4444";
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void monitorSessions() throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        while (true) {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GRID_URL + "/status"))
                .GET()
                .build();

            HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());

            JsonNode root = mapper.readTree(response.body());
            JsonNode nodes = root.path("value").path("nodes");

            System.out.println("\n=== Grid Status at " + new java.util.Date() + " ===");

            int totalSessions = 0;
            for (JsonNode node : nodes) {
                String uri = node.path("uri").asText();
                int maxSessions = node.path("maxSessions").asInt();
                int usedSlots = node.path("slots").size();
                totalSessions += usedSlots;

                String availability = node.path("availability").asText();
                String status = availability.equals("UP") ? "✅" : "❌";

                System.out.printf("%s Node: %s | Slots: %d/%d | Status: %s%n",
                    status, uri, usedSlots, maxSessions, availability);

                for (JsonNode slot : node.path("slots")) {
                    JsonNode session = slot.path("session");
                    if (!session.isMissingNode()) {
                        String browser = session.path("capabilities").path("browserName").asText();
                        String sessionId = session.path("sessionId").asText();
                        System.out.printf("  → Session: %s (%s)%n", sessionId.substring(0, 8), browser);
                    }
                }
            }

            System.out.println("Total active sessions: " + totalSessions);
            Thread.sleep(5000);
        }
    }

    public static void main(String[] args) throws Exception {
        monitorSessions();
    }
}
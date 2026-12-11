package sportify.matchmakingbackend.push;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// праќа push преку Expo Push API; Expo понатаму го доставува преку Firebase (Android) и APNs (iPhone)
@Component
public class ExpoPushClient {

    private static final Logger log = LoggerFactory.getLogger(ExpoPushClient.class);
    private static final String SEND_URL = "https://exp.host/--/api/v2/push/send";

    private final RestClient restClient;
    private final boolean enabled;

    public ExpoPushClient(@Value("${app.push.enabled:true}") boolean enabled) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
        this.enabled = enabled;
    }

    // ги враќа токените што Expo вели дека веќе не постојат (за бришење)
    public List<String> send(List<Message> messages) {
        if (!enabled || messages.isEmpty()) {
            return List.of();
        }
        try {
            Response response = restClient.post()
                    .uri(SEND_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(messages)
                    .retrieve()
                    .body(Response.class);
            return invalidTokens(messages, response);
        } catch (RestClientException e) {
            // push не смее да ја сруши апликацијата; известувањето останува во базата
            log.warn("Expo push failed: {}", e.getMessage());
            return List.of();
        }
    }

    private static List<String> invalidTokens(List<Message> messages, Response response) {
        List<String> invalid = new ArrayList<>();
        if (response == null || response.data() == null) {
            return invalid;
        }
        // Expo враќа по еден „ticket“ за секоја порака, по ист редослед
        for (int i = 0; i < response.data().size() && i < messages.size(); i++) {
            Ticket ticket = response.data().get(i);
            if (!"error".equals(ticket.status())) {
                continue;
            }
            Object error = ticket.details() == null ? null : ticket.details().get("error");
            if ("DeviceNotRegistered".equals(error)) {
                invalid.add(messages.get(i).to());
            } else {
                log.warn("Expo push error ({}): {}", error, ticket.message());
            }
        }
        return invalid;
    }

    // една push порака за еден уред (полињата се исти како во Expo документацијата)
    public record Message(String to, String title, String body, Map<String, Object> data,
                          String sound, String channelId, String priority) {

        public static Message of(String to, String title, String body, Map<String, Object> data) {
            return new Message(to, title, body, data, "default", "default", "high");
        }
    }

    record Response(List<Ticket> data) {
    }

    record Ticket(String status, String id, String message, Map<String, Object> details) {
    }
}

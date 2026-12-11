package sportify.matchmakingbackend.events;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import sportify.matchmakingbackend.service.domain.PushService;

import java.util.HashMap;
import java.util.Map;

// секое известување оди и како push; работи ДУРИ ОТКАКО е зачувано, и во посебна нишка
// (корисникот што прави Join не чека Expo да одговори)
@Component
public class PushNotificationListener {

    private final PushService pushService;

    public PushNotificationListener(PushService pushService) {
        this.pushService = pushService;
    }

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void onNotificationCreated(NotificationCreated event) {
        // data стига до апликацијата: со тап на push се отвора вистинскиот екран
        Map<String, Object> data = new HashMap<>();
        data.put("type", event.type());
        data.put("notificationId", event.notificationId());
        if (event.matchId() != null) {
            data.put("matchId", event.matchId());
        }
        pushService.sendToUser(event.recipientId(), event.title(), event.body(), data);
    }
}

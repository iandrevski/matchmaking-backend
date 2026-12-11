package sportify.matchmakingbackend.service.domain;

import java.util.Map;

public interface PushService {

    // го зачувува токенот на уредот за тој корисник (ако уредот бил на друг корисник, се префрла)
    void register(Long userId, String token);

    // при одјава: тој уред повеќе не добива push
    void unregister(Long userId, String token);

    // push на сите уреди на корисникот
    void sendToUser(Long userId, String title, String body, Map<String, Object> data);
}

package sportify.matchmakingbackend.service.domain.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sportify.matchmakingbackend.model.PushToken;
import sportify.matchmakingbackend.model.User;
import sportify.matchmakingbackend.model.exceptions.ResourceNotFoundException;
import sportify.matchmakingbackend.push.ExpoPushClient;
import sportify.matchmakingbackend.repository.PushTokenRepository;
import sportify.matchmakingbackend.repository.UserRepository;
import sportify.matchmakingbackend.service.domain.PushService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PushServiceImpl implements PushService {

    private final PushTokenRepository pushTokenRepository;
    private final UserRepository userRepository;
    private final ExpoPushClient expoPushClient;

    public PushServiceImpl(PushTokenRepository pushTokenRepository, UserRepository userRepository,
                           ExpoPushClient expoPushClient) {
        this.pushTokenRepository = pushTokenRepository;
        this.userRepository = userRepository;
        this.expoPushClient = expoPushClient;
    }

    @Override
    @Transactional
    public void register(Long userId, String token) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        PushToken pushToken = pushTokenRepository.findByToken(token)
                .orElseGet(() -> new PushToken(token, user));
        pushToken.setUser(user);
        pushToken.setUpdatedAt(LocalDateTime.now());
        pushTokenRepository.save(pushToken);
    }

    @Override
    @Transactional
    public void unregister(Long userId, String token) {
        pushTokenRepository.deleteByTokenAndUserId(token, userId);
    }

    // без @Transactional: HTTP повикот кон Expo не треба да држи конекција кон базата
    @Override
    public void sendToUser(Long userId, String title, String body, Map<String, Object> data) {
        List<ExpoPushClient.Message> messages = pushTokenRepository.findByUserId(userId).stream()
                .map(pushToken -> ExpoPushClient.Message.of(pushToken.getToken(), title, body, data))
                .toList();

        List<String> invalid = expoPushClient.send(messages);
        if (!invalid.isEmpty()) {
            pushTokenRepository.deleteByTokenIn(invalid);
        }
    }
}

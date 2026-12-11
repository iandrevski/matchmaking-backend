package sportify.matchmakingbackend.events;

// ново (или ажурирано) известување во базата → се праќа и како push на телефон
public record NotificationCreated(Long recipientId, Long notificationId, String type,
                                  String title, String body, Long matchId) {
}

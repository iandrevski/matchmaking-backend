package sportify.matchmakingbackend.service.application;

import sportify.matchmakingbackend.dto.PushTokenDto;

public interface PushTokenApplicationService {

    void register(Long userId, PushTokenDto dto);

    void unregister(Long userId, PushTokenDto dto);
}

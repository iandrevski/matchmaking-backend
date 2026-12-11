package sportify.matchmakingbackend.service.application.impl;

import org.springframework.stereotype.Service;
import sportify.matchmakingbackend.dto.PushTokenDto;
import sportify.matchmakingbackend.service.application.PushTokenApplicationService;
import sportify.matchmakingbackend.service.domain.PushService;

@Service
public class PushTokenApplicationServiceImpl implements PushTokenApplicationService {

    private final PushService pushService;

    public PushTokenApplicationServiceImpl(PushService pushService) {
        this.pushService = pushService;
    }

    @Override
    public void register(Long userId, PushTokenDto dto) {
        pushService.register(userId, dto.token());
    }

    @Override
    public void unregister(Long userId, PushTokenDto dto) {
        pushService.unregister(userId, dto.token());
    }
}

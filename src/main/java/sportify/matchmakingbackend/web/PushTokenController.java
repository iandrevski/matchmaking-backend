package sportify.matchmakingbackend.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import sportify.matchmakingbackend.dto.PushTokenDto;
import sportify.matchmakingbackend.service.application.PushTokenApplicationService;

// телефонот го пријавува својот push токен по најава и го одјавува при одјава
@RestController
@RequestMapping("/api/push-tokens")
public class PushTokenController {

    private final PushTokenApplicationService pushTokenApplicationService;

    public PushTokenController(PushTokenApplicationService pushTokenApplicationService) {
        this.pushTokenApplicationService = pushTokenApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(@Valid @RequestBody PushTokenDto dto, @AuthenticationPrincipal Jwt jwt) {
        pushTokenApplicationService.register(userId(jwt), dto);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unregister(@Valid @RequestBody PushTokenDto dto, @AuthenticationPrincipal Jwt jwt) {
        pushTokenApplicationService.unregister(userId(jwt), dto);
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}

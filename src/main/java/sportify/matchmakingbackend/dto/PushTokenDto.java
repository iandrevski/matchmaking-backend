package sportify.matchmakingbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// токенот што го дава expo-notifications на телефонот
public record PushTokenDto(
        @NotBlank
        @Size(max = 200)
        @Pattern(regexp = "^Expo(nent)?PushToken\\[.+]$", message = "must be an Expo push token")
        String token) {
}

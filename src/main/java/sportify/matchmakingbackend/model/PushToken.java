package sportify.matchmakingbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Expo push токен на еден уред (телефон); еден корисник може да има повеќе уреди
@Entity
@Table(name = "push_tokens", indexes = @Index(columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
public class PushToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // на пр. ExponentPushToken[xxxxxxxxxxxxxxxxxxxxxx]; еден уред = еден токен
    @Column(nullable = false, unique = true, length = 200)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    // последен пат кога апликацијата го пријавила токенот
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public PushToken(String token, User user) {
        this.token = token;
        this.user = user;
        this.updatedAt = LocalDateTime.now();
    }
}

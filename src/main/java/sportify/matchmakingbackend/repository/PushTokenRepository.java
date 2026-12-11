package sportify.matchmakingbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sportify.matchmakingbackend.model.PushToken;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PushTokenRepository extends JpaRepository<PushToken, Long> {

    Optional<PushToken> findByToken(String token);

    List<PushToken> findByUserId(Long userId);

    // одјава: се брише само ако токенот е на тој корисник
    @Transactional
    @Modifying
    @Query("delete from PushToken t where t.token = :token and t.user.id = :userId")
    int deleteByTokenAndUserId(@Param("token") String token, @Param("userId") Long userId);

    // токени што Expo ги одбил (апликацијата е избришана од телефонот)
    @Transactional
    @Modifying
    @Query("delete from PushToken t where t.token in :tokens")
    int deleteByTokenIn(@Param("tokens") Collection<String> tokens);
}

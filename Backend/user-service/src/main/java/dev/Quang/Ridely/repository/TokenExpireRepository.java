package dev.Quang.Ridely.repository;

import dev.Quang.Ridely.entity.TokenExpire;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface TokenExpireRepository extends JpaRepository<TokenExpire,Long> {

    @EntityGraph(attributePaths = "user.role")
    Optional<TokenExpire> findByJti(String jti);

    @Modifying
    @Query("""
       UPDATE TokenExpire t
       SET t.expiredAt = :now
       WHERE t.user.id = :userId AND t.expiredAt > :now
""")
    int expireAllByUserId(Long userId, Instant now);
}

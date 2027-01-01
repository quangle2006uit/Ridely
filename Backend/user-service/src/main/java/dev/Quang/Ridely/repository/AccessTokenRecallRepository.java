package dev.Quang.Ridely.repository;

import dev.Quang.Ridely.entity.AccessTokenRecall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccessTokenRecallRepository extends JpaRepository<AccessTokenRecall, Long> {
    boolean existsByJti(String jti);
}

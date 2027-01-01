package dev.Quang.Ridely.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

// Access token bị thu hồi trước khi hết hạn
@Entity
@Table(name = "access_token_recall")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AccessTokenRecall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "jti", nullable = false, unique = true, length = 36)
    String jti;

    @Column(name = "expired_at", nullable = false)
    Instant expiredAt;

    @CreationTimestamp
    @Column(name = "recalled_at", nullable = false, updatable = false)
    Instant recalledAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;
}

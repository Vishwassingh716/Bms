package com.vishwas.bms.repository;



import com.vishwas.bms.entity.UserInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserInvitationRepository
        extends JpaRepository<UserInvitation, UUID> {

    Optional<UserInvitation> findByTokenHash(String tokenHash);

    Optional<UserInvitation> findByUserIdAndAcceptedAtIsNullAndRevokedAtIsNull(
            UUID userId
    );

    boolean existsByTokenHash(String tokenHash);
}

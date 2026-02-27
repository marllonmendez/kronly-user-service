package com.marllonmendez.user.repositories;

import com.marllonmendez.user.entities.UserEntity;
import com.marllonmendez.user.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    UserDetails findByEmail(String email);
//    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByUserId(UUID userId);

    Page<UserEntity> findAllByUserStatus(UserStatus userStatus, Pageable pageable);

//    UserDetails findByLogin(String email);

}

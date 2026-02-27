package com.marllonmendez.user.services;

import com.marllonmendez.user.dtos.UserRequestDTO;
import com.marllonmendez.user.dtos.UserResponseDTO;
import com.marllonmendez.user.dtos.UserUpdateDTO;
import com.marllonmendez.user.entities.UserEntity;
import com.marllonmendez.user.enums.UserStatus;
import com.marllonmendez.user.exceptions.NotFoundException;
import com.marllonmendez.user.exceptions.ValidException;
import com.marllonmendez.user.mappers.UserMapper;
import com.marllonmendez.user.producer.UserProducer;
import com.marllonmendez.user.repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProducer userProducer;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO userRequestDTO) {
        if (userRepository.findByEmail(userRequestDTO.email()) != null) {
            throw new ValidException("User already exists");
        }

        UserEntity userEntity = userMapper.toEntity(userRequestDTO);
        userEntity.setPassword(passwordEncoder.encode(userRequestDTO.password()));

        var user = userMapper.toDTO(
                userRepository.save(userEntity)
        );

        userProducer.publishMessageEmail(user);

        return user;
    }

    public UserResponseDTO findMe() {
        var userEntity = getAuthUser();
        return userMapper.toDTO(userEntity);
    }

    public UserResponseDTO updateMe(UserUpdateDTO userUpdateDTO) {
        var userEntity = getAuthUser();

        if (userEntity.getUserStatus() == UserStatus.INACTIVE) {
            throw new ValidException("User is already inactive");
        }

        if (userUpdateDTO.name() != null && !userUpdateDTO.name().isBlank()) {
            userEntity.setName(userUpdateDTO.name());
        }

        if (userUpdateDTO.email() != null && !userUpdateDTO.email().isBlank()) {
            userEntity.setEmail(userUpdateDTO.email());
        }

        if (userUpdateDTO.password() != null && !userUpdateDTO.password().isBlank()) {
            userEntity.setPassword(passwordEncoder.encode(userUpdateDTO.password()));
        }

        userEntity.setUpdatedAt(LocalDateTime.now());

        return userMapper.toDTO(userRepository.save(userEntity));
    }

    public UserResponseDTO findUser(UUID userId) {
        return userMapper.toDTO(
                userRepository.findByUserId(userId)
                        .orElseThrow(() -> new NotFoundException("User not found"))
        );
    }

    public Page<UserResponseDTO> findAllUsers(Pageable pageable) {
        Page<UserEntity> users = userRepository.findAllByUserStatus(UserStatus.ACTIVE, pageable);
        return users.map(userMapper::toDTO);
    }

    public UserResponseDTO deactivateUser(UUID userId) {
        UserEntity userEntity = userRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (userEntity.getUserStatus() == UserStatus.INACTIVE) {
            throw new ValidException("User is already inactive");
        }

        userEntity.setUserStatus(UserStatus.INACTIVE);

        return userMapper.toDTO(userRepository.save(userEntity));
    }

    private UserEntity getAuthUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ValidException("User is not authenticated");
        }

        var email = authentication.getName();
        var userEntity = (UserEntity) userRepository.findByEmail(email);

        if (userEntity == null) {
            throw new NotFoundException("User not found");
        }

        return userEntity;
    }

}
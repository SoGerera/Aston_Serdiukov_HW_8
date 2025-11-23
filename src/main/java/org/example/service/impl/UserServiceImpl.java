package org.example.service.impl;

import org.example.dto.CreateUserDto;
import org.example.dto.UpdateUserDto;
import org.example.dto.UserDto;
import org.example.dto.UserEventDto;
import org.example.dto.UserMapper;
import org.example.entity.User;
import org.example.kafka.UserEventProducer;
import org.example.repository.UserRepository;
import org.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Autowired(required = false)
    private UserEventProducer userEventProducer;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserDto createUser(CreateUserDto createUserDto) {
        if (userRepository.existsByEmail(createUserDto.getEmail())) {
            throw new IllegalArgumentException("User with email " + createUserDto.getEmail() + " already exists");
        }

        User user = userMapper.toEntity(createUserDto);
        User savedUser = userRepository.save(user);
        UserDto userDto = userMapper.toDto(savedUser);

        // Send Kafka event
        publishUserEvent("USER_CREATED", userDto);

        return userDto;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + id + " not found"));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateUser(Long id, UpdateUserDto updateUserDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + id + " not found"));

        // Check if email is being changed and if new email already exists
        if (updateUserDto.getEmail() != null &&
            !updateUserDto.getEmail().equals(user.getEmail()) &&
            userRepository.existsByEmail(updateUserDto.getEmail())) {
            throw new IllegalArgumentException("User with email " + updateUserDto.getEmail() + " already exists");
        }

        userMapper.updateEntity(user, updateUserDto);
        User updatedUser = userRepository.save(user);
        UserDto userDto = userMapper.toDto(updatedUser);

        // Send Kafka event
        publishUserEvent("USER_UPDATED", userDto);

        return userDto;
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + id + " not found"));

        UserDto userDto = userMapper.toDto(user);

        userRepository.deleteById(id);

        // Send Kafka event
        publishUserEvent("USER_DELETED", userDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    private void publishUserEvent(String eventType, UserDto userDto) {
        if (userEventProducer != null) {
            try {
                UserEventDto event = new UserEventDto(
                        eventType,
                        userDto.getId(),
                        userDto.getName(),
                        userDto.getEmail(),
                        LocalDateTime.now()
                );
                userEventProducer.sendUserEvent(event);
                logger.info("Published {} event for user: {}", eventType, userDto.getEmail());
            } catch (Exception e) {
                logger.error("Failed to publish {} event for user: {}", eventType, userDto.getEmail(), e);
                // Don't fail the transaction if Kafka is unavailable
            }
        } else {
            logger.warn("Kafka producer not available, skipping event publication");
        }
    }
}

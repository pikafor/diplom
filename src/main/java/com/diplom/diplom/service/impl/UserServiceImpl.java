package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.RegisterRequest;
import com.diplom.diplom.dto.response.AchievementResponse;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.dto.response.UserProfileResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.mapper.TaskMapper;
import com.diplom.diplom.mapper.UserMapper;
import com.diplom.diplom.repository.TaskRepository;
import com.diplom.diplom.repository.UserAchievementRepository;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.GamificationService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final GamificationService gamificationService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName() != null ? request.getFullName() : request.getUsername());

        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getUsername());

        return savedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(User user) {
        long completedTasks = taskRepository.countByUserAndCompleted(user, true);
        long activeTasks = taskRepository.countByUserAndCompleted(user, false);
        long achievementsCount = userAchievementRepository.countByUser(user);
        
        // Логирование для отладки
        log.info("=== USER PROFILE STATS ===");
        log.info("User: {}", user.getUsername());
        log.info("Completed tasks: {}", completedTasks);
        log.info("Active tasks: {}", activeTasks);
        log.info("Achievements: {}", achievementsCount);
        log.info("Total XP: {}", user.getTotalXp());
        log.info("Streak days: {}", user.getStreakDays());
        log.info("========================");

        List<TaskResponse> recentTasks = taskRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .limit(5)
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        List<AchievementResponse> achievements = userAchievementRepository.findByUser(user)
                .stream()
                .map(userMapper::toAchievementResponse)
                .collect(Collectors.toList());

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .level(user.getLevel())
                .xp(user.getXp())
                .totalXp(user.getTotalXp())
                .nextLevelXp(gamificationService.getXpForNextLevel(user))
                .xpProgressPercent(gamificationService.getProgressPercent(user))
                .completedTasksCount((int) completedTasks)
                .activeTasksCount((int) activeTasks)
                .achievementsCount((int) achievementsCount)
                .streakDays(user.getStreakDays() != null ? user.getStreakDays() : 0)
                .recentTasks(recentTasks)
                .achievements(achievements)
                .build();
    }

    @Override
    @Transactional
    public void updateLastActive(User user) {
        user.setLastActive(LocalDateTime.now());
        userRepository.save(user);
    }
}
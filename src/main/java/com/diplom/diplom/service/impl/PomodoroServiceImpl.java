package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.StartPomodoroRequest;
import com.diplom.diplom.dto.response.PomodoroResponse;
import com.diplom.diplom.entity.PomodoroSession;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.repository.PomodoroSessionRepository;
import com.diplom.diplom.repository.TaskRepository;
import com.diplom.diplom.service.GamificationService;
import com.diplom.diplom.service.PomodoroService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PomodoroServiceImpl implements PomodoroService {

    private static final int XP_PER_POMODORO = 25;
    private static final int COINS_PER_POMODORO = 10;

    private final PomodoroSessionRepository pomodoroSessionRepository;
    private final TaskRepository taskRepository;
    private final GamificationService gamificationService;

    @Override
    @Transactional
    public PomodoroResponse startSession(User user, StartPomodoroRequest request) {
        Task task = null;
        if (request.getTaskId() != null) {
            task = taskRepository.findById(request.getTaskId())
                    .orElseThrow(() -> new RuntimeException("Task not found"));

            if (!task.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Task does not belong to user");
            }
        }

        PomodoroSession session = new PomodoroSession();
        session.setUser(user);
        session.setTask(task);
        session.setDurationMinutes(request.getDurationMinutes() != null ?
                request.getDurationMinutes() : 25);
        session.setCompleted(false);
        session.setBreaksCount(0);

        PomodoroSession saved = pomodoroSessionRepository.save(session);
        log.info("User {} started pomodoro session", user.getUsername());

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public PomodoroResponse completeSession(User user, Long sessionId) {
        PomodoroSession session = pomodoroSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Pomodoro session not found"));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Session does not belong to user");
        }

        if (session.getCompleted()) {
            throw new RuntimeException("Session already completed");
        }

        session.setCompleted(true);
        session.setCompletedAt(LocalDateTime.now());
        PomodoroSession saved = pomodoroSessionRepository.save(session);

        // Начисляем награду
        gamificationService.addXp(user, XP_PER_POMODORO, "POMODORO");
        gamificationService.addCoins(user, COINS_PER_POMODORO, "POMODORO");

        log.info("User {} completed pomodoro session, earned {} XP",
                user.getUsername(), XP_PER_POMODORO);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PomodoroResponse> getUserSessions(User user) {
        return pomodoroSessionRepository.findByUserOrderByStartedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public int getTodaySessionsCount(User user) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        return pomodoroSessionRepository.countByUserAndStartedAtBetween(user, start, end);
    }

    private PomodoroResponse mapToResponse(PomodoroSession session) {
        return PomodoroResponse.builder()
                .id(session.getId())
                .taskTitle(session.getTask() != null ? session.getTask().getTitle() : null)
                .durationMinutes(session.getDurationMinutes())
                .breaksCount(session.getBreaksCount())
                .completed(session.getCompleted())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .earnedXp(session.getCompleted() ? XP_PER_POMODORO : 0)
                .earnedCoins(session.getCompleted() ? COINS_PER_POMODORO : 0)
                .build();
    }
}
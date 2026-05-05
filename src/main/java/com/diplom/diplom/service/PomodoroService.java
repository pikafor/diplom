package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.StartPomodoroRequest;
import com.diplom.diplom.dto.response.PomodoroResponse;
import com.diplom.diplom.entity.User;
import java.util.List;

public interface PomodoroService {

    PomodoroResponse startSession(User user, StartPomodoroRequest request);

    PomodoroResponse completeSession(User user, Long sessionId);

    List<PomodoroResponse> getUserSessions(User user);

    int getTodaySessionsCount(User user);
}
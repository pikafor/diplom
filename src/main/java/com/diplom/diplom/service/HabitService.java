package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.CreateHabitRequest;
import com.diplom.diplom.dto.response.HabitResponse;
import com.diplom.diplom.entity.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface HabitService {

    List<HabitResponse> getUserHabits(User user);
    
    List<HabitResponse> getActiveHabits(User user);
    
    List<HabitResponse> getCompletedTodayHabits(User user);
    
    List<HabitResponse> getHabitsByCategory(User user, String category);
    
    Map<String, Object> getHabitStatistics(User user);

    HabitResponse createHabit(User user, CreateHabitRequest request);
    
    HabitResponse updateHabit(User user, Long habitId, CreateHabitRequest request);

    HabitResponse completeHabit(User user, Long habitId, int count);
    
    HabitResponse uncompleteHabit(User user, Long habitId);

    void deleteHabit(User user, Long habitId);

    void updateHabitStreaks(User user);
    
    void checkAndRemindHabits(User user);
    
    List<HabitResponse> getOverdueHabits(User user);
}
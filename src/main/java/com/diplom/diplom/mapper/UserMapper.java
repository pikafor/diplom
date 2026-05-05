package com.diplom.diplom.mapper;

import com.diplom.diplom.dto.response.AchievementResponse;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.dto.response.UserProfileResponse;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserAchievement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Mapping(target = "nextLevelXp", ignore = true)
    @Mapping(target = "xpProgressPercent", ignore = true)
    @Mapping(target = "completedTasksCount", ignore = true)
    @Mapping(target = "activeTasksCount", ignore = true)
    @Mapping(target = "achievementsCount", ignore = true)
    @Mapping(target = "recentTasks", ignore = true)
    @Mapping(target = "achievements", ignore = true)
    UserProfileResponse toProfileResponse(User user);

    @Mapping(source = "userAchievement.achievement", target = ".")
    @Mapping(target = "unlocked", constant = "true")
    AchievementResponse toAchievementResponse(UserAchievement userAchievement);

    @Named("toTaskResponse")
    TaskResponse toTaskResponse(Task task);

    List<TaskResponse> toTaskResponseList(List<Task> tasks);
}
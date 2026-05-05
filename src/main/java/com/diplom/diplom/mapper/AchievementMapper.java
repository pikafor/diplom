package com.diplom.diplom.mapper;

import com.diplom.diplom.dto.response.AchievementResponse;
import com.diplom.diplom.entity.Achievement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper(componentModel = "spring")
public interface AchievementMapper {

    AchievementMapper INSTANCE = Mappers.getMapper(AchievementMapper.class);

    @Mapping(target = "unlocked", constant = "false")
    AchievementResponse toResponse(Achievement achievement);

    List<AchievementResponse> toResponseList(List<Achievement> achievements);
}
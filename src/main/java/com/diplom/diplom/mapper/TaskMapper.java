package com.diplom.diplom.mapper;

import com.diplom.diplom.dto.request.TaskRequest;
import com.diplom.diplom.dto.response.TaskResponse;
import com.diplom.diplom.entity.Task;
import com.diplom.diplom.entity.Task.Category;
import com.diplom.diplom.entity.Task.Priority;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    TaskMapper INSTANCE = Mappers.getMapper(TaskMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "completed", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "xpReward", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(source = "priority", target = "priority", qualifiedByName = "stringToPriority")
    @Mapping(source = "category", target = "category", qualifiedByName = "stringToCategory", defaultValue = "OTHER")
    Task toEntity(TaskRequest request);

    @Mapping(target = "priorityColor", source = "priority", qualifiedByName = "priorityToColor")
    @Mapping(target = "categoryIcon", source = "category", qualifiedByName = "categoryToIcon")
    @Mapping(target = "daysUntilDue", ignore = true)
    @Mapping(target = "isOverdue", ignore = true)
    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "groupName", source = "group.name")
    @Mapping(target = "groupColor", source = "group.colorCode")
    TaskResponse toResponse(Task task);

    @Named("stringToPriority")
    default Priority stringToPriority(String priority) {
        if (priority == null || priority.trim().isEmpty()) return Priority.MEDIUM;
        try {
            return Priority.valueOf(priority.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Priority.MEDIUM;
        }
    }
    
    @Named("stringToCategory")
    default Category stringToCategory(String category) {
        if (category == null || category.trim().isEmpty()) return Category.OTHER;
        try {
            return Category.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Category.OTHER;
        }
    }
    
    @Named("priorityToColor")
    default String priorityToColor(Priority priority) {
        if (priority == null) return "#3b82f6";
        return priority.getColorCode() != null ? priority.getColorCode() : "#3b82f6";
    }
    
    @Named("categoryToIcon")
    default String categoryToIcon(Category category) {
        if (category == null) return "fas fa-folder";
        return category.getIcon() != null ? category.getIcon() : "fas fa-folder";
    }
}
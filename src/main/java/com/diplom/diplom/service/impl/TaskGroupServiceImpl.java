package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.TaskGroupRequest;
import com.diplom.diplom.dto.response.TaskGroupResponse;
import com.diplom.diplom.entity.TaskGroup;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.TaskGroupRepository;
import com.diplom.diplom.service.TaskGroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskGroupServiceImpl implements TaskGroupService {

    private final TaskGroupRepository taskGroupRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TaskGroupResponse> getUserGroups(User user) {
        return taskGroupRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(group -> TaskGroupResponse.builder()
                        .id(group.getId())
                        .name(group.getName())
                        .description(group.getDescription())
                        .colorCode(group.getColorCode())
                        .tasksCount(group.getTasks() != null ? group.getTasks().size() : 0)
                        .createdAt(group.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TaskGroupResponse createGroup(User user, TaskGroupRequest request) {
        log.info("=== CREATE GROUP REQUEST ===");
        log.info("Name: {}", request.getName());
        log.info("Description: {}", request.getDescription());
        log.info("ColorCode: {}", request.getColorCode());
        log.info("============================");
        
        if (taskGroupRepository.existsByUserAndName(user, request.getName())) {
            throw new BusinessException("Группа с таким названием уже существует");
        }

        TaskGroup group = new TaskGroup();
        group.setUser(user);
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setColorCode(request.getColorCode() != null ? request.getColorCode() : "#6b7280");

        taskGroupRepository.save(group);
        
        log.info("=== GROUP SAVED ===");
        log.info("Group ID: {}", group.getId());
        log.info("Name: {}", group.getName());
        log.info("User ID: {}", user.getId());
        log.info("==================");

        log.info("Created task group: {} for user: {}", group.getName(), user.getUsername());

        return TaskGroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .colorCode(group.getColorCode())
                .tasksCount(0)
                .createdAt(group.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public TaskGroupResponse updateGroup(Long groupId, User user, TaskGroupRequest request) {
        TaskGroup group = taskGroupRepository.findById(groupId)
                .orElseThrow(() -> new BusinessException("Группа не найдена"));

        if (!group.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Нет прав для редактирования этой группы");
        }

        if (!group.getName().equals(request.getName()) && 
            taskGroupRepository.existsByUserAndName(user, request.getName())) {
            throw new BusinessException("Группа с таким названием уже существует");
        }

        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setColorCode(request.getColorCode() != null ? request.getColorCode() : group.getColorCode());

        taskGroupRepository.save(group);

        log.info("Updated task group: {} for user: {}", group.getName(), user.getUsername());

        return TaskGroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .colorCode(group.getColorCode())
                .tasksCount(group.getTasks() != null ? group.getTasks().size() : 0)
                .createdAt(group.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public void deleteGroup(Long groupId, User user) {
        TaskGroup group = taskGroupRepository.findById(groupId)
                .orElseThrow(() -> new BusinessException("Группа не найдена"));

        if (!group.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Нет прав для удаления этой группы");
        }

        // Удаляем группу (задачи остаются без группы)
        taskGroupRepository.delete(group);

        log.info("Deleted task group: {} for user: {}", group.getName(), user.getUsername());
    }
}

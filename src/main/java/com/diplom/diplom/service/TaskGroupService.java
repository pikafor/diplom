package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.TaskGroupRequest;
import com.diplom.diplom.dto.response.TaskGroupResponse;
import com.diplom.diplom.entity.TaskGroup;
import com.diplom.diplom.entity.User;

import java.util.List;

public interface TaskGroupService {
    List<TaskGroupResponse> getUserGroups(User user);
    TaskGroupResponse createGroup(User user, TaskGroupRequest request);
    TaskGroupResponse updateGroup(Long groupId, User user, TaskGroupRequest request);
    void deleteGroup(Long groupId, User user);
}

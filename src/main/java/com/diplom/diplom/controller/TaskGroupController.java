package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.TaskGroupRequest;
import com.diplom.diplom.dto.response.TaskGroupResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.TaskGroupService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/task-groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TaskGroupController {

    private final TaskGroupService taskGroupService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<TaskGroupResponse>> getUserGroups(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskGroupService.getUserGroups(user));
    }

    @PostMapping
    public ResponseEntity<TaskGroupResponse> createGroup(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TaskGroupRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskGroupService.createGroup(user, request));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<TaskGroupResponse> updateGroup(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long groupId,
            @Valid @RequestBody TaskGroupRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(taskGroupService.updateGroup(groupId, user, request));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long groupId) {
        User user = userService.findByUsername(userDetails.getUsername());
        taskGroupService.deleteGroup(groupId, user);
        return ResponseEntity.ok().build();
    }
}

package com.diplom.diplom.repository;

import com.diplom.diplom.entity.TaskGroup;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskGroupRepository extends JpaRepository<TaskGroup, Long> {
    List<TaskGroup> findByUserOrderByCreatedAtDesc(User user);
    
    boolean existsByUserAndName(User user, String name);
}

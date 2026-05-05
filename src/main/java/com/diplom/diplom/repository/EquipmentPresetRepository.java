package com.diplom.diplom.repository;

import com.diplom.diplom.entity.EquipmentPreset;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentPresetRepository extends JpaRepository<EquipmentPreset, Long> {
    
    List<EquipmentPreset> findByUser(User user);
    
    Optional<EquipmentPreset> findByUserAndId(User user, Long id);
    
    @Query("SELECT ep FROM EquipmentPreset ep WHERE ep.user = :user AND ep.isActive = true")
    Optional<EquipmentPreset> findActivePreset(@Param("user") User user);
    
    @Query("SELECT COUNT(ep) > 0 FROM EquipmentPreset ep WHERE ep.user = :user AND ep.name = :name")
    boolean existsByName(@Param("user") User user, @Param("name") String name);
}

package com.diplom.diplom.repository;

import com.diplom.diplom.entity.DailyBonus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DailyBonusRepository extends JpaRepository<DailyBonus, Long> {
    
    List<DailyBonus> findAllByOrderByIdAsc();
}
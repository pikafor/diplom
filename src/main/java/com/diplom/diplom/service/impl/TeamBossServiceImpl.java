package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.TeamBossResponse;
import com.diplom.diplom.entity.Achievement;
import com.diplom.diplom.entity.TeamBoss;
import com.diplom.diplom.entity.TeamBossParticipant;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.AchievementRepository;
import com.diplom.diplom.repository.TeamBossParticipantRepository;
import com.diplom.diplom.repository.TeamBossRepository;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.TeamBossService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TeamBossServiceImpl implements TeamBossService {

    private final TeamBossRepository bossRepository;
    private final TeamBossParticipantRepository participantRepository;
    private final UserRepository userRepository;
    private final AchievementRepository achievementRepository;

    @Override
    public TeamBossResponse createTeamBoss(String name, String description, String iconUrl, 
                                        int maxHealth, int level, int stage, int totalStages) {
        TeamBoss boss = new TeamBoss();
        boss.setName(name);
        boss.setDescription(description);
        boss.setIconUrl(iconUrl);
        boss.setCurrentHealth(maxHealth);
        boss.setMaxHealth(maxHealth);
        boss.setLevel(level);
        boss.setStatus(TeamBoss.Status.ACTIVE);
        boss.setStage(stage);
        boss.setTotalStages(totalStages);
        
        boss = bossRepository.save(boss);
        
        return mapToBossResponse(boss);
    }

    @Override
    public TeamBossResponse getActiveBoss() {
        return bossRepository.findActiveBoss()
            .map(this::mapToBossResponse)
            .orElse(null);
    }

    @Override
    public TeamBossResponse attackBoss(User user, int damage) {
        TeamBoss boss = bossRepository.findActiveBoss()
            .orElseThrow(() -> new BusinessException("Нет активного босса"));
        
        if (damage <= 0) {
            throw new BusinessException("Урон должен быть положительным");
        }
        
        // Проверяем, не наносит ли пользователь слишком большой урон
        int maxDamagePerAttack = boss.getMaxHealth() / 10; // Максимум 10% от здоровья за атаку
        if (damage > maxDamagePerAttack) {
            damage = maxDamagePerAttack;
        }
        
        // Обновляем здоровье босса
        int remainingHealth = Math.max(0, boss.getCurrentHealth() - damage);
        boss.setCurrentHealth(remainingHealth);
        
        // Проверяем, повержен ли босс
        if (remainingHealth == 0) {
            boss.setStatus(TeamBoss.Status.DEFEATED);
            boss.setCompletedAt(LocalDateTime.now());
            
            // Создаем награду за победу
            createBossReward(boss);
        }
        
        bossRepository.save(boss);
        
        // Создаем или обновляем запись участника
        TeamBossParticipant participant = participantRepository.findByUserAndBoss(user.getId(), boss.getId())
            .orElseGet(() -> {
                TeamBossParticipant newParticipant = new TeamBossParticipant();
                newParticipant.setUser(user);
                newParticipant.setBoss(boss);
                newParticipant.setDamageDealt(0);
                return participantRepository.save(newParticipant);
            });
        
        participant.setDamageDealt(participant.getDamageDealt() + damage);
        participantRepository.save(participant);
        
        return mapToBossResponse(boss);
    }

    @Override
    public TeamBossResponse completeBoss(User user) {
        TeamBoss boss = bossRepository.findActiveBoss()
            .orElseThrow(() -> new BusinessException("Нет активного босса"));
        
        if (boss.getCurrentHealth() > 0) {
            throw new BusinessException("Босс еще не повержен");
        }
        
        if (boss.getStatus() != TeamBoss.Status.DEFEATED) {
            throw new BusinessException("Босс не в статусе 'повержен'");
        }
        
        // Проверяем, участвовал ли пользователь в атаке
        TeamBossParticipant participant = participantRepository.findByUserAndBoss(user.getId(), boss.getId())
            .orElseThrow(() -> new BusinessException("Вы не участвовали в атаке босса"));
        
        // Раздаем награды участникам
        distributeRewards(boss);
        
        // Создаем следующую стадию, если есть
        TeamBoss nextBoss = createNextStageBoss(boss);
        
        TeamBossResponse response = mapToBossResponse(boss);
        if (nextBoss != null) {
            response.setNextBoss(mapToBossResponse(nextBoss));
        }
        
        return response;
    }

    @Override
    public TeamBossResponse getNextBossStage() {
        Integer highestStage = bossRepository.findHighestDefeatedStage();
        Integer nextStage = (highestStage != null ? highestStage : 0) + 1;
        
        return bossRepository.findBossByStage(nextStage)
            .map(boss -> {
                boss.setStatus(TeamBoss.Status.ACTIVE);
                bossRepository.save(boss);
                return mapToBossResponse(boss);
            })
            .orElse(null);
    }

    @Override
    public TeamBossResponse getBossStatus(Long bossId) {
        TeamBoss boss = findBossById(bossId);
        return mapToBossResponse(boss);
    }

    @Override
    public TeamBoss findBossById(Long bossId) {
        return bossRepository.findById(bossId)
            .orElseThrow(() -> new BusinessException("Босс не найден"));
    }
    
    private void createBossReward(TeamBoss boss) {
        // Создаем достижение-награду
        Achievement reward = new Achievement();
        reward.setCode("BOSS_DEFEATED_" + boss.getId());
        reward.setTitle("Повержен босс: " + boss.getName());
        reward.setDescription("Вы повели босса " + boss.getName() + " на стадии " + boss.getStage());
        reward.setIcon("boss_reward");
        reward.setConditionType(Achievement.ConditionType.TOTAL_XP); // Используем существующий тип, так как BOSS_DEFEATED не существует
        reward.setConditionValue(boss.getStage());
        reward.setRewardXp(boss.getLevel() * 100);
        reward.setRewardCoins(boss.getLevel() * 50);
        reward.setCategory(Achievement.Category.SPECIAL); // Используем существующую категорию, так как TEAM_BOSS не существует
        
        achievementRepository.save(reward);
        boss.setReward(reward);
        bossRepository.save(boss);
    }
    
    private void distributeRewards(TeamBoss boss) {
        if (boss.getReward() == null) {
            return;
        }
        
        // Получаем всех участников, нанесших урон
        List<TeamBossParticipant> participants = participantRepository.findByBossIdOrderByDamageDesc(boss.getId());
        
        // Раздаем награды пропорционально нанесенному урону
        int totalDamage = participants.stream().mapToInt(TeamBossParticipant::getDamageDealt).sum();
        
        for (TeamBossParticipant participant : participants) {
            if (totalDamage > 0) {
                double share = (double) participant.getDamageDealt() / totalDamage;
                int xpReward = (int) (boss.getReward().getRewardXp() * share);
                int coinsReward = (int) (boss.getReward().getRewardCoins() * share);
                
                // Награждаем пользователя
                User user = participant.getUser();
                user.setXp(user.getXp() + xpReward);
                user.setTotalXp(user.getTotalXp() + xpReward);
                
                // Обновляем валюту
                if (user.getCurrency() == null) {
                    user.setCurrency(new com.diplom.diplom.entity.UserCurrency());
                    user.getCurrency().setUser(user);
                }
                user.getCurrency().setCoins(user.getCurrency().getCoins() + coinsReward);
                
                userRepository.save(user);
            }
        }
    }
    
    private TeamBoss createNextStageBoss(TeamBoss currentBoss) {
        if (currentBoss.getStage() >= currentBoss.getTotalStages()) {
            return null; // Все стадии пройдены
        }
        
        // Создаем босса следующей стадии
        TeamBoss nextBoss = new TeamBoss();
        nextBoss.setName(currentBoss.getName() + " (Стадия " + (currentBoss.getStage() + 1) + ")");
        nextBoss.setDescription(currentBoss.getDescription());
        nextBoss.setIconUrl(currentBoss.getIconUrl());
        nextBoss.setLevel(currentBoss.getLevel() + 1);
        nextBoss.setStage(currentBoss.getStage() + 1);
        nextBoss.setTotalStages(currentBoss.getTotalStages());
        nextBoss.setMaxHealth(currentBoss.getMaxHealth() * 12 / 10); // +20% здоровья
        nextBoss.setCurrentHealth(nextBoss.getMaxHealth());
        nextBoss.setStatus(TeamBoss.Status.INACTIVE);
        
        bossRepository.save(nextBoss);
        return nextBoss;
    }
    
    private TeamBossResponse mapToBossResponse(TeamBoss boss) {
        TeamBossResponse response = new TeamBossResponse();
        response.setId(boss.getId());
        response.setName(boss.getName());
        response.setDescription(boss.getDescription());
        response.setIconUrl(boss.getIconUrl());
        response.setCurrentHealth(boss.getCurrentHealth());
        response.setMaxHealth(boss.getMaxHealth());
        response.setLevel(boss.getLevel());
        response.setStatus(boss.getStatus());
        response.setStage(boss.getStage());
        response.setTotalStages(boss.getTotalStages());
        response.setCreatedAt(boss.getCreatedAt());
        response.setUpdatedAt(boss.getUpdatedAt());
        response.setCompletedAt(boss.getCompletedAt());
        
        if (boss.getReward() != null) {
            response.setReward(com.diplom.diplom.dto.response.AchievementResponse.builder()
                .id(boss.getReward().getId())
                .title(boss.getReward().getTitle())
                .description(boss.getReward().getDescription())
                .icon(boss.getReward().getIcon())
                .build());
        }
        
        // Добавляем статистику участников
        List<TeamBossParticipant> participants = participantRepository.findByBossIdOrderByDamageDesc(boss.getId());
        response.setParticipantsCount((long) participants.size());
        
        long totalDamage = participants.stream().mapToLong(TeamBossParticipant::getDamageDealt).sum();
        response.setTotalDamage(totalDamage);
        
        return response;
    }
}
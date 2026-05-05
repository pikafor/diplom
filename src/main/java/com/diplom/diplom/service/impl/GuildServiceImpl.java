package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.GuildResponse;
import com.diplom.diplom.entity.Guild;
import com.diplom.diplom.entity.GuildMember;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.mapper.UserMapper;
import com.diplom.diplom.repository.GuildMemberRepository;
import com.diplom.diplom.repository.GuildRepository;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.GuildService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GuildServiceImpl implements GuildService {

    private final GuildRepository guildRepository;
    private final GuildMemberRepository guildMemberRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public GuildResponse createGuild(User user, String name, String description, String iconUrl) {
        if (guildRepository.findByName(name).isPresent()) {
            throw new BusinessException("Гильдия с таким названием уже существует");
        }
        
        if (user.getGuildId() != null) {
            throw new BusinessException("Пользователь уже состоит в гильдии");
        }
        
        Guild guild = new Guild();
        guild.setName(name);
        guild.setDescription(description);
        guild.setIconUrl(iconUrl);
        guild.setLeader(user);
        
        guild = guildRepository.save(guild);
        
        // Создаем запись о членстве лидера
        GuildMember leaderMember = new GuildMember();
        leaderMember.setUser(user);
        leaderMember.setGuild(guild);
        leaderMember.setRole(GuildMember.Role.LEADER);
        guildMemberRepository.save(leaderMember);
        
        // Обновляем пользователя
        user.setGuildId(guild.getId());
        userRepository.save(user);
        
        return mapToGuildResponse(guild);
    }

    @Override
    public GuildResponse joinGuild(User user, Long guildId) {
        Guild guild = findGuildById(guildId);
        
        if (user.getGuildId() != null) {
            throw new BusinessException("Пользователь уже состоит в гильдии");
        }
        
        if (guild.getMemberCount() >= guild.getMaxMembers()) {
            throw new BusinessException("Гильдия достигла максимального количества участников");
        }
        
        // Проверяем, не состоит ли пользователь уже в гильдии
        if (guildMemberRepository.findByUserIdAndGuildId(user.getId(), guildId).isPresent()) {
            throw new BusinessException("Пользователь уже состоит в этой гильдии");
        }
        
        // Создаем запись о членстве
        GuildMember member = new GuildMember();
        member.setUser(user);
        member.setGuild(guild);
        member.setRole(GuildMember.Role.MEMBER);
        guildMemberRepository.save(member);
        
        // Обновляем количество участников
        guild.setMemberCount(guild.getMemberCount() + 1);
        guild.setTotalXp(guild.getTotalXp() + 100); // Начальный вклад
        guildRepository.save(guild);
        
        // Обновляем пользователя
        user.setGuildId(guild.getId());
        userRepository.save(user);
        
        return mapToGuildResponse(guild);
    }

    @Override
    public GuildResponse leaveGuild(User user, Long guildId) {
        Guild guild = findGuildById(guildId);
        
        if (user.getGuildId() == null || !user.getGuildId().equals(guildId)) {
            throw new BusinessException("Пользователь не состоит в этой гильдии");
        }
        
        GuildMember member = guildMemberRepository.findByUserIdAndGuildId(user.getId(), guildId)
            .orElseThrow(() -> new BusinessException("Запись о членстве не найдена"));
        
        if (member.getRole() == GuildMember.Role.LEADER) {
            throw new BusinessException("Лидер не может покинуть гильдию. Передайте лидерство другому участнику.");
        }
        
        // Удаляем запись о членстве
        guildMemberRepository.delete(member);
        
        // Обновляем количество участников
        guild.setMemberCount(Math.max(0, guild.getMemberCount() - 1));
        guildRepository.save(guild);
        
        // Обновляем пользователя
        user.setGuildId(null);
        userRepository.save(user);
        
        return mapToGuildResponse(guild);
    }

    @Override
    public GuildResponse getGuildDetails(Long guildId) {
        Guild guild = findGuildById(guildId);
        return mapToGuildResponse(guild);
    }

    @Override
    public List<GuildResponse> getGuildsByMember(User user) {
        return guildRepository.findByMemberUserId(user.getId()).stream()
            .map(this::mapToGuildResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<GuildResponse> searchGuilds(String name) {
        return guildRepository.findByNameContainingIgnoreCase(name).stream()
            .map(this::mapToGuildResponse)
            .collect(Collectors.toList());
    }

    @Override
    public GuildResponse updateMemberRole(User currentUser, Long guildId, Long memberId, GuildMember.Role newRole) {
        Guild guild = findGuildById(guildId);
        
        // Проверяем права на изменение роли
        GuildMember currentMember = guildMemberRepository.findByUserIdAndGuildId(currentUser.getId(), guildId)
            .orElseThrow(() -> new BusinessException("Вы не состоите в этой гильдии"));
        
        if (currentMember.getRole() != GuildMember.Role.LEADER && currentMember.getRole() != GuildMember.Role.OFFICER) {
            throw new BusinessException("Недостаточно прав для изменения ролей");
        }
        
        GuildMember targetMember = findMemberById(memberId);
        
        if (!targetMember.getGuild().getId().equals(guildId)) {
            throw new BusinessException("Участник не состоит в этой гильдии");
        }
        
        // Лидер может назначать только офицеров и участников
        if (currentMember.getRole() == GuildMember.Role.OFFICER && 
            (newRole == GuildMember.Role.LEADER || newRole == GuildMember.Role.OFFICER)) {
            throw new BusinessException("Офицер не может назначать лидеров и других офицеров");
        }
        
        targetMember.setRole(newRole);
        guildMemberRepository.save(targetMember);
        
        return mapToGuildResponse(guild);
    }

    @Override
    public void deleteGuild(User leader, Long guildId) {
        Guild guild = findGuildById(guildId);
        
        if (!guild.getLeader().getId().equals(leader.getId())) {
            throw new BusinessException("Только лидер может распустить гильдию");
        }
        
        // Проверяем, что в гильдии нет других участников
        if (guild.getMemberCount() > 1) {
            throw new BusinessException("Нельзя распустить гильдию с участниками. Сначала покиньте гильдию или передайте лидерство.");
        }
        
        // Удаляем все записи о членстве
        guildMemberRepository.deleteByGuildId(guildId);
        
        // Обновляем пользователей
        guild.getMembers().forEach(member -> {
            User user = member.getUser();
            user.setGuildId(null);
            userRepository.save(user);
        });
        
        // Удаляем гильдию
        guildRepository.delete(guild);
    }

    @Override
    public Guild findGuildById(Long guildId) {
        return guildRepository.findById(guildId)
            .orElseThrow(() -> new BusinessException("Гильдия не найдена"));
    }

    @Override
    public GuildMember findMemberById(Long memberId) {
        return guildMemberRepository.findById(memberId)
            .orElseThrow(() -> new BusinessException("Участник гильдии не найден"));
    }
    
    private GuildResponse mapToGuildResponse(Guild guild) {
        GuildResponse response = new GuildResponse();
        response.setId(guild.getId());
        response.setName(guild.getName());
        response.setDescription(guild.getDescription());
        response.setIconUrl(guild.getIconUrl());
        response.setLevel(guild.getLevel());
        response.setCurrentXp(guild.getCurrentXp());
        response.setTotalXp(guild.getTotalXp());
        response.setMemberCount(guild.getMemberCount());
        response.setMaxMembers(guild.getMaxMembers());
        response.setCreatedAt(guild.getCreatedAt());
        response.setUpdatedAt(guild.getUpdatedAt());
        
        if (guild.getLeader() != null) {
            response.setLeader(userMapper.toProfileResponse(guild.getLeader()));
        }
        
        return response;
    }
}
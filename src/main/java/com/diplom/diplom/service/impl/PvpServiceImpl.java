package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.PvpCompetitionResponse;
import com.diplom.diplom.dto.response.PvpLeaderboardResponse;
import com.diplom.diplom.dto.response.PvpRankResponse;
import com.diplom.diplom.entity.PvpCompetition;
import com.diplom.diplom.entity.PvpParticipant;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.PvpCompetitionRepository;
import com.diplom.diplom.repository.PvpParticipantRepository;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.PvpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PvpServiceImpl implements PvpService {

    private final PvpCompetitionRepository competitionRepository;
    private final PvpParticipantRepository participantRepository;
    private final UserRepository userRepository;

    @Override
    public PvpCompetitionResponse createCompetition(PvpCompetition.CompetitionType type, PvpCompetition.Period period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = now.truncatedTo(ChronoUnit.HOURS);
        LocalDateTime endDate;
        
        switch (period) {
            case WEEKLY:
                endDate = startDate.plusWeeks(1).minusSeconds(1);
                break;
            case MONTHLY:
                endDate = startDate.plusMonths(1).minusSeconds(1);
                break;
            case SEASONAL:
                endDate = startDate.plusMonths(3).minusSeconds(1);
                break;
            default:
                throw new BusinessException("Неподдерживаемый период соревнования");
        }
        
        PvpCompetition competition = new PvpCompetition();
        competition.setTitle(generateCompetitionTitle(type, period, startDate));
        competition.setType(type);
        competition.setPeriod(period);
        competition.setStartDate(startDate);
        competition.setEndDate(endDate);
        
        competition = competitionRepository.save(competition);
        
        return mapToCompetitionResponse(competition);
    }

    @Override
    public PvpCompetitionResponse getCompetitionDetails(Long competitionId) {
        PvpCompetition competition = findCompetitionById(competitionId);
        return mapToCompetitionResponse(competition);
    }

    @Override
    public PvpCompetitionResponse getCurrentCompetition(PvpCompetition.CompetitionType type) {
        LocalDateTime now = LocalDateTime.now();
        return competitionRepository.findCurrentByType(type, now)
            .map(this::mapToCompetitionResponse)
            .orElse(null);
    }

    @Override
    public PvpCompetitionResponse joinCompetition(User user, Long competitionId) {
        PvpCompetition competition = findCompetitionById(competitionId);
        LocalDateTime now = LocalDateTime.now();
        
        if (competition.getStartDate().isAfter(now)) {
            throw new BusinessException("Соревнование еще не началось");
        }
        
        if (competition.getEndDate().isBefore(now)) {
            throw new BusinessException("Соревнование уже завершено");
        }
        
        // Проверяем, не участвует ли пользователь уже
        if (participantRepository.findByUserIdAndCompetitionId(user.getId(), competitionId).isPresent()) {
            throw new BusinessException("Пользователь уже участвует в этом соревновании");
        }
        
        PvpParticipant participant = new PvpParticipant();
        participant.setUser(user);
        participant.setCompetition(competition);
        participant.setScore(0);
        
        participantRepository.save(participant);
        
        return mapToCompetitionResponse(competition);
    }

    @Override
    public PvpRankResponse getUserRank(User user, Long competitionId) {
        PvpCompetition competition = findCompetitionById(competitionId);
        LocalDateTime now = LocalDateTime.now();
        
        if (competition.getStartDate().isAfter(now)) {
            throw new BusinessException("Соревнование еще не началось");
        }
        
        PvpParticipant participant = participantRepository.findByUserAndCompetition(user.getId(), competitionId)
            .orElseThrow(() -> new BusinessException("Пользователь не участвует в этом соревновании"));
        
        // Получаем количество участников с более высоким счетом
        int higherScores = participantRepository.countHigherScores(competitionId, participant.getScore());
        int rank = higherScores + 1;
        
        // Получаем общее количество участников
        long totalParticipants = participantRepository.countByCompetitionId(competitionId);
        
        return PvpRankResponse.builder()
            .rank(rank)
            .totalParticipants(totalParticipants)
            .score(participant.getScore())
            .competitionId(competitionId)
            .build();
    }

    @Override
    public PvpLeaderboardResponse getLeaderboard(Long competitionId, int page, int size) {
        PvpCompetition competition = findCompetitionById(competitionId);
        
        // Получаем участников, отсортированных по счету
        List<PvpParticipant> participants = participantRepository.findByCompetitionIdOrderByScoreDesc(competitionId);
        
        // Применяем пагинацию
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, participants.size());
        
        if (fromIndex > participants.size()) {
            return new PvpLeaderboardResponse();
        }
        
        List<PvpRankResponse> rankings = participants.subList(fromIndex, toIndex).stream()
            .map(p -> {
                PvpRankResponse rank = new PvpRankResponse();
                rank.setRank(fromIndex + participants.indexOf(p) + 1);
                rank.setScore(p.getScore());
                rank.setCompetitionId(competitionId);
                rank.setUser(userRepository.findById(p.getUser().getId())
                    .map(u -> com.diplom.diplom.dto.response.UserProfileResponse.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .fullName(u.getFullName())
                        .level(u.getLevel())
                        .build())
                    .orElse(null));
                return rank;
            })
            .collect(Collectors.toList());
        
        return PvpLeaderboardResponse.builder()
            .rankings(rankings)
            .competitionId(competitionId)
            .totalParticipants((long) participants.size())
            .page(page)
            .size(size)
            .totalPages((int) Math.ceil((double) participants.size() / size))
            .build();
    }

    @Override
    public List<PvpCompetitionResponse> getCurrentCompetitions() {
        LocalDateTime now = LocalDateTime.now();
        return competitionRepository.findCurrentAll(now).stream()
            .map(this::mapToCompetitionResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<PvpCompetitionResponse> getUpcomingCompetitions(LocalDateTime date) {
        return competitionRepository.findByStartDateAfterOrderByStartDateAsc(date).stream()
            .map(this::mapToCompetitionResponse)
            .collect(Collectors.toList());
    }

    @Override
    public void updateParticipantScore(User user, PvpCompetition.CompetitionType type, int points) {
        LocalDateTime now = LocalDateTime.now();
        
        // Находим текущее соревнование по типу
        PvpCompetition competition = competitionRepository.findCurrentByType(type, now)
            .orElseGet(() -> createDefaultCompetition(type));
        
        // Получаем или создаем участника
        PvpParticipant participant = participantRepository.findByUserAndCompetition(user.getId(), competition.getId())
            .orElseGet(() -> {
                PvpParticipant newParticipant = new PvpParticipant();
                newParticipant.setUser(user);
                newParticipant.setCompetition(competition);
                newParticipant.setScore(0);
                return participantRepository.save(newParticipant);
            });
        
        // Обновляем счет
        participant.setScore(participant.getScore() + points);
        participantRepository.save(participant);
        
        // Обновляем рейтинг пользователя
        updateUserPvpRating(user, type, points);
    }

    @Override
    public PvpCompetition findCompetitionById(Long competitionId) {
        return competitionRepository.findById(competitionId)
            .orElseThrow(() -> new BusinessException("Соревнование не найдено"));
    }
    
    private String generateCompetitionTitle(PvpCompetition.CompetitionType type, PvpCompetition.Period period, LocalDateTime startDate) {
        String typeStr = getTypeString(type);
        String periodStr = getPeriodString(period);
        String dateStr = startDate.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        
        return String.format("%s за %s (%s)", typeStr, periodStr, dateStr);
    }
    
    private String getTypeString(PvpCompetition.CompetitionType type) {
        switch (type) {
            case TASKS_COMPLETED: return "Выполненные задачи";
            case XP_EARNED: return "Набранный опыт";
            case STREAK_DAYS: return "Дни подряд";
            case COINS_EARNED: return "Заработанные монеты";
            default: return type.name();
        }
    }
    
    private String getPeriodString(PvpCompetition.Period period) {
        switch (period) {
            case WEEKLY: return "неделю";
            case MONTHLY: return "месяц";
            case SEASONAL: return "сезон";
            default: return period.name();
        }
    }
    
    private PvpCompetition createDefaultCompetition(PvpCompetition.CompetitionType type) {
        // Создаем соревнование по умолчанию
        PvpCompetition competition = new PvpCompetition();
        competition.setType(type);
        competition.setPeriod(PvpCompetition.Period.WEEKLY);
        competition.setStartDate(LocalDateTime.now());
        competition.setEndDate(LocalDateTime.now().plusWeeks(1));
        competition.setTitle(generateCompetitionTitle(type, PvpCompetition.Period.WEEKLY, LocalDateTime.now()));
        
        return competitionRepository.save(competition);
    }
    
    private void updateUserPvpRating(User user, PvpCompetition.CompetitionType type, int points) {
        // Разные коэффициенты для разных типов соревнований
        double multiplier = 1.0;
        switch (type) {
            case TASKS_COMPLETED: multiplier = 0.1; break;
            case XP_EARNED: multiplier = 0.01; break;
            case STREAK_DAYS: multiplier = 1.0; break;
            case COINS_EARNED: multiplier = 0.05; break;
        }
        
        int ratingIncrease = (int) (points * multiplier);
        user.setPvpRating(user.getPvpRating() + ratingIncrease);
        userRepository.save(user);
    }
    
    private PvpCompetitionResponse mapToCompetitionResponse(PvpCompetition competition) {
        PvpCompetitionResponse response = new PvpCompetitionResponse();
        response.setId(competition.getId());
        response.setTitle(competition.getTitle());
        response.setType(competition.getType());
        response.setPeriod(competition.getPeriod());
        response.setStartDate(competition.getStartDate());
        response.setEndDate(competition.getEndDate());
        response.setCreatedAt(competition.getCreatedAt());
        response.setUpdatedAt(competition.getUpdatedAt());
        
        // Добавляем статистику
        long participantsCount = participantRepository.countByCompetitionId(competition.getId());
        response.setParticipantsCount(participantsCount);
        
        return response;
    }
}
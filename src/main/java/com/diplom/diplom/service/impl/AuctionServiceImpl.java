package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.AuctionResponse;
import com.diplom.diplom.entity.*;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.*;
import com.diplom.diplom.service.AuctionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AuctionServiceImpl implements AuctionService {

    private final AuctionRepository auctionRepository;
    private final UserRepository userRepository;
    private final ShopItemRepository itemRepository;
    private final UserInventoryRepository inventoryRepository;

    private static final int MIN_BID_INCREMENT = 10;
    private static final int DEFAULT_DURATION_HOURS = 24;

    @Override
    public AuctionResponse createAuction(User seller, Long itemId, Integer startPrice, Integer durationHours) {
        if (startPrice == null || startPrice < 1) {
            throw new BusinessException("Стартовая цена должна быть положительной");
        }
        
        if (durationHours == null || durationHours < 1 || durationHours > 168) { // Максимум 7 дней
            durationHours = DEFAULT_DURATION_HOURS;
        }
        
        ShopItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new BusinessException("Предмет не найден"));
        
        // Проверяем наличие предмета в инвентаре
        UserInventory userInventory = inventoryRepository.findByUserIdAndItemId(seller.getId(), item.getId())
            .orElseThrow(() -> new BusinessException("У вас нет этого предмета"));
        
        if (userInventory.getQuantity() < 1) {
            throw new BusinessException("У вас нет этого предмета");
        }
        
        // Создаем аукцион
        Auction auction = new Auction();
        auction.setItemId(itemId);
        auction.setOwnerId(seller.getId());
        auction.setStartPrice(startPrice);
        auction.setCurrentPrice(startPrice);
        auction.setEndTime(LocalDateTime.now().plusHours(durationHours));
        auction.setStatus(Auction.Status.ACTIVE);
        
        auction = auctionRepository.save(auction);
        
        // Удаляем предмет из инвентаря
        userInventory.setQuantity(userInventory.getQuantity() - 1);
        if (userInventory.getQuantity() <= 0) {
            inventoryRepository.delete(userInventory);
        } else {
            inventoryRepository.save(userInventory);
        }
        
        return mapToResponse(auction);
    }

    @Override
    public AuctionResponse placeBid(User bidder, Long auctionId, Integer bidAmount) {
        Auction auction = auctionRepository.findById(auctionId)
            .orElseThrow(() -> new BusinessException("Аукцион не найден"));
        
        if (auction.getStatus() != Auction.Status.ACTIVE) {
            throw new BusinessException("Аукцион завершен или отменен");
        }
        
        if (auction.getOwnerId().equals(bidder.getId())) {
            throw new BusinessException("Вы не можете делать ставки на свой аукцион");
        }
        
        if (bidAmount == null || bidAmount <= auction.getCurrentPrice()) {
            throw new BusinessException("Ставка должна быть выше текущей цены");
        }
        
        // Проверяем минимальное увеличение ставки
        if (bidAmount < auction.getCurrentPrice() + MIN_BID_INCREMENT) {
            throw new BusinessException("Ставка должна быть выше как минимум на " + MIN_BID_INCREMENT);
        }
        
        // Проверяем баланс пользователя
        if (bidder.getCurrency() == null || bidder.getCurrency().getCoins() < bidAmount) {
            throw new BusinessException("Недостаточно монет для ставки");
        }
        
        // Возвращаем предыдущую ставку (если была)
        if (auction.getBidderId() != null) {
            User previousBidder = userRepository.findById(auction.getBidderId())
                .orElseThrow(() -> new BusinessException("Предыдущий участник не найден"));
            previousBidder.getCurrency().setCoins(previousBidder.getCurrency().getCoins() + auction.getCurrentPrice());
            userRepository.save(previousBidder);
        }
        
        // Обновляем аукцион
        auction.setBidderId(bidder.getId());
        auction.setCurrentPrice(bidAmount);
        auctionRepository.save(auction);
        
        // Снимаем деньги
        bidder.getCurrency().setCoins(bidder.getCurrency().getCoins() - bidAmount);
        userRepository.save(bidder);
        
        return mapToResponse(auction);
    }

    @Override
    public AuctionResponse closeAuction(Long auctionId) {
        Auction auction = auctionRepository.findById(auctionId)
            .orElseThrow(() -> new BusinessException("Аукцион не найден"));
        
        if (auction.getStatus() != Auction.Status.ACTIVE) {
            throw new BusinessException("Аукцион уже завершен");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (auction.getEndTime().isAfter(now)) {
            throw new BusinessException("Аукцион еще не завершен");
        }
        
        auction.setStatus(Auction.Status.ENDED);
        auctionRepository.save(auction);
        
        // Если есть победитель
        if (auction.getBidderId() != null) {
            User winner = userRepository.findById(auction.getBidderId())
                .orElseThrow(() -> new BusinessException("Победитель не найден"));
            User seller = userRepository.findById(auction.getOwnerId())
                .orElseThrow(() -> new BusinessException("Продавец не найден"));
            
            ShopItem item = itemRepository.findById(auction.getItemId())
                .orElseThrow(() -> new BusinessException("Предмет не найден"));
            
            // Добавляем предмет победителю
            UserInventory winnerInventory = inventoryRepository.findByUserIdAndItemId(winner.getId(), item.getId())
                .orElse(new UserInventory());
            winnerInventory.setUser(winner);
            winnerInventory.setItem(item);
            winnerInventory.setQuantity(winnerInventory.getQuantity() + 1);
            inventoryRepository.save(winnerInventory);
            
            // Передаем деньги продавцу
            seller.getCurrency().setCoins(seller.getCurrency().getCoins() + auction.getCurrentPrice());
            userRepository.save(seller);
        }
        
        return mapToResponse(auction);
    }

    @Override
    public List<AuctionResponse> getActiveAuctions(Integer page, Integer size) {
        if (page == null) page = 0;
        if (size == null) size = 20;
        
        LocalDateTime now = LocalDateTime.now();
        List<Auction> auctions = auctionRepository.findByStatusAndEndTimeBefore(Auction.Status.ACTIVE, now);
        
        // Простая пагинация
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, auctions.size());
        
        if (fromIndex > auctions.size()) {
            return List.of();
        }
        
        return auctions.subList(fromIndex, toIndex).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<AuctionResponse> getUserAuctions(User user, String type) {
        List<Auction> auctions;
        
        switch (type.toLowerCase()) {
            case "own":
                auctions = auctionRepository.findByOwnerIdAndStatus(user.getId(), Auction.Status.ACTIVE);
                break;
            case "bids":
                auctions = auctionRepository.findUserBids(user.getId(), Auction.Status.ACTIVE);
                break;
            default:
                throw new BusinessException("Неверный тип аукционов");
        }
        
        return auctions.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<AuctionResponse> searchAuctions(String itemName, Integer minPrice, Integer maxPrice) {
        // Для простоты ищем по названию предмета
        List<Auction> auctions = auctionRepository.findAuctionsByPriceRange(Auction.Status.ACTIVE, minPrice, maxPrice);
        
        if (itemName != null && !itemName.isEmpty()) {
            // Нужно будет добавить поиск по названию предмета через JOIN
            // Пока возвращаем все найденные по цене
        }
        
        return auctions.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    private AuctionResponse mapToResponse(Auction auction) {
        AuctionResponse response = new AuctionResponse();
        response.setId(auction.getId());
        response.setItemId(auction.getItemId());
        response.setOwnerId(auction.getOwnerId());
        
        User owner = userRepository.findById(auction.getOwnerId())
            .orElseThrow(() -> new BusinessException("Владелец не найден"));
        response.setOwnerUsername(owner.getUsername());
        
        response.setStartPrice(auction.getStartPrice());
        response.setCurrentPrice(auction.getCurrentPrice());
        
        if (auction.getBidderId() != null) {
            response.setBidderId(auction.getBidderId());
            User bidder = userRepository.findById(auction.getBidderId())
                .orElseThrow(() -> new BusinessException("Участник не найден"));
            response.setBidderUsername(bidder.getUsername());
        }
        
        response.setEndTime(auction.getEndTime());
        response.setStatus(auction.getStatus().name());
        response.setCreatedAt(auction.getCreatedAt());
        
        // Оставшееся время в часах
        LocalDateTime now = LocalDateTime.now();
        if (auction.getEndTime().isAfter(now)) {
            long hoursLeft = ChronoUnit.HOURS.between(now, auction.getEndTime());
            response.setTimeLeftHours((int) hoursLeft);
        } else {
            response.setTimeLeftHours(0);
        }
        
        return response;
    }
}
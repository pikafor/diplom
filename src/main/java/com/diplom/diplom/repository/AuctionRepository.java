package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Auction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionRepository extends JpaRepository<Auction, Long> {
    
    List<Auction> findByOwnerIdAndStatus(Long ownerId, Auction.Status status);
    
    List<Auction> findByStatusAndEndTimeBefore(Auction.Status status, LocalDateTime time);
    
    @Query("SELECT a FROM Auction a WHERE a.status = :status AND (:itemId IS NULL OR a.itemId = :itemId) ORDER BY a.currentPrice ASC")
    List<Auction> findActiveAuctions(@Param("status") Auction.Status status, @Param("itemId") Long itemId);
    
    @Query("SELECT a FROM Auction a WHERE a.status = :status AND a.currentPrice >= :minPrice AND (:maxPrice IS NULL OR a.currentPrice <= :maxPrice) ORDER BY a.currentPrice ASC")
    List<Auction> findAuctionsByPriceRange(@Param("status") Auction.Status status, @Param("minPrice") Integer minPrice, @Param("maxPrice") Integer maxPrice);
    
    @Query("SELECT a FROM Auction a WHERE a.bidderId = :userId AND a.status = :status")
    List<Auction> findUserBids(@Param("userId") Long userId, @Param("status") Auction.Status status);
}
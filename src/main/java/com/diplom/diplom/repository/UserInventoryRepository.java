package com.diplom.diplom.repository;

import com.diplom.diplom.entity.ShopItem;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserInventoryRepository extends JpaRepository<UserInventory, Long> {

    List<UserInventory> findByUser(User user);

    boolean existsByUserAndItem(User user, ShopItem item);

    @Query("SELECT COUNT(ui) > 0 FROM UserInventory ui WHERE ui.user = :user AND ui.item.code = :itemCode")
    boolean existsByUserAndItemCode(@Param("user") User user, @Param("itemCode") String itemCode);

    @Query("SELECT ui FROM UserInventory ui WHERE ui.user = :user AND ui.item.code = :itemCode")
    Optional<UserInventory> findByUserAndItemCode(@Param("user") User user, @Param("itemCode") String itemCode);
    
    @Query("SELECT ui FROM UserInventory ui WHERE ui.user.id = :userId AND ui.item.id = :itemId")
    Optional<UserInventory> findByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);
}
package com.diplom.diplom.repository;

import com.diplom.diplom.entity.ShopItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShopItemRepository extends JpaRepository<ShopItem, Long> {
    Optional<ShopItem> findByCode(String code);
    List<ShopItem> findByItemType(ShopItem.ItemType itemType);
}
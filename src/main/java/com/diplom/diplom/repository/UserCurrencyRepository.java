package com.diplom.diplom.repository;

import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserCurrency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserCurrencyRepository extends JpaRepository<UserCurrency, Long> {
    Optional<UserCurrency> findByUser(User user);
}
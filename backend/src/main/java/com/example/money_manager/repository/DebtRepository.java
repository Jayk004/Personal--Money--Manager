package com.example.money_manager.repository;

import com.example.money_manager.entity.Debt;
import com.example.money_manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DebtRepository extends JpaRepository<Debt, Long> {
    List<Debt> findByUserOrderByCreatedAtDesc(User user);
    void deleteByUser(User user);
}

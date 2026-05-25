package com.example.money_manager.repository;

import com.example.money_manager.entity.Ledger;
import com.example.money_manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LedgerRepository extends JpaRepository<Ledger, Long> {
    List<Ledger> findByUserOrderByCreatedAtDesc(User user);
    void deleteByUser(User user);
}

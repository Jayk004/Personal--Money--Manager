package com.example.money_manager.repository;

import com.example.money_manager.entity.Ledger;
import com.example.money_manager.entity.Transaction;
import com.example.money_manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByDateDesc(User user);
    List<Transaction> findByLedgerOrderByDateDesc(Ledger ledger);
    void deleteByUser(User user);
}

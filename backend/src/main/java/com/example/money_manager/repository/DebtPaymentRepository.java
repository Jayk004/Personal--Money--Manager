package com.example.money_manager.repository;

import com.example.money_manager.entity.Debt;
import com.example.money_manager.entity.DebtPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DebtPaymentRepository extends JpaRepository<DebtPayment, Long> {
    List<DebtPayment> findByDebtOrderByDateDesc(Debt debt);
}

package com.example.money_manager.service;

import com.example.money_manager.dto.DebtDTO;
import com.example.money_manager.dto.DebtPaymentDTO;
import com.example.money_manager.entity.Debt;
import com.example.money_manager.entity.Debt.DebtDirection;
import com.example.money_manager.entity.DebtPayment;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.DebtPaymentRepository;
import com.example.money_manager.repository.DebtRepository;
import com.example.money_manager.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DebtService {
    private final DebtRepository debtRepository;
    private final DebtPaymentRepository debtPaymentRepository;
    private final UserRepository userRepository;

    public DebtService(DebtRepository debtRepository, DebtPaymentRepository debtPaymentRepository, UserRepository userRepository) {
        this.debtRepository = debtRepository;
        this.debtPaymentRepository = debtPaymentRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow();
    }

    @Transactional(readOnly = true)
    public List<DebtDTO> getAllDebts() {
        return debtRepository.findByUserOrderByCreatedAtDesc(getCurrentUser())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DebtDTO createDebt(DebtDTO dto) {
        User user = getCurrentUser();
        DebtDirection direction = dto.getDirection() != null ? dto.getDirection() : DebtDirection.BORROWED;
        Debt debt = Debt.builder()
                .lenderName(dto.getLenderName())
                .relationshipType(dto.getRelationshipType())
                .direction(direction)
                .description(dto.getDescription())
                .originalAmount(dto.getOriginalAmount())
                .createdAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDateTime.now())
                .user(user)
                .build();
        return convertToDTO(debtRepository.save(debt));
    }

    public DebtDTO updateDebt(Long id, DebtDTO dto) {
        Debt debt = debtRepository.findById(id).orElseThrow();
        if (!debt.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        if (dto.getLenderName() != null) {
            debt.setLenderName(dto.getLenderName());
        }
        if (dto.getRelationshipType() != null) {
            debt.setRelationshipType(dto.getRelationshipType());
        }
        if (dto.getDirection() != null) {
            debt.setDirection(dto.getDirection());
        }
        if (dto.getDescription() != null) {
            debt.setDescription(dto.getDescription());
        }
        if (dto.getOriginalAmount() != null) {
            debt.setOriginalAmount(dto.getOriginalAmount());
        }
        if (dto.getCreatedAt() != null) {
            debt.setCreatedAt(dto.getCreatedAt());
        }
        return convertToDTO(debtRepository.save(debt));
    }

    public void deleteDebt(Long id) {
        Debt debt = debtRepository.findById(id).orElseThrow();
        if (!debt.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        debtRepository.delete(debt);
    }

    @Transactional(readOnly = true)
    public List<DebtPaymentDTO> getPayments(Long debtId) {
        Debt debt = debtRepository.findById(debtId).orElseThrow();
        if (!debt.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        return debtPaymentRepository.findByDebtOrderByDateDesc(debt)
                .stream()
                .map(this::convertPaymentToDTO)
                .collect(Collectors.toList());
    }

    public DebtPaymentDTO addPayment(Long debtId, DebtPaymentDTO dto) {
        Debt debt = debtRepository.findById(debtId).orElseThrow();
        if (!debt.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }

        DebtPayment payment = DebtPayment.builder()
                .amount(dto.getAmount())
                .date(dto.getDate() != null ? dto.getDate() : LocalDateTime.now())
                .note(dto.getNote())
                .debt(debt)
                .build();
        return convertPaymentToDTO(debtPaymentRepository.save(payment));
    }

    public DebtPaymentDTO updatePayment(Long paymentId, DebtPaymentDTO dto) {
        DebtPayment payment = debtPaymentRepository.findById(paymentId).orElseThrow();
        if (!payment.getDebt().getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        if (dto.getAmount() != null) {
            payment.setAmount(dto.getAmount());
        }
        if (dto.getDate() != null) {
            payment.setDate(dto.getDate());
        }
        if (dto.getNote() != null) {
            payment.setNote(dto.getNote());
        }
        return convertPaymentToDTO(debtPaymentRepository.save(payment));
    }

    public void deletePayment(Long paymentId) {
        DebtPayment payment = debtPaymentRepository.findById(paymentId).orElseThrow();
        if (!payment.getDebt().getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        debtPaymentRepository.delete(payment);
    }

    private DebtDTO convertToDTO(Debt debt) {
        BigDecimal totalPaid = debt.getPayments().stream()
                .map(DebtPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = debt.getOriginalAmount().subtract(totalPaid);
        DebtDirection direction = debt.getDirection() != null ? debt.getDirection() : DebtDirection.BORROWED;
        return DebtDTO.builder()
                .id(debt.getId())
                .lenderName(debt.getLenderName())
                .relationshipType(debt.getRelationshipType())
                .direction(direction)
                .description(debt.getDescription())
                .originalAmount(debt.getOriginalAmount())
                .createdAt(debt.getCreatedAt())
                .totalPaid(totalPaid)
                .remainingAmount(remaining)
                .build();
    }

    private DebtPaymentDTO convertPaymentToDTO(DebtPayment payment) {
        return DebtPaymentDTO.builder()
                .id(payment.getId())
                .debtId(payment.getDebt().getId())
                .amount(payment.getAmount())
                .date(payment.getDate())
                .note(payment.getNote())
                .build();
    }
}

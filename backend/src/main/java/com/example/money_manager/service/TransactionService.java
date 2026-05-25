package com.example.money_manager.service;

import com.example.money_manager.dto.TransactionDTO;
import com.example.money_manager.entity.Category;
import com.example.money_manager.entity.Ledger;
import com.example.money_manager.entity.Transaction;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.CategoryRepository;
import com.example.money_manager.repository.LedgerRepository;
import com.example.money_manager.repository.TransactionRepository;
import com.example.money_manager.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final LedgerRepository ledgerRepository;

    public TransactionService(TransactionRepository transactionRepository, CategoryRepository categoryRepository, UserRepository userRepository, LedgerRepository ledgerRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.ledgerRepository = ledgerRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow();
    }

    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findByUserOrderByDateDesc(getCurrentUser())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TransactionDTO> getTransactionsByLedger(Long ledgerId) {
        Ledger ledger = ledgerRepository.findById(ledgerId).orElseThrow();
        if (!ledger.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        return transactionRepository.findByLedgerOrderByDateDesc(ledger)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TransactionDTO createTransaction(TransactionDTO dto) {
        User user = getCurrentUser();
        Category category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }

        Ledger ledger = ledgerRepository.findById(dto.getLedgerId()).orElseThrow();
        if (!ledger.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }

        Transaction transaction = Transaction.builder()
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .date(dto.getDate() != null ? dto.getDate() : java.time.LocalDateTime.now())
                .type(dto.getType())
                .category(category)
                .user(user)
                .ledger(ledger)
                .build();

        return convertToDTO(transactionRepository.save(transaction));
    }

    public void deleteTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id).orElseThrow();
        if (!transaction.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        transactionRepository.delete(transaction);
    }

    private TransactionDTO convertToDTO(Transaction t) {
        return TransactionDTO.builder()
                .id(t.getId())
                .description(t.getDescription())
                .amount(t.getAmount())
                .date(t.getDate())
                .type(t.getType())
                .categoryId(t.getCategory() != null ? t.getCategory().getId() : null)
                .categoryName(t.getCategory() != null ? t.getCategory().getName() : "Uncategorized")
                .ledgerId(t.getLedger().getId())
                .build();
    }
}

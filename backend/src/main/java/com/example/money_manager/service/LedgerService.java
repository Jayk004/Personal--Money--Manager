package com.example.money_manager.service;

import com.example.money_manager.dto.LedgerDTO;
import com.example.money_manager.entity.Ledger;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.LedgerRepository;
import com.example.money_manager.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LedgerService {
    private final LedgerRepository ledgerRepository;
    private final UserRepository userRepository;

    public LedgerService(LedgerRepository ledgerRepository, UserRepository userRepository) {
        this.ledgerRepository = ledgerRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow();
    }

    public List<LedgerDTO> getAllLedgers() {
        User user = getCurrentUser();
        List<Ledger> ledgers = ledgerRepository.findByUserOrderByCreatedAtDesc(user);
        
        if (user != null) {
            boolean hasGeneral = false;
            for (Ledger l : ledgers) {
                String lname = l.getName().trim().toLowerCase();
                if (lname.equals("general transaction")) {
                    hasGeneral = true;
                    break;
                }
                // Migration logic for old/typo names
                if (lname.equals("general transactions") || lname.equals("general trasaction") || lname.equals("general trasactions")) {
                    l.setName("General Transaction");
                    ledgerRepository.save(l);
                    hasGeneral = true;
                }
            }

            if (!hasGeneral) {
                Ledger defaultLedger = Ledger.builder()
                        .name("General Transaction")
                        .description("Default ledger for all your transactions")
                        .createdAt(LocalDateTime.now())
                        .user(user)
                        .build();
                ledgerRepository.save(defaultLedger);
                ledgers = ledgerRepository.findByUserOrderByCreatedAtDesc(user);
            }
        }
        
        return ledgers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public LedgerDTO createLedger(LedgerDTO dto) {
        User user = getCurrentUser();
        Ledger ledger = Ledger.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();
        return convertToDTO(ledgerRepository.save(ledger));
    }

    public LedgerDTO updateLedger(Long id, LedgerDTO dto) {
        Ledger ledger = ledgerRepository.findById(id).orElseThrow();
        if (!ledger.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        ledger.setName(dto.getName());
        ledger.setDescription(dto.getDescription());
        return convertToDTO(ledgerRepository.save(ledger));
    }

    public void deleteLedger(Long id) {
        Ledger ledger = ledgerRepository.findById(id).orElseThrow();
        if (!ledger.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        ledgerRepository.delete(ledger);
    }

    public LedgerDTO getLedgerById(Long id) {
        Ledger ledger = ledgerRepository.findById(id).orElseThrow();
        if (!ledger.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Unauthorized");
        }
        return convertToDTO(ledger);
    }

    private LedgerDTO convertToDTO(Ledger l) {
        return LedgerDTO.builder()
                .id(l.getId())
                .name(l.getName())
                .description(l.getDescription())
                .createdAt(l.getCreatedAt())
                .build();
    }
}

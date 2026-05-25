package com.example.money_manager.service;

import com.example.money_manager.dto.UserDTO;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.CategoryRepository;
import com.example.money_manager.repository.LedgerRepository;
import com.example.money_manager.repository.TransactionRepository;
import com.example.money_manager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    private final UserRepository repository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final LedgerRepository ledgerRepository;

    public UserService(UserRepository repository, TransactionRepository transactionRepository, CategoryRepository categoryRepository, LedgerRepository ledgerRepository) {
        this.repository = repository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.ledgerRepository = ledgerRepository;
    }

    public List<UserDTO> getAllUsers() {
        return repository.findAll().stream()
                .map(user -> new UserDTO(
                        user.getId(),
                        user.getEmail(),
                        user.getFullName(),
                        user.getRole(),
                        user.getProfilePicture(),
                        user.isEnabled()
                ))
                .collect(Collectors.toList());
    }

    public void deleteUser(Long id) {
        var user = repository.findById(id).orElseThrow();
        transactionRepository.deleteByUser(user);
        categoryRepository.deleteByUser(user);
        ledgerRepository.deleteByUser(user);
        repository.delete(user);
    }

    public UserDTO toggleUserStatus(Long id) {
        var user = repository.findById(id).orElseThrow();
        user.setEnabled(!user.isEnabled());
        var saved = repository.save(user);
        return new UserDTO(
                saved.getId(),
                saved.getEmail(),
                saved.getFullName(),
                saved.getRole(),
                saved.getProfilePicture(),
                saved.isEnabled()
        );
    }
}

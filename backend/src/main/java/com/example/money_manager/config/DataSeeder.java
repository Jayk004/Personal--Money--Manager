package com.example.money_manager.config;

import com.example.money_manager.entity.Category;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.CategoryRepository;
import com.example.money_manager.repository.DebtRepository;
import com.example.money_manager.repository.LedgerRepository;
import com.example.money_manager.repository.TransactionRepository;
import com.example.money_manager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Arrays;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initDatabase(
            CategoryRepository categoryRepo,
            UserRepository userRepo,
            TransactionRepository transactionRepo,
            LedgerRepository ledgerRepo,
            DebtRepository debtRepo,
            PasswordEncoder passwordEncoder,
            PlatformTransactionManager transactionManager
    ) {
        return args -> {
            if (categoryRepo.count() == 0) {
                List<Category> defaultCategories = Arrays.asList(
                    new Category(null, "Salary", "salary", "#28a745", null),
                    new Category(null, "Food", "food", "#ffc107", null),
                    new Category(null, "Rent", "rent", "#17a2b8", null),
                    new Category(null, "Shopping", "shopping", "#e83e8c", null),
                    new Category(null, "Transport", "transport", "#6f42c1", null),
                    new Category(null, "Entertainment", "entertainment", "#fd7e14", null),
                    new Category(null, "Groceries", "groceries", "#20c997", null),
                    new Category(null, "Health", "health", "#dc3545", null),
                    new Category(null, "Bills", "bills", "#6c757d", null),
                    new Category(null, "Others", "others", "#343a40", null)
                );
                categoryRepo.saveAll(defaultCategories);
                System.out.println("Default categories seeded!");
            }

            User admin = userRepo.findByEmail("admin@money.com").orElseGet(() -> {
                User created = User.builder()
                        .fullName("Admin")
                        .email("admin@money.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role("ADMIN")
                        .enabled(true)
                        .build();
                userRepo.save(created);
                System.out.println("Admin user seeded!");
                return created;
            });

            boolean adminChanged = false;
            if (!"ADMIN".equals(admin.getRole())) {
                admin.setRole("ADMIN");
                adminChanged = true;
            }
            if (!admin.isEnabled()) {
                admin.setEnabled(true);
                adminChanged = true;
            }
            if (adminChanged) {
                userRepo.save(admin);
            }

            TransactionTemplate tx = new TransactionTemplate(transactionManager);
            tx.executeWithoutResult(status -> {
                userRepo.findAll().forEach(u -> {
                    if (!u.getEmail().equalsIgnoreCase(admin.getEmail())) {
                        transactionRepo.deleteByUser(u);
                        categoryRepo.deleteByUser(u);
                        ledgerRepo.deleteByUser(u);
                        debtRepo.deleteByUser(u);
                        userRepo.delete(u);
                    }
                });
            });
        };
    }
}

package com.example.money_manager.service;

import com.example.money_manager.dto.AuthenticationRequest;
import com.example.money_manager.dto.AuthenticationResponse;
import com.example.money_manager.dto.RegisterRequest;
import com.example.money_manager.entity.Category;
import com.example.money_manager.entity.Ledger;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.CategoryRepository;
import com.example.money_manager.repository.LedgerRepository;
import com.example.money_manager.repository.UserRepository;
import com.example.money_manager.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthenticationService {
    private final UserRepository repository;
    private final LedgerRepository ledgerRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(UserRepository repository, LedgerRepository ledgerRepository, CategoryRepository categoryRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.repository = repository;
        this.ledgerRepository = ledgerRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthenticationResponse register(RegisterRequest request) {
        if (repository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();
        
        User savedUser = repository.save(user);

        // Create default "General Transaction" ledger
        Ledger defaultLedger = Ledger.builder()
                .name("General Transaction")
                .description("Default ledger for all your transactions")
                .createdAt(LocalDateTime.now())
                .user(savedUser)
                .build();
        ledgerRepository.save(defaultLedger);

        // Seed default categories for new user
        seedDefaultCategories(savedUser);
        
        org.springframework.security.core.userdetails.User userDetails = new org.springframework.security.core.userdetails.User(
                savedUser.getEmail(), 
                savedUser.getPassword(), 
                savedUser.isEnabled(),
                true, true, true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + savedUser.getRole()))
        );
        
        String jwtToken = jwtService.generateToken(userDetails);
        
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .fullName(savedUser.getFullName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        User user = repository.findByEmail(request.getEmail())
                .orElseThrow();

        // Check if user has any ledgers, if not create default
        List<Ledger> ledgers = ledgerRepository.findByUserOrderByCreatedAtDesc(user);
        if (ledgers.isEmpty()) {
            Ledger defaultLedger = Ledger.builder()
                    .name("General Transaction")
                    .description("Default ledger for all your transactions")
                    .createdAt(LocalDateTime.now())
                    .user(user)
                    .build();
            ledgerRepository.save(defaultLedger);
        } else {
            // Rename old plural name if exists
            for (Ledger l : ledgers) {
                String lname = l.getName().trim().toLowerCase();
                if (lname.equals("general transactions") || lname.equals("general trasaction") || lname.equals("general trasactions")) {
                    l.setName("General Transaction");
                    ledgerRepository.save(l);
                }
            }
        }

        // Also check categories for existing users
        if (categoryRepository.findByUserOrUserIsNull(user).isEmpty()) {
            seedDefaultCategories(user);
        }
        
        org.springframework.security.core.userdetails.User userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(), 
                user.getPassword(), 
                user.isEnabled(),
                true, true, true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );
        
        String jwtToken = jwtService.generateToken(userDetails);
        
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    private void seedDefaultCategories(User user) {
        String[][] defaults = {
            {"Food", "restaurant", "#FF6384"},
            {"Transport", "directions_car", "#36A2EB"},
            {"Rent", "home", "#FFCE56"},
            {"Shopping", "shopping_cart", "#4BC0C0"},
            {"Groceries", "local_grocery_store", "#9966FF"},
            {"Entertainment", "movie", "#FF9F40"},
            {"Salary", "money", "#28a745"},
            {"Freelance", "work", "#17a2b8"},
            {"Gift", "redeem", "#e83e8c"},
            {"Other", "account_balance_wallet", "#6c757d"}
        };

        for (String[] cat : defaults) {
            categoryRepository.save(Category.builder()
                    .name(cat[0])
                    .icon(cat[1])
                    .color(cat[2])
                    .user(user)
                    .build());
        }
    }
}

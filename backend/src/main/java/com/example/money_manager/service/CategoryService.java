package com.example.money_manager.service;

import com.example.money_manager.dto.CategoryDTO;
import com.example.money_manager.entity.Category;
import com.example.money_manager.entity.User;
import com.example.money_manager.repository.CategoryRepository;
import com.example.money_manager.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElse(null);
    }

    public List<CategoryDTO> getAllCategories() {
        User user = getCurrentUser();
        List<Category> categories = categoryRepository.findByUserOrUserIsNull(user);
        
        if (categories.isEmpty() && user != null) {
            seedDefaultCategories(user);
            categories = categoryRepository.findByUserOrUserIsNull(user);
        }
        
        return categories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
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

    public CategoryDTO createCategory(CategoryDTO dto) {
        User user = getCurrentUser();
        Category category = Category.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .color(dto.getColor())
                .user(user)
                .build();
        return convertToDTO(categoryRepository.save(category));
    }

    private CategoryDTO convertToDTO(Category c) {
        return CategoryDTO.builder()
                .id(c.getId())
                .name(c.getName())
                .icon(c.getIcon())
                .color(c.getColor())
                .build();
    }
}

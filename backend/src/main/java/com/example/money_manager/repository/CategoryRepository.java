package com.example.money_manager.repository;

import com.example.money_manager.entity.Category;
import com.example.money_manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserOrUserIsNull(User user);
    void deleteByUser(User user);
}

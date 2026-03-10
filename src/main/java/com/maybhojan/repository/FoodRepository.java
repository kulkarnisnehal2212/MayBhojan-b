package com.maybhojan.repository;

import com.maybhojan.model.Food;
import com.maybhojan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByProvider(User provider);

    List<Food> findByIsAvailableTrue();
}

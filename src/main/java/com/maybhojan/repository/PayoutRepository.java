package com.maybhojan.repository;

import com.maybhojan.model.Payout;
import com.maybhojan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayoutRepository extends JpaRepository<Payout, Long> {

    List<Payout> findByUser(User user);
}
package com.tadkatrends.demo.repository;

import com.tadkatrends.demo.model.UserCookedHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserCookedHistoryRepository extends JpaRepository<UserCookedHistory, Long> {
    List<UserCookedHistory> findByUserId(Long userId);
}

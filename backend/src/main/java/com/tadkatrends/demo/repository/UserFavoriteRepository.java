package com.tadkatrends.demo.repository;

import com.tadkatrends.demo.model.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {
    List<UserFavorite> findByUserId(Long userId);
}

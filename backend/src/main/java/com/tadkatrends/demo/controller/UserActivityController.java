package com.tadkatrends.demo.controller;

import com.tadkatrends.demo.model.UserCookedHistory;
import com.tadkatrends.demo.model.UserFavorite;
import com.tadkatrends.demo.repository.UserCookedHistoryRepository;
import com.tadkatrends.demo.repository.UserFavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity")
@CrossOrigin(origins = "*")
public class UserActivityController {

    @Autowired
    private UserFavoriteRepository favoriteRepository;

    @Autowired
    private UserCookedHistoryRepository historyRepository;

    @GetMapping("/favorites/{userId}")
    public List<UserFavorite> getFavorites(@PathVariable Long userId) {
        return favoriteRepository.findByUserId(userId);
    }

    @PostMapping("/favorites/toggle")
    public Map<String, Object> toggleFavorite(@RequestBody Map<String, Long> body) {
        Long userId = body.getOrDefault("userId", 1L);
        Long recipeId = body.get("recipeId");

        List<UserFavorite> existing = favoriteRepository.findByUserId(userId).stream()
                .filter(f -> f.getRecipeId().equals(recipeId))
                .toList();

        if (!existing.isEmpty()) {
            favoriteRepository.deleteAll(existing);
            return Map.of("status", "removed", "recipeId", recipeId);
        } else {
            UserFavorite fav = new UserFavorite();
            fav.setUserId(userId);
            fav.setRecipeId(recipeId);
            favoriteRepository.save(fav);
            return Map.of("status", "added", "recipeId", recipeId);
        }
    }

    @GetMapping("/history/{userId}")
    public List<UserCookedHistory> getHistory(@PathVariable Long userId) {
        return historyRepository.findByUserId(userId);
    }

    @PostMapping("/history")
    public UserCookedHistory addHistory(@RequestBody UserCookedHistory history) {
        if (history.getUserId() == null)
            history.setUserId(1L);
        return historyRepository.save(history);
    }
}

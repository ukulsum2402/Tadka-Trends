package com.tadkatrends.demo.controller;

import com.tadkatrends.demo.model.Recipe;
import com.tadkatrends.demo.model.User;
import com.tadkatrends.demo.model.UserCookedHistory;
import com.tadkatrends.demo.repository.RecipeRepository;
import com.tadkatrends.demo.repository.UserCookedHistoryRepository;
import com.tadkatrends.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserCookedHistoryRepository historyRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/register")
    public User registerUser(@RequestBody User user) {
        return userRepository.findByEmail(user.getEmail())
                .map(existing -> {
                    existing.setName(user.getName());
                    existing.setDietaryPreference(user.getDietaryPreference());
                    return userRepository.save(existing);
                })
                .orElseGet(() -> userRepository.save(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        return userRepository.findByEmail(email)
                .filter(u -> u.getPassword().equals(password))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(401).body(Map.of("message", "Invalid email or password")));
    }

    @GetMapping("/{id}/taste-profile")
    public Map<String, Object> getTasteProfile(@PathVariable String id) {
        Long uid = 1L;
        try {
            uid = Long.parseLong(id);
        } catch (NumberFormatException ignored) {
        }

        List<UserCookedHistory> history = historyRepository.findByUserId(uid);
        Map<Long, Recipe> recipeMap = new HashMap<>();
        recipeRepository.findAll().forEach(r -> recipeMap.put(r.getId(), r));

        List<Map<String, Object>> cookedEntries = new ArrayList<>();
        int indianCount = 0;
        int genZCount = 0;
        int vegCount = 0;
        int spiceSum = 0;
        Map<String, Integer> heroCounts = new HashMap<>();

        for (UserCookedHistory entry : history) {
            Recipe r = recipeMap.get(entry.getRecipeId());
            if (r == null)
                continue;

            Map<String, Object> item = new HashMap<>();
            item.put("id", entry.getId());
            item.put("recipeId", r.getId());
            item.put("cookedAt", entry.getCookedAt());
            item.put("recipe", r);
            cookedEntries.add(item);

            if ("Indian Classic".equalsIgnoreCase(r.getCuisineStyle()))
                indianCount++;
            else
                genZCount++;

            if ("Veg".equalsIgnoreCase(r.getDiet()))
                vegCount++;

            String spice = r.getSpiceLevel() != null ? r.getSpiceLevel() : "Medium";
            int weight = switch (spice) {
                case "Sweet / No Spice" -> 15;
                case "Mild" -> 35;
                case "Spicy" -> 95;
                default -> 65;
            };
            spiceSum += weight;

            String hero = r.getHeroIngredient() != null ? r.getHeroIngredient() : "Paneer";
            heroCounts.put(hero, heroCounts.getOrDefault(hero, 0) + 1);
        }

        int totalCooked = cookedEntries.size();
        Map<String, Object> profile = new HashMap<>();

        if (totalCooked == 0) {
            profile.put("totalCooked", 0);
            profile.put("statusLabel", "New Foodie — Cook 1 dish to detect taste");
            profile.put("indianPercent", 50);
            profile.put("genZPercent", 50);
            profile.put("dominantCuisine", "Balanced");
            profile.put("preferredSpice", "Medium");
            profile.put("spiceScore", 55);
            profile.put("vegPercent", 100);
            profile.put("dietPreference", "All");
            profile.put("favoriteHeroIngredient", "Paneer");
            profile.put("heroBreakdown", List.of());
            profile.put("cookedEntries", List.of());
            return profile;
        }

        int indianPercent = (int) Math.round((indianCount * 100.0) / totalCooked);
        int genZPercent = 100 - indianPercent;
        int vegPercent = (int) Math.round((vegCount * 100.0) / totalCooked);
        int spiceScore = (int) Math.round(spiceSum / (double) totalCooked);

        String preferredSpice = spiceScore < 30 ? "Mild / Sweet"
                : spiceScore < 50 ? "Mild"
                        : spiceScore < 75 ? "Medium" : "Spicy";

        String dominantCuisine = indianPercent >= 65 ? "Indian Classic"
                : genZPercent >= 65 ? "Gen-Z / Continental" : "Balanced Fusion";

        List<Map<String, Object>> heroBreakdown = new ArrayList<>();
        heroCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .forEach(e -> {
                    Map<String, Object> hb = new HashMap<>();
                    hb.put("ingredient", e.getKey());
                    hb.put("count", e.getValue());
                    hb.put("percent", (int) Math.round((e.getValue() * 100.0) / totalCooked));
                    heroBreakdown.add(hb);
                });

        String favoriteHero = heroBreakdown.isEmpty() ? "Paneer" : (String) heroBreakdown.get(0).get("ingredient");

        String persona = "Balanced Tadka & Trends";
        if ("Indian Classic".equals(dominantCuisine) && spiceScore >= 70)
            persona = "Spice-Loving Desi Foodie";
        else if ("Indian Classic".equals(dominantCuisine))
            persona = "Traditional Family Tadka";
        else if ("Gen-Z / Continental".equals(dominantCuisine) && spiceScore >= 70)
            persona = "Fiery Gen-Z Trendsetter";
        else if ("Gen-Z / Continental".equals(dominantCuisine))
            persona = "Modern Cafe Explorer";
        else if (spiceScore >= 75)
            persona = "Heat-Seeking Fusion Cook";

        String statusLabel = persona + " · " + totalCooked + (totalCooked == 1 ? " dish" : " dishes") + " cooked";

        profile.put("totalCooked", totalCooked);
        profile.put("statusLabel", statusLabel);
        profile.put("indianPercent", indianPercent);
        profile.put("genZPercent", genZPercent);
        profile.put("dominantCuisine", dominantCuisine);
        profile.put("preferredSpice", preferredSpice);
        profile.put("spiceScore", spiceScore);
        profile.put("vegPercent", vegPercent);
        profile.put("dietPreference", vegPercent == 100 ? "Veg" : "All");
        profile.put("favoriteHeroIngredient", favoriteHero);
        profile.put("heroBreakdown", heroBreakdown);
        profile.put("cookedEntries", cookedEntries);
        return profile;
    }
}

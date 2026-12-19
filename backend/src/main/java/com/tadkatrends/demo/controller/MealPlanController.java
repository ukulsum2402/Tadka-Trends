package com.tadkatrends.demo.controller;

import com.tadkatrends.demo.model.MealPlan;
import com.tadkatrends.demo.repository.MealPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meal-plans")
@CrossOrigin(origins = "*")
public class MealPlanController {

    @Autowired
    private MealPlanRepository mealPlanRepository;

    @GetMapping("/user/{userId}")
    public List<MealPlan> getUserMealPlans(@PathVariable Long userId) {
        return mealPlanRepository.findByUserId(userId);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> saveMealPlan(@RequestBody Map<String, Object> payload) {
        try {
            Long uid = 1L;
            if (payload.get("userId") != null) {
                try {
                    uid = Long.parseLong(String.valueOf(payload.get("userId")));
                } catch (NumberFormatException ignored) {
                }
            }

            List<MealPlan> existing = mealPlanRepository.findByUserId(uid);
            if (!existing.isEmpty()) {
                mealPlanRepository.deleteAllInBatch(existing);
            }

            List<MealPlan> toSave = new ArrayList<>();
            Object rawPlan = payload.get("mealPlan");
            if (rawPlan instanceof Map<?, ?> mealPlan) {
                Object rawDaily = mealPlan.get("daily");
                if (rawDaily instanceof Map<?, ?> daily) {
                    for (Map.Entry<?, ?> entry : daily.entrySet()) {
                        Long recipeId = parseLongSafe(entry.getValue());
                        if (recipeId != null) {
                            MealPlan mp = new MealPlan();
                            mp.setUserId(uid);
                            mp.setRecipeId(recipeId);
                            mp.setMealType("Daily - " + entry.getKey());
                            mp.setPlannedDate(LocalDate.now());
                            toSave.add(mp);
                        }
                    }
                }

                Object rawWeekly = mealPlan.get("weekly");
                if (rawWeekly instanceof Map<?, ?> weekly) {
                    for (Map.Entry<?, ?> dayEntry : weekly.entrySet()) {
                        if (dayEntry.getValue() instanceof Map<?, ?> slots) {
                            for (Map.Entry<?, ?> slot : slots.entrySet()) {
                                Long recipeId = parseLongSafe(slot.getValue());
                                if (recipeId != null) {
                                    MealPlan mp = new MealPlan();
                                    mp.setUserId(uid);
                                    mp.setRecipeId(recipeId);
                                    mp.setMealType(dayEntry.getKey() + " - " + slot.getKey());
                                    mp.setPlannedDate(LocalDate.now());
                                    toSave.add(mp);
                                }
                            }
                        }
                    }
                }
            }

            if (!toSave.isEmpty()) {
                mealPlanRepository.saveAll(toSave);
            }
            return ResponseEntity.ok(payload);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    private Long parseLongSafe(Object val) {
        if (val == null)
            return null;
        String str = String.valueOf(val).trim();
        if (str.isEmpty() || "null".equalsIgnoreCase(str))
            return null;
        try {
            return Long.parseLong(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

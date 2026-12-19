package com.tadkatrends.demo.service;

import com.tadkatrends.demo.model.Recipe;
import com.tadkatrends.demo.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }

    public Optional<Recipe> getRecipeById(Long id) {
        return recipeRepository.findById(id);
    }

    public List<Recipe> searchRecipes(String heroIngredient, String mealTime, String cuisineStyle, String diet,
            Integer maxTime, String q) {
        return recipeRepository.findAll().stream()
                .filter(r -> heroIngredient == null || heroIngredient.isEmpty()
                        || "All".equalsIgnoreCase(heroIngredient)
                        || (r.getHeroIngredient() != null && r.getHeroIngredient().equalsIgnoreCase(heroIngredient)))
                .filter(r -> mealTime == null || mealTime.isEmpty() || "All".equalsIgnoreCase(mealTime)
                        || (r.getMealTime() != null && r.getMealTime().equalsIgnoreCase(mealTime)))
                .filter(r -> cuisineStyle == null || cuisineStyle.isEmpty() || "All".equalsIgnoreCase(cuisineStyle)
                        || (r.getCuisineStyle() != null && r.getCuisineStyle().equalsIgnoreCase(cuisineStyle)))
                .filter(r -> diet == null || diet.isEmpty() || "All".equalsIgnoreCase(diet)
                        || (r.getDiet() != null && r.getDiet().equalsIgnoreCase(diet)))
                .filter(r -> {
                    if (maxTime == null)
                        return true;
                    int prep = r.getPrepTime() != null ? r.getPrepTime() : 15;
                    int cook = r.getCookTime() != null ? r.getCookTime() : 20;
                    return (prep + cook) <= maxTime;
                })
                .filter(r -> {
                    if (q == null || q.trim().isEmpty())
                        return true;
                    String query = q.trim().toLowerCase();
                    boolean inName = r.getName() != null && r.getName().toLowerCase().contains(query);
                    boolean inDesc = r.getDescription() != null && r.getDescription().toLowerCase().contains(query);
                    boolean inHero = r.getHeroIngredient() != null
                            && r.getHeroIngredient().toLowerCase().contains(query);
                    return inName || inDesc || inHero;
                })
                .collect(Collectors.toList());
    }

    public Recipe saveRecipe(Recipe recipe) {
        return recipeRepository.save(recipe);
    }

    public void deleteRecipe(Long id) {
        recipeRepository.deleteById(id);
    }
}

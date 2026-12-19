package com.tadkatrends.demo.controller;

import com.tadkatrends.demo.model.Recipe;
import com.tadkatrends.demo.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "*")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @GetMapping
    public List<Recipe> getAllRecipes() {
        return recipeService.getAllRecipes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        return recipeService.getRecipeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Recipe> searchRecipes(
            @RequestParam(required = false) String heroIngredient,
            @RequestParam(required = false) String mealTime,
            @RequestParam(required = false) String cuisineStyle,
            @RequestParam(required = false) String diet,
            @RequestParam(required = false) Integer maxTime,
            @RequestParam(required = false) String q) {
        return recipeService.searchRecipes(heroIngredient, mealTime, cuisineStyle, diet, maxTime, q);
    }

    @PostMapping
    public Recipe createRecipe(@RequestBody Recipe recipe) {
        return recipeService.saveRecipe(recipe);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(@PathVariable Long id, @RequestBody Recipe updated) {
        return recipeService.getRecipeById(id)
                .map(existing -> {
                    updated.setId(id);
                    return ResponseEntity.ok(recipeService.saveRecipe(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }
}

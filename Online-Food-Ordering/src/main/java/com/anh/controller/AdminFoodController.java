package com.anh.controller;

import com.anh.model.Category;
import com.anh.model.Food;
import com.anh.model.Restaurant;
import com.anh.model.User;
import com.anh.request.CreateFoodRequest;
import com.anh.response.MessageResponse;
import com.anh.service.AdminAuthorizationService;
import com.anh.service.CategoryService;
import com.anh.service.FoodService;
import com.anh.service.RestaurantService;
import com.anh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/food")
public class AdminFoodController {

    @Autowired
    private FoodService foodService;
    @Autowired
    private UserService userService;
    @Autowired
    private RestaurantService restaurantService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private AdminAuthorizationService adminAuthorizationService;

    @PostMapping()
    public ResponseEntity<Food> createFood(
            @RequestBody CreateFoodRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserByJwtToken(jwt);
        Restaurant restaurant = restaurantService.findRestaurantById(req.getRestaurantId());
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(user, restaurant);
        Category category = categoryService.findCategoryById(req.getCategory().getId());

        Food food = foodService.createFood(req, category, restaurant);
        return new ResponseEntity<>(food, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteFood(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws Exception {
        Food existing = foodService.findFoodById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        foodService.deleteFood(id);

        MessageResponse res = new MessageResponse();
        res.setMessage("Food deleted successfully");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Food> updateFoodAvailabilityStatus(
            @PathVariable Long id,
            @RequestHeader("Authorization") String jwt) throws Exception {
        Food existing = foodService.findFoodById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        Food food = foodService.updateAvailibilityStatus(id);
        return new ResponseEntity<>(food, HttpStatus.OK);
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<Food> updateFood(
            @PathVariable Long id,
            @RequestBody CreateFoodRequest req,
            @RequestHeader("Authorization") String jwt) throws Exception {
        Food existing = foodService.findFoodById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        Category category = categoryService.findCategoryById(req.getCategory().getId());
        Food food = foodService.updateFood(id, req, category);
        return new ResponseEntity<>(food, HttpStatus.OK);
    }
}
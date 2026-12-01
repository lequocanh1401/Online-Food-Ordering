package com.anh.controller;

import com.anh.model.IngredientCategory;
import com.anh.model.IngredientsItem;
import com.anh.request.IngredientCategoryRequest;
import com.anh.request.IngredientRequest;
import com.anh.service.AdminAuthorizationService;
import com.anh.service.IngredientsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ingredients")
public class IngredientsController {

    @Autowired
    private IngredientsService ingredientsService;

    @Autowired
    private AdminAuthorizationService adminAuthorizationService;

    @PostMapping("/category")
    public ResponseEntity<IngredientCategory> createIngredientCategory(
            @RequestBody IngredientCategoryRequest req,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, req.getRestaurantId());
        IngredientCategory item = ingredientsService.createIngredientCategory(req.getName(), req.getRestaurantId());
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    @PostMapping()
    public ResponseEntity<IngredientsItem> createIngredientItem(
            @RequestBody IngredientRequest req,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, req.getRestaurantId());
        IngredientsItem item = ingredientsService.createIngredientItem(
                req.getRestaurantId(),
                req.getName(),
                req.getCategoryId(),
                req.getQuantity(),
                req.getUnit(),
                req.getMinThreshold()
        );
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<IngredientsItem> updateIngredientStock(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        IngredientsItem existing = ingredientsService.findIngredientItemById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        IngredientsItem item = ingredientsService.updateStock(id);
        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @PostMapping("/{id}/import")
    public ResponseEntity<IngredientsItem> importIngredientStock(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> req,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        IngredientsItem existing = ingredientsService.findIngredientItemById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        Double additionalQuantity = req.get("additionalQuantity") != null
                ? Double.valueOf(req.get("additionalQuantity").toString())
                : 0.0;
        String note = req.get("note") != null ? req.get("note").toString() : null;
        IngredientsItem item = ingredientsService.importStock(id, additionalQuantity, note);
        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @GetMapping("/restaurant/{id}/logs")
    public ResponseEntity<List<com.anh.model.InventoryLog>> getRestaurantInventoryLogs(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, id);
        List<com.anh.model.InventoryLog> logs = ingredientsService.getInventoryLogs(id);
        return new ResponseEntity<>(logs, HttpStatus.OK);
    }

    @GetMapping("/restaurant/{id}/alerts")
    public ResponseEntity<List<IngredientsItem>> getLowStockAlerts(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, id);
        List<IngredientsItem> alerts = ingredientsService.getLowStockIngredients(id);
        return new ResponseEntity<>(alerts, HttpStatus.OK);
    }

    @GetMapping("/restaurant/{id}")
    public ResponseEntity<List<IngredientsItem>> getRestaurantIngredients(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, id);
        List<IngredientsItem> items = ingredientsService.findRestaurantsIngredients(id);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @GetMapping("/restaurant/{id}/category")
    public ResponseEntity<List<IngredientCategory>> getRestaurantIngredientCategory(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, id);
        List<IngredientCategory> items = ingredientsService.findIngredientCategoryByRestaurantId(id);
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @PutMapping("/category/{id}")
    public ResponseEntity<IngredientCategory> updateIngredientCategory(
            @PathVariable Long id,
            @RequestBody com.anh.request.IngredientCategoryRequest req,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        IngredientCategory existing = ingredientsService.findIngredientCategoryById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        IngredientCategory item = ingredientsService.updateIngredientCategory(id, req.getName());
        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @DeleteMapping("/category/{id}")
    public ResponseEntity<com.anh.response.MessageResponse> deleteIngredientCategory(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        IngredientCategory existing = ingredientsService.findIngredientCategoryById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        ingredientsService.deleteIngredientCategory(id);
        com.anh.response.MessageResponse res = new com.anh.response.MessageResponse();
        res.setMessage("Ingredient category deleted successfully");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IngredientsItem> updateIngredientItem(
            @PathVariable Long id,
            @RequestBody IngredientRequest req,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        IngredientsItem existing = ingredientsService.findIngredientItemById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        IngredientsItem item = ingredientsService.updateIngredientItem(
                id,
                req.getName(),
                req.getCategoryId(),
                req.getQuantity(),
                req.getUnit(),
                req.getMinThreshold()
        );
        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<com.anh.response.MessageResponse> deleteIngredientItem(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        IngredientsItem existing = ingredientsService.findIngredientItemById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        ingredientsService.deleteIngredientItem(id);
        com.anh.response.MessageResponse res = new com.anh.response.MessageResponse();
        res.setMessage("Ingredient item deleted successfully");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
package com.anh.controller;

import com.anh.model.Events;
import com.anh.response.MessageResponse;
import com.anh.service.AdminAuthorizationService;
import com.anh.service.EventsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/events")
public class AdminEventsController {

    @Autowired
    private EventsService eventsService;

    @Autowired
    private AdminAuthorizationService adminAuthorizationService;

    @PostMapping("/restaurant/{restaurantId}")
    public ResponseEntity<Events> createEvent(
            @RequestBody Events event,
            @PathVariable Long restaurantId,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        adminAuthorizationService.requireRestaurantOwnerOrAdminById(jwt, restaurantId);
        Events createdEvent = eventsService.createEvent(event, restaurantId);
        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteEvent(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        Events existing = eventsService.findEventById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        eventsService.deleteEvent(id);
        MessageResponse res = new MessageResponse();
        res.setMessage("Event deleted successfully");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Events> updateEvent(
            @PathVariable Long id,
            @RequestBody Events event,
            @RequestHeader(value = "Authorization", required = false) String jwt) throws Exception {
        Events existing = eventsService.findEventById(id);
        adminAuthorizationService.requireRestaurantOwnerOrAdmin(jwt, existing.getRestaurant());
        Events updatedEvent = eventsService.updateEvent(id, event);
        return new ResponseEntity<>(updatedEvent, HttpStatus.OK);
    }
}

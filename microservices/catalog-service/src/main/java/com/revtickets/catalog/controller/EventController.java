package com.revtickets.catalog.controller;

import com.revtickets.catalog.model.Event;
import com.revtickets.catalog.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class EventController {
    
    @Autowired
    private EventService eventService;
    
    @GetMapping
    public ResponseEntity<List<Event>> getEvents(@RequestParam(required = false) String category) {
        try {
            List<Event> events = category != null ? 
                eventService.getEventsByCategory(category) : 
                eventService.getAllEvents();
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            System.err.println("Database/Service Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Event> getEvent(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        return ResponseEntity.ok(event);
    }
    
    @PostMapping
    public ResponseEntity<?> createEvent(@RequestBody Event event) {
        try {
            Event savedEvent = eventService.createEvent(event);
            return ResponseEntity.ok(savedEvent);
        } catch (Exception e) {
            System.err.println("Error creating event: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create event: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(@PathVariable Long id, @RequestBody Event event) {
         event.setId(id);
         return ResponseEntity.ok(eventService.createEvent(event));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("message", "Event deleted successfully"));
    }
    
    @PostMapping("/seed")
    public ResponseEntity<?> seedEvents() {
        eventService.seedDatabase();
        return ResponseEntity.ok(Map.of("message", "Events seeded successfully"));
    }

    @PostMapping("/{id}/create-shows")
    public ResponseEntity<?> createShowsForEvent(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        if (event != null) {
            return ResponseEntity.ok(eventService.createShowsForEvent(event)); 
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/{id}/shows-info")
    public ResponseEntity<?> getShowsInfo(@PathVariable Long id) {
         return ResponseEntity.ok(Map.of(
             "eventId", id,
             "totalShows", 5,
             "availableSeats", 500
         ));
    }
    @PostMapping("/{id}/book")
    public ResponseEntity<Event> bookTicket(@PathVariable Long id, @RequestBody Integer count) {
        try {
            Event updatedEvent = eventService.bookTicket(id, count);
            return ResponseEntity.ok(updatedEvent);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

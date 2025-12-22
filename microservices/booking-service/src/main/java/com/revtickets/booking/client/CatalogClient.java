package com.revtickets.booking.client;

import com.revtickets.booking.dto.EventDto;
import com.revtickets.booking.dto.ShowDto;
import com.revtickets.booking.dto.TravelDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "catalog-service")
public interface CatalogClient {

    @GetMapping("/api/events/{id}")
    EventDto getEventById(@PathVariable("id") Long id);

    @GetMapping("/api/shows/{id}")
    ShowDto getShowById(@PathVariable("id") Long id);
    
    @PutMapping("/api/shows/{id}")
    ShowDto updateShow(@PathVariable("id") Long id, @RequestBody ShowDto showDto);

    @GetMapping("/api/travel/{id}")
    TravelDto getTravelById(@PathVariable("id") Long id);
    @org.springframework.web.bind.annotation.PostMapping("/api/shows/{id}/book")
    ShowDto bookSeats(@PathVariable("id") Long id, @RequestBody java.util.List<String> seats);

    @org.springframework.web.bind.annotation.PostMapping("/api/travel/{id}/book")
    TravelDto bookTravel(@PathVariable("id") Long id, @RequestBody Integer count);

    @org.springframework.web.bind.annotation.PostMapping("/api/events/{id}/book")
    EventDto bookEvent(@PathVariable("id") Long id, @RequestBody Integer count);
}

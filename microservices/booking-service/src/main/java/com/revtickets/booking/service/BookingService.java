package com.revtickets.booking.service;

import com.revtickets.booking.client.CatalogClient;
import com.revtickets.booking.client.PaymentClient;
import com.revtickets.booking.dto.EventDto;
import com.revtickets.booking.dto.ShowDto;
import com.revtickets.booking.dto.TravelDto;
import com.revtickets.booking.model.Booking;
import com.revtickets.booking.model.Ticket;
import com.revtickets.booking.repository.BookingRepository;
import com.revtickets.booking.repository.TicketRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private CatalogClient catalogClient;
    
    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private EmailService emailService;

    @CircuitBreaker(name = "catalogService", fallbackMethod = "createBookingFallback")
    public Booking createBooking(Booking booking) {
        if (booking == null) {
            throw new RuntimeException("Booking data is required");
        }
        
        if (booking.getPaymentId() != null) {
            try {
                Object payment = paymentClient.getPaymentByRazorpayId(booking.getPaymentId());
                if (payment == null) {
                    throw new RuntimeException("Payment verification failed: Payment not found");
                }
            } catch (Exception e) {
            }
        }
        
        if (booking.getShowId() != null) {
            try {
               catalogClient.bookSeats(booking.getShowId(), booking.getSeats());
            } catch (Exception e) {
                throw new RuntimeException("Booking failed: Seats already booked or show not found");
            }
        }
        
        Booking savedBooking = bookingRepository.save(booking);
        
        createTicketFromBooking(savedBooking);
        
        return savedBooking;
    }
    
    public Booking createBookingFallback(Booking booking, Throwable t) {
        throw new RuntimeException("Service unavailable: " + t.toString());
    }
    
    private void createTicketFromBooking(Booking booking) {
        Ticket ticket = new Ticket();
        ticket.setTicketId(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        ticket.setUserId(booking.getUserId());
        ticket.setOrderId(booking.getPaymentId());
        ticket.setTotalAmount(booking.getTotalPrice());
        ticket.setStatus("CONFIRMED");
        
        if (booking.getShowId() != null) {
            ShowDto show = catalogClient.getShowById(booking.getShowId());
            EventDto event = catalogClient.getEventById(show.getEventId());
            ticket.setTicketType("MOVIE");
            if (event != null) {
                ticket.setTitle(event.getTitle());
                ticket.setFromLocation(show.getTheater() != null ? show.getTheater() : "Venue");
                ticket.setToLocation(event.getLocation() != null ? event.getLocation() : "City");
            } else {
                 ticket.setFromLocation(show.getTheater() != null ? show.getTheater() : "Venue");
                 ticket.setToLocation("City");
            }
            ticket.setSeatNumbers(String.join(",", booking.getSeats()));
            ticket.setJourneyDateTime(LocalDateTime.parse(show.getShowDate() + "T" + convertTime(show.getShowTime())));
        } else if (booking.getTravelId() != null) {
             try {
                 catalogClient.bookTravel(booking.getTravelId(), 1);
             } catch (Exception e) {
                 throw new RuntimeException("Booking failed: Ticket not available");
             }
             TravelDto travel = catalogClient.getTravelById(booking.getTravelId());
             if (travel != null) {
                 ticket.setTicketType(travel.getType().toUpperCase());
                 ticket.setTitle(travel.getOperator());
                 ticket.setFromLocation(travel.getDeparture());
                 ticket.setToLocation(travel.getArrival());
                 
                 try {
                     LocalDateTime bookingDate = booking.getBookingDate() != null ? booking.getBookingDate() : LocalDateTime.now();
                     String depTime = travel.getDepartureTime();
                     
                     if (depTime != null && !depTime.isEmpty()) {
                         if (depTime.length() == 5) {
                            depTime += ":00";
                         }
                         depTime = depTime.split("\\+")[0];
                         
                         LocalDateTime flightDateTime = bookingDate.toLocalDate().atTime(
                             java.time.LocalTime.parse(depTime)
                         );
                         ticket.setJourneyDateTime(flightDateTime);
                     } else {
                         ticket.setJourneyDateTime(bookingDate);
                     }
                 } catch (Exception e) {
                     System.err.println("Error parsing travel date/time: " + e.getMessage());
                     ticket.setJourneyDateTime(LocalDateTime.now());
                 }
             }
        } else if (booking.getEventId() != null) {
             try {
                catalogClient.bookEvent(booking.getEventId(), 1);
             } catch (Exception e) {
                 throw new RuntimeException("Booking failed: Event full");
             }
             EventDto event = catalogClient.getEventById(booking.getEventId());
             if (event != null) {
                 ticket.setTicketType("EVENT");
                 ticket.setTitle(event.getTitle());
                 ticket.setFromLocation("Venue");
                 ticket.setToLocation(event.getLocation() != null ? event.getLocation() : "City");
                 try {
                     String eventDate = event.getDate() != null ? event.getDate() : LocalDateTime.now().toLocalDate().toString();
                     if (!eventDate.contains("T")) {
                         eventDate += "T10:00:00"; 
                     }
                     ticket.setJourneyDateTime(LocalDateTime.parse(eventDate));
                 } catch (Exception e) {
                     ticket.setJourneyDateTime(LocalDateTime.now());
                 }
             }
        }
        
        ticketRepository.save(ticket);
        
        if (booking.getUserEmail() != null && !booking.getUserEmail().isEmpty()) {
            emailService.sendTicketEmail(booking.getUserEmail(), ticket);
        } else {
            System.out.println("No email provided in booking, skipping E-Ticket email.");
        }
    }
    
    private String convertTime(String time) {
        return "10:00:00";
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }
    
    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }
}

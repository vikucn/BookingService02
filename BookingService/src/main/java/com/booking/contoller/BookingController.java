package com.booking.contoller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.booking.dto.BookingHistoryResponse;
import com.booking.dto.BookingStatusUpdateRequest;
import com.booking.dto.PaymentRequest;
import com.booking.model.Booking;
import com.booking.service.BookingService;
import com.booking.service.UserClient;





@RestController
@RequestMapping("/booking")
@CrossOrigin(origins = "http://localhost:4200")
public class BookingController {

	
	@Autowired
    private BookingService bookingService;
	
	@Autowired
	private UserClient userClient;

    @PostMapping("/book")
    public ResponseEntity<Booking> bookParcel(@RequestBody Booking booking) {
    	  if (!userClient.checkCustomerExists(booking.getUserID())) {
    	        throw new RuntimeException("Customer with ID " + booking.getUserID() + " does not exist");
    	    }
    	return ResponseEntity.ok(bookingService.bookParcel(booking));
    }
    
    @PostMapping("/pay/{bookingId}")
    public ResponseEntity<Booking> doPayment(
            @PathVariable int bookingId,
            @RequestBody PaymentRequest request) {

        Booking updatedBooking = bookingService.doPayment(bookingId, request);
        return ResponseEntity.ok(updatedBooking);
    }
    
	
	@GetMapping("/{userID}/tracking/{bookingID}")
	public ResponseEntity<?> trackBooking(@PathVariable int userID, @PathVariable int bookingID) {
	    Booking booking = bookingService.findBookingByIDAndUserID(userID, bookingID);

	    if (!userClient.checkCustomerExists(booking.getUserID())) {
	        throw new RuntimeException("Customer with ID " + booking.getUserID() + " does not exist");
	    }
	    
	    if (booking == null) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                             .body("No booking found with this ID for given customer");
	    }

	    Map<String, Object> trackingDetails = new LinkedHashMap<>();
	    trackingDetails.put("bookingId", booking.getBookingID());
	    trackingDetails.put("receiverName", booking.getRec_name());
	    trackingDetails.put("deliveryType", booking.getDelivery_type());
	    trackingDetails.put("status", booking.getPar_status());
	    trackingDetails.put("pickupTime", booking.getPickup_time());
	    trackingDetails.put("dropoffTime", booking.getDropoff_time());

	    return ResponseEntity.ok(trackingDetails);
	}
    
	 @GetMapping("/{userID}/bookings")
	    public ResponseEntity<?> getPreviousBookings(@PathVariable int userID) {
	        List<Booking> bookings = bookingService.getPreviousBookings(userID);

	        if (bookings.isEmpty()) {
	            return ResponseEntity.ok(List.of());
	        }

	        // Build response with limited details
	        List<Map<String, Object>> response = new ArrayList<>();
	        for (Booking booking : bookings) {
	            Map<String, Object> bookingDetails = new LinkedHashMap<>();
	            bookingDetails.put("bookingId", booking.getBookingID());
	            bookingDetails.put("receiverName", booking.getRec_name());
	            bookingDetails.put("deliveryType", booking.getDelivery_type());
	            bookingDetails.put("status", booking.getPar_status());
	            bookingDetails.put("pickupTime", booking.getPickup_time());
	            bookingDetails.put("dropoffTime", booking.getDropoff_time());
	            response.add(bookingDetails);
	        }

	        return ResponseEntity.ok(response);
	    }
	 
	 @GetMapping("/{bookingID}")
	 public Optional<Booking> getBooking(@PathVariable int bookingID) {
		 Optional<Booking> booking = bookingService.findById(bookingID);
		 return booking;
	 }
	 
	    @PutMapping("/pickup/{bookingId}")
	    public ResponseEntity<Booking> updatePickup(
	            @PathVariable int bookingId,
	            @RequestParam String pickupTime // in ISO format: "2025-08-23T10:15:30"
	    ) {
	        LocalDateTime pickupDateTime = LocalDateTime.parse(pickupTime.trim());
	        Booking booking = bookingService.updatePickup(bookingId, pickupDateTime);
	        return ResponseEntity.ok(booking);
	    }
	    
	    @PutMapping("/drop/{bookingId}")
	    public ResponseEntity<Booking> updateDrop(
	            @PathVariable int bookingId,
	            @RequestParam String dropTime // in ISO format
	    ) {
	        LocalDateTime dropDateTime = LocalDateTime.parse(dropTime.trim());
	        Booking booking = bookingService.updateDrop(bookingId, dropDateTime);
	        return ResponseEntity.ok(booking);
	    }
	    
	    @PutMapping("/bookings/{bookingId}/status")
	    public ResponseEntity<?> updateBookingStatus(
	            @PathVariable int bookingId,
	            @RequestBody BookingStatusUpdateRequest request) {

	        return bookingService.findById(bookingId)
	                .map(booking -> {
	                    booking.setPar_status(request.getStatus());
	                    bookingService.save(booking);

	                    Map<String, Object> response = new HashMap<>();
	                    response.put("message", "Booking status updated");
	                    response.put("status", request.getStatus());

	                    return ResponseEntity.ok(response);
	                })
	                .orElseGet(() -> {
	                    Map<String, Object> error = new HashMap<>();
	                    error.put("error", "Booking not found");
	                    return ResponseEntity.badRequest().body(error);
	                });
	    }
	    
	    @GetMapping("/history/{userID}")
	    public ResponseEntity<List<BookingHistoryResponse>> getBookingHistory(
	            @PathVariable int userID) {
	        List<BookingHistoryResponse> history = bookingService.getBookingHistory(userID);
	        if (history.isEmpty()) {
	            return ResponseEntity.noContent().build();
	        }
	        return ResponseEntity.ok(history);
	    }
	
    @GetMapping("/filter")
    public ResponseEntity<List<Booking>> getAllBookingsWithFilter(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam("endDate")   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        return ResponseEntity.ok(bookingService.getBookingHistoryWithFilter(startDate, endDate));
    }
	
}

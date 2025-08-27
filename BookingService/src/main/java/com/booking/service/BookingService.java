package com.booking.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.booking.dto.BookingHistoryResponse;
import com.booking.dto.PaymentRequest;
import com.booking.model.Booking;
import com.booking.repository.BookingRepository;


import jakarta.transaction.Transactional;

@Service
public class BookingService {

	@Autowired
	private BookingRepository bookingRepository;
	
	 @Transactional
	    public Booking bookParcel(Booking booking) {
	        // auto set booking date & status at time of booking
	        booking.setDate_of_booking(java.time.LocalDate.now());
	        booking.setPar_status(com.booking.enums.ParcelStatus.CREATED);
	        return bookingRepository.save(booking);
	    }
	 
	 public Booking doPayment(int bookingId, PaymentRequest request) {
	        Booking booking = bookingRepository.findById(bookingId)
	                .orElseThrow(() -> new RuntimeException("Booking not found"));

//	        if (booking.getPar_serviceCost() != request.getAmount()) {
//	            throw new RuntimeException("Payment amount does not match service cost");
//	        }

	        
	        booking.setPaymentTime(LocalDateTime.now());

	        return bookingRepository.save(booking);
	    }
	 
	  public Booking findBookingByIDAndUserID(int bookingID, int userID) {
	        Optional<Booking> booking = bookingRepository.findByBookingIDAndUserID(bookingID, userID);
	        return booking.orElse(null);
	    }

	public List<Booking> getPreviousBookings(int userID) {
		return bookingRepository.findByUserID(userID);
	}

	public Optional<Booking> findById(int bookingID) {
		
		return bookingRepository.findById(bookingID);
	}
	
    @Transactional
    public Booking updatePickup(int bookingId, LocalDateTime pickupTime) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);

        if (bookingOpt.isEmpty()) {
            throw new RuntimeException("Booking not found with id: " + bookingId);
        }

        Booking booking = bookingOpt.get();
        booking.setPickup_time(pickupTime);
      

        return bookingRepository.save(booking);
    }
    
    @Transactional
    public Booking updateDrop(int bookingId, LocalDateTime dropoffTime) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);

        if (bookingOpt.isEmpty()) {
            throw new RuntimeException("Booking not found with id: " + bookingId);
        }

        Booking booking = bookingOpt.get();
        booking.setDropoff_time(dropoffTime);
        

        return bookingRepository.save(booking);
    }

	public void save(Booking booking) {
		bookingRepository.save(booking);
		
	}
    public List<BookingHistoryResponse> getBookingHistory(int userID) {
        return bookingRepository.findById(userID)
                .stream()
                .map(booking -> {
                    BookingHistoryResponse dto = new BookingHistoryResponse();
                    dto.setBookingId(booking.getBookingID());
                    dto.setRec_name(booking.getRec_name());
                    dto.setRec_address(booking.getRec_address());
                    dto.setRec_mobile(booking.getRec_mobileNumber());
                    dto.setWeight(booking.getWeight());
                    dto.setContents_description(booking.getContents_description());
                    dto.setDelivery_type(booking.getDelivery_type());
                    dto.setPickup_time(booking.getPickup_time());
                    dto.setDropoff_time(booking.getDropoff_time());
                    dto.setStatus(booking.getPar_status());
                    dto.setBookingDate(booking.getDate_of_booking()); // assuming you have createdAt
                    return dto;
                })
                .toList();
    }

    public List<Booking> getBookingHistoryWithFilter(LocalDateTime startDate, LocalDateTime endDate) {
        return bookingRepository.findByPaymentTimeBetween(startDate, endDate);
    }
}

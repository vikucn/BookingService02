package com.booking.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.booking.model.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Integer>{

	Optional<Booking> findByBookingIDAndUserID(int bookingID, int userID);

	List<Booking> findByUserID(int userID);

	List<Booking> findByPaymentTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

}

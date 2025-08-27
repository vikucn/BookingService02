package com.booking.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(url ="http://localhost:8080" ,name = "AuthService")
public interface UserClient {
	
	
	@GetMapping("user/{userID}/exists")
	 boolean checkCustomerExists(@PathVariable("userID") int id);

}

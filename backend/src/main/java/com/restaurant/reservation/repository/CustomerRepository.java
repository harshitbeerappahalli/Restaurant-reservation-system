package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByPhone(String phone);
    boolean existsByPhoneAndCustomerIdNot(String phone, Long customerId);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndCustomerIdNot(String email, Long customerId);
    List<Customer> findAllByOrderByCustomerNameAsc();
}

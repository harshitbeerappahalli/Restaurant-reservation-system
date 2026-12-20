package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.CustomerDto;
import com.restaurant.reservation.dto.CustomerRequest;
import com.restaurant.reservation.entity.Customer;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CustomerService {

    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
            ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN
    );

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository, ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerDto> findAll(String search) {
        String query = search == null ? "" : search.trim().toLowerCase();
        return customerRepository.findAllByOrderByCustomerNameAsc().stream()
                .filter(c -> query.isEmpty()
                        || c.getCustomerName().toLowerCase().contains(query)
                        || c.getPhone().toLowerCase().contains(query)
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(query)))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerDto findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        return toDto(customer);
    }

    public CustomerDto create(CustomerRequest request) {
        String phone = request.phone().trim();
        String email = trimToNull(request.email());

        if (customerRepository.existsByPhone(phone)) {
            throw new ConflictException("A customer is already registered with phone number: " + phone);
        }
        if (email != null && customerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A customer is already registered with email: " + email);
        }

        Customer customer = new Customer();
        customer.setCustomerName(request.customerName().trim());
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setNotes(trimToNull(request.notes()));

        return toDto(customerRepository.save(customer));
    }

    public CustomerDto update(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        String phone = request.phone().trim();
        String email = trimToNull(request.email());

        if (customerRepository.existsByPhoneAndCustomerIdNot(phone, id)) {
            throw new ConflictException("Another customer is already registered with phone number: " + phone);
        }
        if (email != null && customerRepository.existsByEmailIgnoreCaseAndCustomerIdNot(email, id)) {
            throw new ConflictException("Another customer is already registered with email: " + email);
        }

        customer.setCustomerName(request.customerName().trim());
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setNotes(trimToNull(request.notes()));

        return toDto(customerRepository.save(customer));
    }

    public void delete(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        long upcoming = reservationRepository.countByCustomerCustomerIdAndStatusInAndReservationDateGreaterThanEqual(
                id, ACTIVE_STATUSES, LocalDate.now());
        if (upcoming > 0) {
            throw new ConflictException(
                    "Cannot delete customer '" + customer.getCustomerName() + "' because they have " + upcoming
                            + " active/future reservation(s). Cancel those reservations first.");
        }

        long total = reservationRepository.countByCustomerCustomerId(id);
        if (total > 0) {
            throw new ConflictException(
                    "Cannot delete customer '" + customer.getCustomerName() + "' because they have " + total
                            + " historical reservation record(s).");
        }

        customerRepository.delete(customer);
    }

    private CustomerDto toDto(Customer customer) {
        long total = reservationRepository.countByCustomerCustomerId(customer.getCustomerId());
        long upcoming = reservationRepository.countByCustomerCustomerIdAndStatusInAndReservationDateGreaterThanEqual(
                customer.getCustomerId(), ACTIVE_STATUSES, LocalDate.now());
        return new CustomerDto(
                customer.getCustomerId(),
                customer.getCustomerName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getNotes(),
                total,
                upcoming
        );
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

package com.suhas.crypto.service;

import com.suhas.crypto.model.Customer;
import com.suhas.crypto.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Plain CRUD service — note there is <b>no encryption code here at all</b>.
 * The {@code create}/{@code get} method names match the aspect's pointcuts, so
 * encryption and decryption happen automatically around these calls. That
 * separation of concerns is the whole point of the SDK.
 */
@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    /** Aspect encrypts the annotated fields of {@code customer} before this runs. */
    public Customer create(Customer customer) {
        return repository.save(customer);
    }

    /** Aspect decrypts the annotated fields of the returned customer after this runs. */
    public Optional<Customer> getById(Long id) {
        return repository.findById(id);
    }
}

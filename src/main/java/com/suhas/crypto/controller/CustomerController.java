package com.suhas.crypto.controller;

import com.suhas.crypto.model.Customer;
import com.suhas.crypto.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Demo endpoints:
 *
 * <pre>
 * POST /customers
 *   { "name": "Suhas", "email": "suhas@example.com", "panNumber": "ABCDE1234F" }
 *
 * GET /customers/{id}        -> returns the customer with fields decrypted
 * </pre>
 *
 * Open the H2 console at /h2-console and query the CUSTOMER table to confirm
 * EMAIL and PAN_NUMBER are stored as Base64 ciphertext, while the GET endpoint
 * returns them in plaintext.
 */
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Long> create(@RequestBody Customer customer) {
        Customer saved = service.create(customer);
        return ResponseEntity.ok(saved.getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

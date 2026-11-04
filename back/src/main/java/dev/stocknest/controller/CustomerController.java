package dev.stocknest.controller;

import dev.stocknest.model.dto.CustomerDTO;
import dev.stocknest.model.entity.Customer;
import dev.stocknest.service.AccountService;
import dev.stocknest.service.CustomerService;
import dev.stocknest.service.WatchStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final AccountService accountService;
    private final WatchStockService watchStockService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody CustomerDTO customer) {
        try {
            return ResponseEntity.ok(customerService.login(customer));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/join")
    public ResponseEntity<?> createCustomer(@Valid @RequestBody CustomerDTO customer) {
        try {
            return ResponseEntity.ok(customerService.createAndLogin(Customer.builder()
                    .name(customer.getName())
                    .email(customer.getEmail())
                    .password(customer.getPassword())
                    .build()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/info/customer")
    public ResponseEntity<?> getCustomerInfo(Authentication authentication) {
        try {
            String customerId = authentication.getName();
            Customer c = customerService.findById(customerId);
            return ResponseEntity.ok(CustomerDTO.builder()
                    .name(c.getName())
                    .email(c.getEmail())
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/info/customer")
    public ResponseEntity<?> updateCustomerInfo(@RequestBody CustomerDTO customer, Authentication authentication) {
        try {
            customer.setId(authentication.getName());
            customerService.updateCustomerInfo(customer);
            return ResponseEntity.ok("성공");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/info/customer")
    public ResponseEntity<?> deleteCustomerInfo(Authentication authentication) {
        try {
            String customerId = authentication.getName();
            CustomerDTO dto = CustomerDTO.builder().id(customerId).build();
            Customer c = customerService.findById(customerId);
            accountService.deleteAllAccount(c);
            watchStockService.deleteAllWatchList(c);
            customerService.deleteCustomerInfO(dto);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

package dev.stocknest.service;

import dev.stocknest.model.dto.CustomerDTO;
import dev.stocknest.model.dto.TokenResponseDTO;
import dev.stocknest.model.entity.Customer;

public interface CustomerService {

    TokenResponseDTO login(CustomerDTO customer);

    TokenResponseDTO createAndLogin(Customer customer);

    Customer findById(String id);

    Customer updateCustomerInfo(CustomerDTO customer);

    void deleteCustomerInfO(CustomerDTO customer);

    TokenResponseDTO generateTokenResponse(Customer customer);
}

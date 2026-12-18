package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.CustomerDAO;
import com.pharmacy.inventory.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerDAO customerDAO;
    private final CurrentUserProvider currentUserProvider;

    @Autowired
    public CustomerService(CustomerDAO customerDAO, CurrentUserProvider currentUserProvider) {
        this.customerDAO = customerDAO;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Customer> getAllCustomers() {
        AccessControl.requireAuthenticated(currentUserProvider);
        return customerDAO.getAllCustomers();
    }

    public boolean saveCustomer(Customer customer) {
        AccessControl.requireAuthenticated(currentUserProvider);
        return customerDAO.saveCustomer(customer);
    }
}

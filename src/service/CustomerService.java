package service;

import java.sql.SQLException;
import java.util.List;

import dao.CustomerDAO;
import model.Customer;

public class CustomerService {

    private CustomerDAO customerDAO = new CustomerDAO();

    // Register customer
    public int registerCustomer(String name, String phone,
            String email, String address) throws SQLException {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        Customer customer = new Customer(
                0, name, phone, email, address
        );

        return customerDAO.addCustomer(customer);
    }

    // Get all customers
    public List<Customer> getAllCustomers() throws SQLException {

        return customerDAO.getAllCustomers();
    }

    // Search customer
    public Customer searchCustomer(int customerId) throws SQLException {

        return customerDAO.getCustomerById(customerId);
    }

    // Update customer
    public boolean updateCustomer(Customer customer) throws SQLException {

        return customerDAO.updateCustomer(customer);
    }

    // Delete customer
    public boolean deleteCustomer(int customerId) throws SQLException {

        return customerDAO.deleteCustomer(customerId);
    }
}
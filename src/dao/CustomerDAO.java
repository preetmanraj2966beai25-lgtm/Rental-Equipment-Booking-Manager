package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.Customer;
import util.DBConnection;

public class CustomerDAO {

    // Add new customer
    public int addCustomer(Customer customer) throws SQLException {

        String query = "INSERT INTO customers "
                + "(full_name, phone, email, address) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.dbconnect();

                PreparedStatement ps = con.prepareStatement(
                        query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    // Get all customers
    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String query = "SELECT * FROM customers";

        try (Connection con = DBConnection.dbconnect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {

                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                );

                customers.add(customer);
            }
        }

        return customers;
    }

    // Search customer by ID
    public Customer getCustomerById(int customerId) throws SQLException {

        String query = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("full_name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address")
                    );
                }
            }
        }

        return null;
    }

    // Update customer
    public boolean updateCustomer(Customer customer) throws SQLException {

        String query = "UPDATE customers SET full_name=?, phone=?, "
                + "email=?, address=? WHERE customer_id=?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());
            ps.setInt(5, customer.getCustomerId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete customer
    public boolean deleteCustomer(int customerId) throws SQLException {

        String query = "DELETE FROM customers WHERE customer_id=?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, customerId);

            return ps.executeUpdate() > 0;
        }
    }
}
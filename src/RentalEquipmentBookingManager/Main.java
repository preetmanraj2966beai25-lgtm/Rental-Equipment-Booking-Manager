package RentalEquipmentBookingManager;


import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;

import model.Customer;
import model.Equipment;

import service.CustomerService;
import service.EquipmentService;
import service.RentalService;
import service.ReturnService;
import service.PaymentService;
import service.ReportService;

public class Main {

    static Scanner sc = new Scanner(System.in);

    static CustomerService customerService = new CustomerService();
    static EquipmentService equipmentService = new EquipmentService();
    static RentalService rentalService = new RentalService();
    static ReturnService returnService = new ReturnService();
    static PaymentService paymentService = new PaymentService();
    static ReportService reportService = new ReportService();

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n======================================");
            System.out.println(" RENTAL EQUIPMENT BOOKING MANAGER");
            System.out.println("======================================");
            System.out.println("1. Add Customer");
            System.out.println("2. View Customers");
            System.out.println("3. Add Equipment");
            System.out.println("4. View Equipment");
            System.out.println("5. Create Rental Booking");
            System.out.println("6. View All Rentals");
            System.out.println("7. Record Equipment Return");
            System.out.println("8. Make Payment");
            System.out.println("9. View Active Rentals");
            System.out.println("10. View Overdue Rentals");
            System.out.println("11. Equipment Condition Report");
            System.out.println("12. View Total Revenue");
            System.out.println("0. Exit");
            System.out.println("--------------------------------------");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            try {
                switch (choice) {

                    case 1:
                        addCustomer();
                        break;

                    case 2:
                        viewCustomers();
                        break;

                    case 3:
                        addEquipment();
                        break;

                    case 4:
                        viewEquipment();
                        break;

                    case 5:
                        createBooking();
                        break;

                    case 6:
                        viewRentals();
                        break;

                    case 7:
                        recordReturn();
                        break;

                    case 8:
                        makePayment();
                        break;

                    case 9:
                        showActiveRentals();
                        break;

                    case 10:
                        showOverdueRentals();
                        break;

                    case 11:
                        showEquipmentReport();
                        break;

                    case 12:
                        showRevenue();
                        break;

                    case 0:
                        System.out.println("Thank you for using the system!");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 0);

        sc.close();
    }

    // 1. Add Customer
    static void addCustomer() throws Exception {

        System.out.print("Enter customer name: ");
        String name = sc.nextLine();

        System.out.print("Enter phone: ");
        String phone = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter address: ");
        String address = sc.nextLine();

        int id = customerService.registerCustomer(
                name, phone, email, address);

        System.out.println("Customer added successfully!");
        System.out.println("Customer ID: " + id);
    }

    // 2. View Customers
    static void viewCustomers() throws Exception {

        List<Customer> customers = customerService.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        for (Customer c : customers) {
            System.out.println(
                    "ID: " + c.getCustomerId()
                    + " | Name: " + c.getFullName()
                    + " | Phone: " + c.getPhone()
                    + " | Email: " + c.getEmail()
            );
        }
    }

    // 3. Add Equipment
    static void addEquipment() throws Exception {

        System.out.print("Enter equipment name: ");
        String name = sc.nextLine();

        System.out.print("Enter category: ");
        String category = sc.nextLine();

        System.out.print("Enter daily rate: ");
        double rate = sc.nextDouble();

        System.out.print("Enter total quantity: ");
        int quantity = sc.nextInt();

        System.out.print("Enter maintenance quantity: ");
        int maintenance = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter condition: ");
        String condition = sc.nextLine();

        int id = equipmentService.addEquipment(
                name, category, rate, quantity,
                maintenance, condition);

        System.out.println("Equipment added successfully!");
        System.out.println("Equipment ID: " + id);
    }

    // 4. View Equipment
    static void viewEquipment() throws Exception {

        List<Equipment> equipmentList =
                equipmentService.getAllEquipment();

        if (equipmentList.isEmpty()) {
            System.out.println("No equipment found.");
            return;
        }

        for (Equipment e : equipmentList) {
            System.out.println(
                    "ID: " + e.getEquipmentId()
                    + " | Name: " + e.getEquipmentName()
                    + " | Category: " + e.getCategory()
                    + " | Daily Rate: ₹" + e.getDailyRate()
                    + " | Quantity: " + e.getTotalQuantity()
                    + " | Condition: " + e.getConditionStatus()
            );
        }
    }

    // 5. Create Rental Booking
    static void createBooking() throws Exception {

        System.out.print("Enter customer ID: ");
        int customerId = sc.nextInt();

        System.out.print("Enter start date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(sc.next());

        System.out.print("Enter due date (YYYY-MM-DD): ");
        LocalDate dueDate = LocalDate.parse(sc.next());

        Map<Integer, Integer> items = new HashMap<>();

        System.out.print("Enter number of equipment types: ");
        int count = sc.nextInt();

        for (int i = 1; i <= count; i++) {

            System.out.print("Enter equipment ID: ");
            int equipmentId = sc.nextInt();

            System.out.print("Enter quantity: ");
            int quantity = sc.nextInt();

            items.put(equipmentId, quantity);
        }

        int rentalId = rentalService.createBooking(
                customerId, startDate, dueDate, items);

        System.out.println("Booking created successfully!");
        System.out.println("Rental ID: " + rentalId);
    }

    // 6. View All Rentals
    static void viewRentals() throws Exception {

        List<String> rentals = rentalService.getAllRentals();

        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }

        for (String rental : rentals) {
            System.out.println(rental);
        }
    }

    // 7. Record Equipment Return
    static void recordReturn() throws Exception {

        System.out.print("Enter rental ID: ");
        int rentalId = sc.nextInt();

        sc.nextLine();

        System.out.print("Received by: ");
        String receivedBy = sc.nextLine();

        System.out.print("Enter return notes: ");
        String notes = sc.nextLine();

        Map<Integer, Integer> returnedItems = new HashMap<>();

        System.out.print("Enter number of rental items returned: ");
        int count = sc.nextInt();

        for (int i = 1; i <= count; i++) {

            System.out.print("Enter rental item ID: ");
            int itemId = sc.nextInt();

            System.out.print("Enter returned quantity: ");
            int quantity = sc.nextInt();

            returnedItems.put(itemId, quantity);
        }

        sc.nextLine();

        System.out.print("Enter condition (GOOD/DAMAGED): ");
        String condition = sc.nextLine();

        returnService.recordReturn(
                rentalId, receivedBy, notes,
                returnedItems, condition);

        System.out.println("Return recorded successfully!");
    }

    // 8. Make Payment
    static void makePayment() throws Exception {

        System.out.print("Enter rental ID: ");
        int rentalId = sc.nextInt();

        System.out.print("Enter payment amount: ");
        BigDecimal amount = sc.nextBigDecimal();

        sc.nextLine();

        System.out.print("Enter payment method: ");
        String method = sc.nextLine();

        int paymentId = paymentService.makePayment(
                rentalId, amount, method);

        System.out.println("Payment successful!");
        System.out.println("Payment ID: " + paymentId);
    }

    // 9. Active Rentals
    static void showActiveRentals() throws Exception {

        List<String> reports = reportService.getActiveRentals();

        if (reports.isEmpty()) {
            System.out.println("No active rentals found.");
            return;
        }

        for (String report : reports) {
            System.out.println(report);
        }
    }

    // 10. Overdue Rentals
    static void showOverdueRentals() throws Exception {

        List<String> reports = reportService.getOverdueRentals();

        if (reports.isEmpty()) {
            System.out.println("No overdue rentals found.");
            return;
        }

        for (String report : reports) {
            System.out.println(report);
        }
    }

    // 11. Equipment Condition Report
    static void showEquipmentReport() throws Exception {

        List<String> reports =
                reportService.getEquipmentConditionReport();

        for (String report : reports) {
            System.out.println(report);
        }
    }

    // 12. Total Revenue
    static void showRevenue() throws Exception {

        BigDecimal revenue = paymentService.getTotalRevenue();

        System.out.println("Total Revenue: ₹" + revenue);
    }
}
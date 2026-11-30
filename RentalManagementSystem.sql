create Database rental_equipment_db;

use rental_equipment_db;

-- 1. CUSTOMER TABLE
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    address VARCHAR(255)
);

-- 2. EQUIPMENT TABLE
CREATE TABLE equipment (
    equipment_id INT PRIMARY KEY AUTO_INCREMENT,
    equipment_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    daily_rate DECIMAL(10,2) NOT NULL,
    total_quantity INT NOT NULL,
    maintenance_quantity INT DEFAULT 0,
    condition_status VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE
);

-- 3. RENTALS TABLE
CREATE TABLE rentals (
    rental_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    booking_date DATE NOT NULL,
    start_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(30) DEFAULT 'CONFIRMED',
    base_amount DECIMAL(10,2) DEFAULT 0,
    late_fee_total DECIMAL(10,2) DEFAULT 0,
    total_amount DECIMAL(10,2) DEFAULT 0,

    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id)
);

-- 4. RENTAL ITEMS TABLE
CREATE TABLE rental_items (
    rental_item_id INT PRIMARY KEY AUTO_INCREMENT,
    rental_id INT NOT NULL,
    equipment_id INT NOT NULL,
    quantity INT NOT NULL,
    daily_rate_at_booking DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (rental_id)
    REFERENCES rentals(rental_id),

    FOREIGN KEY (equipment_id)
    REFERENCES equipment(equipment_id)
);

-- 5. RETURN RECORDS TABLE
CREATE TABLE return_records (
    return_id INT PRIMARY KEY AUTO_INCREMENT,
    rental_id INT NOT NULL,
    return_date DATE NOT NULL,
    received_by VARCHAR(100),
    notes VARCHAR(255),

    FOREIGN KEY (rental_id)
    REFERENCES rentals(rental_id)
);

-- 6. RETURN ITEMS TABLE
CREATE TABLE return_items (
    return_item_id INT PRIMARY KEY AUTO_INCREMENT,
    return_id INT NOT NULL,
    rental_item_id INT NOT NULL,
    quantity_returned INT NOT NULL,
    condition_on_return VARCHAR(50),

    FOREIGN KEY (return_id)
    REFERENCES return_records(return_id),

    FOREIGN KEY (rental_item_id)
    REFERENCES rental_items(rental_item_id)
);

-- 7. PAYMENTS TABLE
CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    rental_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    payment_method VARCHAR(50),
    payment_status VARCHAR(30),

    FOREIGN KEY (rental_id)
    REFERENCES rentals(rental_id)
);

select * from equipment;



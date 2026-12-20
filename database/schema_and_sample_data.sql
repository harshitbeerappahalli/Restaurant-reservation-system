-- =====================================================================
-- Restaurant Table Reservation and Menu Management System
-- MySQL 8+ / 26.10 InnoDB Schema and Sample Seed Data
-- =====================================================================

CREATE DATABASE IF NOT EXISTS restaurant_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE restaurant_db;

-- Drop tables in reverse FK dependency order for clean re-initialization
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS menu_items;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS dining_tables;
DROP TABLE IF EXISTS menu_categories;

-- 1. Menu Categories
CREATE TABLE menu_categories (
    category_id   BIGINT       NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description   VARCHAR(500) NULL,
    active        TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (category_id),
    CONSTRAINT uq_menu_categories_name UNIQUE (category_name)
) ENGINE=InnoDB;

-- 2. Menu Items
CREATE TABLE menu_items (
    menu_item_id        BIGINT        NOT NULL AUTO_INCREMENT,
    item_code           VARCHAR(30)   NOT NULL,
    item_name           VARCHAR(120)  NOT NULL,
    category_id         BIGINT        NOT NULL,
    price               DECIMAL(10,2) NOT NULL,
    dietary_label       VARCHAR(30)   NOT NULL DEFAULT 'VEG',
    availability_status VARCHAR(30)   NOT NULL DEFAULT 'AVAILABLE',
    PRIMARY KEY (menu_item_id),
    CONSTRAINT uq_menu_items_code UNIQUE (item_code),
    CONSTRAINT chk_menu_items_price CHECK (price > 0),
    CONSTRAINT fk_menu_items_category FOREIGN KEY (category_id)
        REFERENCES menu_categories (category_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_menu_items_category ON menu_items (category_id);

-- 3. Dining Tables
CREATE TABLE dining_tables (
    table_id         BIGINT      NOT NULL AUTO_INCREMENT,
    table_number     VARCHAR(20) NOT NULL,
    seating_capacity INT         NOT NULL,
    section_name     VARCHAR(60) NOT NULL,
    table_status     VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    PRIMARY KEY (table_id),
    CONSTRAINT uq_dining_tables_number UNIQUE (table_number),
    CONSTRAINT chk_dining_tables_capacity CHECK (seating_capacity >= 1)
) ENGINE=InnoDB;

-- 4. Customers
CREATE TABLE customers (
    customer_id   BIGINT       NOT NULL AUTO_INCREMENT,
    customer_name VARCHAR(120) NOT NULL,
    phone         VARCHAR(25)  NOT NULL,
    email         VARCHAR(150) NULL,
    notes         VARCHAR(500) NULL,
    PRIMARY KEY (customer_id),
    CONSTRAINT uq_customers_phone UNIQUE (phone),
    CONSTRAINT uq_customers_email UNIQUE (email)
) ENGINE=InnoDB;

-- 5. Reservations
CREATE TABLE reservations (
    reservation_id   BIGINT       NOT NULL AUTO_INCREMENT,
    reservation_code VARCHAR(30)  NOT NULL,
    customer_id      BIGINT       NOT NULL,
    table_id         BIGINT       NOT NULL,
    reservation_date DATE         NOT NULL,
    start_time       TIME         NOT NULL,
    end_time         TIME         NOT NULL,
    guest_count      INT          NOT NULL,
    status           VARCHAR(30)  NOT NULL DEFAULT 'BOOKED',
    special_request  VARCHAR(500) NULL,
    PRIMARY KEY (reservation_id),
    CONSTRAINT uq_reservations_code UNIQUE (reservation_code),
    CONSTRAINT chk_reservations_guests CHECK (guest_count >= 1),
    CONSTRAINT chk_reservations_time CHECK (end_time > start_time),
    CONSTRAINT fk_reservations_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_reservations_table FOREIGN KEY (table_id)
        REFERENCES dining_tables (table_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_reservations_date_table ON reservations (reservation_date, table_id, status);
CREATE INDEX idx_reservations_customer ON reservations (customer_id);

-- =====================================================================
-- Sample Data
-- =====================================================================

INSERT INTO menu_categories (category_name, description, active) VALUES
('Starters', 'Appetizers, soups, and small plates to start your meal', 1),
('Main Course', 'Signature curries, grills, pastas, and chef specials', 1),
('Breads & Rice', 'Freshly baked flatbreads and aromatic rice dishes', 1),
('Desserts', 'House-made sweets and classic plated desserts', 1),
('Beverages', 'Craft mocktails, freshly brewed coffee, and chilled drinks', 1);

INSERT INTO menu_items (item_code, item_name, category_id, price, dietary_label, availability_status) VALUES
('STR-001', 'Paneer Tikka Skewers', 1, 320.00, 'VEG', 'AVAILABLE'),
('STR-002', 'Crispy Herb Calamari', 1, 440.00, 'NON_VEG', 'AVAILABLE'),
('STR-003', 'Roasted Tomato Basil Soup', 1, 220.00, 'VEGAN', 'AVAILABLE'),
('MNC-001', 'Butter Chicken Classic', 2, 480.00, 'NON_VEG', 'AVAILABLE'),
('MNC-002', 'Dal Makhani Reserve', 2, 360.00, 'VEG', 'AVAILABLE'),
('MNC-003', 'Grilled Mediterranean Veggie Platter', 2, 420.00, 'GLUTEN_FREE', 'AVAILABLE'),
('MNC-004', 'Truffle Mushroom Risotto', 2, 510.00, 'VEG', 'SEASONAL'),
('BRD-001', 'Garlic Butter Naan', 3, 95.00, 'VEG', 'AVAILABLE'),
('BRD-002', 'Hyderabadi Veg Dum Biryani', 3, 390.00, 'VEG', 'AVAILABLE'),
('DES-001', 'Warm Gulab Jamun with Vanilla Gelato', 4, 240.00, 'VEG', 'AVAILABLE'),
('DES-002', 'Dark Chocolate Lava Cake', 4, 290.00, 'EGGETARIAN', 'OUT_OF_STOCK'),
('BEV-001', 'Fresh Mint Lime Cooler', 5, 160.00, 'VEGAN', 'AVAILABLE');

INSERT INTO dining_tables (table_number, seating_capacity, section_name, table_status) VALUES
('T01', 2, 'Window', 'RESERVED'),
('T02', 2, 'Window', 'AVAILABLE'),
('T03', 4, 'Main Hall', 'OCCUPIED'),
('T04', 4, 'Main Hall', 'RESERVED'),
('T05', 6, 'Main Hall', 'AVAILABLE'),
('T06', 6, 'Patio', 'AVAILABLE'),
('T07', 8, 'Private Room', 'RESERVED'),
('T08', 4, 'Patio', 'OUT_OF_SERVICE');

INSERT INTO customers (customer_name, phone, email, notes) VALUES
('Aarav Sharma', '9876543210', 'aarav.sharma@example.com', 'Prefers window seating'),
('Meera Nair', '9845012345', 'meera.nair@example.com', 'Vegetarian menu preference'),
('Rohan Kulkarni', '9900112233', 'rohan.k@example.com', 'Regular weekend guest'),
('Ananya Verma', '9739054321', 'ananya.verma@example.com', 'Peanut allergy - inform server'),
('Vikram Reddy', '9611223344', 'vikram.reddy@example.com', 'Corporate dinner host'),
('Sneha Iyer', '9880098800', 'sneha.iyer@example.com', 'Celebrates family birthdays here');

-- Reservations using CURDATE() so the Dashboard immediately shows today's schedule
INSERT INTO reservations (reservation_code, customer_id, table_id, reservation_date, start_time, end_time, guest_count, status, special_request) VALUES
('RES-TODAY-001', 1, 1, CURDATE(), '13:00:00', '14:30:00', 2, 'BOOKED', 'Window corner preferred'),
('RES-TODAY-002', 2, 3, CURDATE(), '12:30:00', '14:00:00', 4, 'CHECKED_IN', 'High chair for toddler'),
('RES-TODAY-003', 3, 4, CURDATE(), '19:00:00', '20:30:00', 4, 'BOOKED', 'Anniversary dessert plate'),
('RES-TODAY-004', 5, 7, CURDATE(), '20:00:00', '22:00:00', 7, 'BOOKED', 'Quiet private room setup'),
('RES-TODAY-005', 4, 2, CURDATE(), '18:00:00', '19:30:00', 2, 'CANCELLED', 'Rescheduled by guest'),
('RES-NEXT-001',  6, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '19:30:00', '21:30:00', 6, 'BOOKED', 'Birthday cake service at 20:30');

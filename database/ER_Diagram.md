# Entity-Relationship (ER) Diagram & Database Rules

## 1. Mermaid ER Diagram

```mermaid
erDiagram
    MENU_CATEGORIES ||--o{ MENU_ITEMS : "groups (1 to many)"
    CUSTOMERS ||--o{ RESERVATIONS : "makes (1 to many)"
    DINING_TABLES ||--o{ RESERVATIONS : "assigned to (1 to many)"

    MENU_CATEGORIES {
        BIGINT category_id PK "AUTO_INCREMENT"
        VARCHAR category_name UK "NOT NULL"
        VARCHAR description "NULLABLE"
        TINYINT active "NOT NULL DEFAULT 1"
    }

    MENU_ITEMS {
        BIGINT menu_item_id PK "AUTO_INCREMENT"
        VARCHAR item_code UK "NOT NULL"
        VARCHAR item_name "NOT NULL"
        BIGINT category_id FK "NOT NULL -> menu_categories"
        DECIMAL price "NOT NULL (> 0)"
        VARCHAR dietary_label "NOT NULL"
        VARCHAR availability_status "NOT NULL"
    }

    DINING_TABLES {
        BIGINT table_id PK "AUTO_INCREMENT"
        VARCHAR table_number UK "NOT NULL"
        INT seating_capacity "NOT NULL (>= 1)"
        VARCHAR section_name "NOT NULL"
        VARCHAR table_status "NOT NULL"
    }

    CUSTOMERS {
        BIGINT customer_id PK "AUTO_INCREMENT"
        VARCHAR customer_name "NOT NULL"
        VARCHAR phone UK "NOT NULL"
        VARCHAR email UK "NULLABLE"
        VARCHAR notes "NULLABLE"
    }

    RESERVATIONS {
        BIGINT reservation_id PK "AUTO_INCREMENT"
        VARCHAR reservation_code UK "NOT NULL"
        BIGINT customer_id FK "NOT NULL -> customers"
        BIGINT table_id FK "NOT NULL -> dining_tables"
        DATE reservation_date "NOT NULL"
        TIME start_time "NOT NULL"
        TIME end_time "NOT NULL"
        INT guest_count "NOT NULL (>= 1)"
        VARCHAR status "NOT NULL"
        VARCHAR special_request "NULLABLE"
    }
```

## 2. Relationship Summary

| Relationship | Cardinality | Optionality | Foreign Key |
| :--- | :--- | :--- | :--- |
| `menu_categories` -> `menu_items` | One-to-Many (1:N) | A category may have 0 or more items; every item must belong to 1 category. | `menu_items.category_id` |
| `customers` -> `reservations` | One-to-Many (1:N) | A customer may have 0 or more reservations; every reservation belongs to 1 customer. | `reservations.customer_id` |
| `dining_tables` -> `reservations` | One-to-Many (1:N) | A table may have 0 or more reservations across different dates/time slots; every reservation is assigned to 1 table. | `reservations.table_id` |

## 3. Documented Deletion & Status Rules

1. **Menu Categories**: Cannot be deleted while menu items belong to it (`409 Conflict`). Use the **Active/Inactive** toggle to deactivate instead, or reassign/remove items first.
2. **Menu Items**: May be deleted freely, or updated to `OUT_OF_STOCK`, `SEASONAL`, or `DISCONTINUED`.
3. **Dining Tables**: Cannot be deleted if active/future or historical reservations reference the table (`409 Conflict`). Cancel/reassign active bookings or mark the table `OUT_OF_SERVICE`.
4. **Customers**: Cannot be deleted if active/future or historical reservations reference the customer (`409 Conflict`). Cancel active bookings first.
5. **Reservations**:
   - Overlap check rejects any `BOOKED` or `CHECKED_IN` reservation on the same table & date where `existing.startTime < new.endTime AND existing.endTime > new.startTime` (`409 Conflict`).
   - Capacity check rejects `guestCount > diningTable.seatingCapacity` (`400 Bad Request`).
   - Setting status to `CANCELLED`, `COMPLETED`, or `NO_SHOW` immediately frees the table for that time interval.

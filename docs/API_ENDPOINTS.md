# REST API Reference

Base URL: `http://localhost:8080/api`

## Dashboard
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/dashboard/summary` | Counts for menu, tables, customers, today's reservations, and table statuses. |

## Menu Categories
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/menu-categories?search=&active=` | List/search menu categories |
| `GET` | `/api/menu-categories/{id}` | Get single menu category |
| `POST` | `/api/menu-categories` | Create menu category (`201 Created`) |
| `PUT` | `/api/menu-categories/{id}` | Update menu category (`200 OK`) |
| `PATCH` | `/api/menu-categories/{id}/toggle-active` | Toggle active/inactive flag |
| `DELETE` | `/api/menu-categories/{id}` | Delete category if empty (`204` or `409 Conflict`) |

## Menu Items
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/menu-items?search=&categoryId=&availabilityStatus=` | List/filter menu items |
| `GET` | `/api/menu-items/{id}` | Get menu item by ID |
| `POST` | `/api/menu-items` | Create menu item (`201 Created`) |
| `PUT` | `/api/menu-items/{id}` | Update menu item (`200 OK`) |
| `DELETE` | `/api/menu-items/{id}` | Delete menu item (`204 No Content`) |

## Dining Tables
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/dining-tables?search=&sectionName=&tableStatus=` | List/filter dining tables |
| `GET` | `/api/dining-tables/{id}` | Get dining table by ID |
| `POST` | `/api/dining-tables` | Create dining table (`201 Created`) |
| `PUT` | `/api/dining-tables/{id}` | Update dining table (`200 OK`) |
| `DELETE` | `/api/dining-tables/{id}` | Delete table if no reservations exist (`204` or `409 Conflict`) |

## Customers
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/customers?search=` | List/search customers |
| `GET` | `/api/customers/{id}` | Get customer by ID |
| `POST` | `/api/customers` | Register customer (`201 Created`) |
| `PUT` | `/api/customers/{id}` | Update customer (`200 OK`) |
| `DELETE` | `/api/customers/{id}` | Delete customer if no reservations exist (`204` or `409 Conflict`) |

## Reservations & Availability
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/reservations?date=&status=&customerId=&search=` | List/filter reservations |
| `GET` | `/api/reservations/{id}` | Get reservation by ID |
| `GET` | `/api/reservations/availability?date=YYYY-MM-DD&startTime=HH:mm&endTime=HH:mm&guestCount=2` | Check table availability for a date/time interval |
| `POST` | `/api/reservations` | Create reservation with capacity & overlap checks (`201`, `400`, or `409`) |
| `PUT` | `/api/reservations/{id}` | Update reservation with capacity & overlap checks |
| `PATCH` | `/api/reservations/{id}/status?status=CHECKED_IN|CANCELLED|COMPLETED|BOOKED|NO_SHOW` | Quick status transition (check-in, cancel, complete) |
| `DELETE` | `/api/reservations/{id}` | Delete reservation (`204 No Content`) |

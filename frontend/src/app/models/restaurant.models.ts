export type DietaryLabel = 'VEG' | 'NON_VEG' | 'VEGAN' | 'GLUTEN_FREE' | 'EGGETARIAN';
export type AvailabilityStatus = 'AVAILABLE' | 'OUT_OF_STOCK' | 'SEASONAL' | 'DISCONTINUED';
export type TableStatus = 'AVAILABLE' | 'RESERVED' | 'OCCUPIED' | 'OUT_OF_SERVICE';
export type ReservationStatus = 'BOOKED' | 'CHECKED_IN' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW';

export interface MenuCategory {
  categoryId: number;
  categoryName: string;
  description: string | null;
  active: boolean;
  itemCount: number;
}

export interface MenuCategoryRequest {
  categoryName: string;
  description: string | null;
  active: boolean;
}

export interface MenuItem {
  menuItemId: number;
  itemCode: string;
  itemName: string;
  categoryId: number;
  categoryName: string;
  price: number;
  dietaryLabel: DietaryLabel;
  availabilityStatus: AvailabilityStatus;
}

export interface MenuItemRequest {
  itemCode: string;
  itemName: string;
  categoryId: number;
  price: number;
  dietaryLabel: DietaryLabel;
  availabilityStatus: AvailabilityStatus;
}

export interface DiningTable {
  tableId: number;
  tableNumber: string;
  seatingCapacity: number;
  sectionName: string;
  tableStatus: TableStatus;
  activeReservationCount: number;
}

export interface DiningTableRequest {
  tableNumber: string;
  seatingCapacity: number;
  sectionName: string;
  tableStatus: TableStatus;
}

export interface Customer {
  customerId: number;
  customerName: string;
  phone: string;
  email: string | null;
  notes: string | null;
  totalReservations: number;
  upcomingReservations: number;
}

export interface CustomerRequest {
  customerName: string;
  phone: string;
  email: string | null;
  notes: string | null;
}

export interface Reservation {
  reservationId: number;
  reservationCode: string;
  customerId: number;
  customerName: string;
  customerPhone: string;
  tableId: number;
  tableNumber: string;
  sectionName: string;
  tableCapacity: number;
  reservationDate: string;
  startTime: string;
  endTime: string;
  guestCount: number;
  status: ReservationStatus;
  specialRequest: string | null;
}

export interface ReservationRequest {
  reservationCode?: string | null;
  customerId: number;
  tableId: number;
  reservationDate: string;
  startTime: string;
  endTime: string;
  guestCount: number;
  status?: ReservationStatus;
  specialRequest?: string | null;
}

export interface TableAvailability {
  tableId: number;
  tableNumber: string;
  seatingCapacity: number;
  sectionName: string;
  tableStatus: TableStatus;
  availableForSlot: boolean;
  reason: string;
}

export interface DashboardSummary {
  today: string;
  totalCategories: number;
  activeCategories: number;
  totalMenuItems: number;
  availableMenuItems: number;
  totalTables: number;
  availableTables: number;
  occupiedTables: number;
  reservedTables: number;
  outOfServiceTables: number;
  totalCustomers: number;
  todayReservationsCount: number;
  todayBookedCount: number;
  todayCheckedInCount: number;
  todayCompletedCount: number;
  todayCancelledCount: number;
  upcomingReservationsCount: number;
  tables: DiningTable[];
  todayReservations: Reservation[];
}

export interface ApiErrorResponse {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  path?: string;
  fieldErrors?: Record<string, string> | null;
}

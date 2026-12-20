import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { MenuCategoriesComponent } from './pages/menu-categories/menu-categories.component';
import { MenuItemsComponent } from './pages/menu-items/menu-items.component';
import { DiningTablesComponent } from './pages/dining-tables/dining-tables.component';
import { CustomersComponent } from './pages/customers/customers.component';
import { ReservationsComponent } from './pages/reservations/reservations.component';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent, title: 'Dashboard | TableCraft' },
  { path: 'menu-categories', component: MenuCategoriesComponent, title: 'Menu Categories | TableCraft' },
  { path: 'menu-items', component: MenuItemsComponent, title: 'Menu Items | TableCraft' },
  { path: 'dining-tables', component: DiningTablesComponent, title: 'Dining Tables | TableCraft' },
  { path: 'customers', component: CustomersComponent, title: 'Customers | TableCraft' },
  { path: 'reservations', component: ReservationsComponent, title: 'Reservations | TableCraft' },
  { path: '**', redirectTo: 'dashboard' }
];

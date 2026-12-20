import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { CustomerService } from '../../services/customer.service';
import { ReservationService } from '../../services/reservation.service';
import { Customer, Reservation } from '../../models/restaurant.models';
import { extractApiErrorMessage, formatTimeShort } from '../../services/api-error.util';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog/confirm-dialog.component';
import { AlertBannerComponent } from '../../shared/alert-banner/alert-banner.component';

@Component({
  selector: 'app-customers',
  imports: [ReactiveFormsModule, FormsModule, StatusBadgeComponent, ConfirmDialogComponent, AlertBannerComponent],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  private readonly customerService = inject(CustomerService);
  private readonly reservationService = inject(ReservationService);
  private readonly fb = inject(FormBuilder);

  readonly customers = signal<Customer[]>([]);
  readonly loading = signal<boolean>(false);
  readonly saving = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  searchTerm = '';

  readonly showFormModal = signal<boolean>(false);
  readonly editingId = signal<number | null>(null);
  readonly detailCustomer = signal<Customer | null>(null);
  readonly customerHistory = signal<Reservation[]>([]);
  readonly deleteTarget = signal<Customer | null>(null);
  readonly formatTime = formatTimeShort;

  readonly form = this.fb.nonNullable.group({
    customerName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9+\-\s()]{7,20}$/)]],
    email: ['', [Validators.email, Validators.maxLength(150)]],
    notes: ['', [Validators.maxLength(500)]]
  });

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading.set(true);
    this.error.set(null);
    this.customerService.getAll(this.searchTerm).subscribe({
      next: (data) => {
        this.customers.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(extractApiErrorMessage(err));
        this.loading.set(false);
      }
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.reset({ customerName: '', phone: '', email: '', notes: '' });
    this.showFormModal.set(true);
  }

  openEdit(customer: Customer): void {
    this.editingId.set(customer.customerId);
    this.form.reset({
      customerName: customer.customerName,
      phone: customer.phone,
      email: customer.email ?? '',
      notes: customer.notes ?? ''
    });
    this.showFormModal.set(true);
  }

  openDetail(customer: Customer): void {
    this.detailCustomer.set(customer);
    this.customerHistory.set([]);
    this.reservationService.getAll({ customerId: customer.customerId }).subscribe({
      next: (list) => this.customerHistory.set(list),
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }

  submitForm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    const raw = this.form.getRawValue();
    const payload = {
      customerName: raw.customerName.trim(),
      phone: raw.phone.trim(),
      email: raw.email.trim() || null,
      notes: raw.notes.trim() || null
    };

    const id = this.editingId();
    const req$ = id ? this.customerService.update(id, payload) : this.customerService.create(payload);
    req$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showFormModal.set(false);
        this.success.set(`Guest "${saved.customerName}" ${id ? 'updated' : 'registered'} successfully.`);
        this.loadCustomers();
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(extractApiErrorMessage(err));
      }
    });
  }

  confirmDelete(): void {
    const target = this.deleteTarget();
    if (!target) return;
    this.deleteTarget.set(null);
    this.error.set(null);
    this.customerService.delete(target.customerId).subscribe({
      next: () => {
        this.success.set(`Customer "${target.customerName}" deleted.`);
        this.loadCustomers();
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }
}

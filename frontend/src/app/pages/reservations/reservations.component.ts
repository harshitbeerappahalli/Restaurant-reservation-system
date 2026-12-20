import { Component, OnInit, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, FormsModule, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ReservationService } from '../../services/reservation.service';
import { CustomerService } from '../../services/customer.service';
import { DiningTableService } from '../../services/dining-table.service';
import {
  Customer,
  DiningTable,
  Reservation,
  ReservationStatus,
  TableAvailability
} from '../../models/restaurant.models';
import { extractApiErrorMessage, formatTimeShort, getTodayIsoDate } from '../../services/api-error.util';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog/confirm-dialog.component';
import { AlertBannerComponent } from '../../shared/alert-banner/alert-banner.component';

function timeRangeValidator(group: AbstractControl): ValidationErrors | null {
  const start = group.get('startTime')?.value;
  const end = group.get('endTime')?.value;
  if (start && end && end <= start) {
    return { invalidTimeRange: true };
  }
  return null;
}

@Component({
  selector: 'app-reservations',
  imports: [ReactiveFormsModule, FormsModule, StatusBadgeComponent, ConfirmDialogComponent, AlertBannerComponent],
  templateUrl: './reservations.component.html'
})
export class ReservationsComponent implements OnInit {
  private readonly reservationService = inject(ReservationService);
  private readonly customerService = inject(CustomerService);
  private readonly tableService = inject(DiningTableService);
  private readonly fb = inject(FormBuilder);

  readonly reservations = signal<Reservation[]>([]);
  readonly customers = signal<Customer[]>([]);
  readonly tables = signal<DiningTable[]>([]);
  readonly availabilityResults = signal<TableAvailability[]>([]);
  readonly availabilityChecked = signal<boolean>(false);

  readonly loading = signal<boolean>(false);
  readonly checkingAvailability = signal<boolean>(false);
  readonly saving = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly statusOptions: ReservationStatus[] = ['BOOKED', 'CHECKED_IN', 'COMPLETED', 'CANCELLED', 'NO_SHOW'];
  readonly formatTime = formatTimeShort;

  // List filters
  filterDate = '';
  filterStatus: ReservationStatus | '' = '';
  filterSearch = '';

  // Availability checker inputs
  availDate = getTodayIsoDate();
  availStartTime = '19:00';
  availEndTime = '20:30';
  availGuestCount = 2;

  // Modals
  readonly showFormModal = signal<boolean>(false);
  readonly editingId = signal<number | null>(null);
  readonly detailReservation = signal<Reservation | null>(null);
  readonly deleteTarget = signal<Reservation | null>(null);

  readonly form = this.fb.nonNullable.group(
    {
      reservationCode: ['', [Validators.maxLength(30)]],
      customerId: [0, [Validators.required, Validators.min(1)]],
      tableId: [0, [Validators.required, Validators.min(1)]],
      reservationDate: [getTodayIsoDate(), [Validators.required]],
      startTime: ['19:00', [Validators.required]],
      endTime: ['20:30', [Validators.required]],
      guestCount: [2, [Validators.required, Validators.min(1), Validators.max(30)]],
      status: ['BOOKED' as ReservationStatus, [Validators.required]],
      specialRequest: ['', [Validators.maxLength(500)]]
    },
    { validators: timeRangeValidator }
  );

  ngOnInit(): void {
    this.loadMasterData();
    this.loadReservations();
  }

  loadMasterData(): void {
    this.customerService.getAll().subscribe({
      next: (data) => this.customers.set(data),
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
    this.tableService.getAll().subscribe({
      next: (data) => this.tables.set(data),
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }

  loadReservations(): void {
    this.loading.set(true);
    this.error.set(null);
    this.reservationService
      .getAll({
        date: this.filterDate || undefined,
        status: this.filterStatus || undefined,
        search: this.filterSearch || undefined
      })
      .subscribe({
        next: (data) => {
          this.reservations.set(data);
          this.loading.set(false);
        },
        error: (err) => {
          this.error.set(extractApiErrorMessage(err));
          this.loading.set(false);
        }
      });
  }

  filterToday(): void {
    this.filterDate = getTodayIsoDate();
    this.loadReservations();
  }

  resetFilters(): void {
    this.filterDate = '';
    this.filterStatus = '';
    this.filterSearch = '';
    this.loadReservations();
  }

  runAvailabilityCheck(): void {
    if (!this.availDate || !this.availStartTime || !this.availEndTime) {
      this.error.set('Please select date, start time, and end time to check availability.');
      return;
    }
    this.checkingAvailability.set(true);
    this.error.set(null);
    this.reservationService
      .checkAvailability(this.availDate, this.availStartTime, this.availEndTime, this.availGuestCount)
      .subscribe({
        next: (results) => {
          this.availabilityResults.set(results);
          this.availabilityChecked.set(true);
          this.checkingAvailability.set(false);
        },
        error: (err) => {
          this.error.set(extractApiErrorMessage(err));
          this.checkingAvailability.set(false);
        }
      });
  }

  bookAvailableTable(slot: TableAvailability): void {
    this.editingId.set(null);
    this.form.reset({
      reservationCode: '',
      customerId: this.customers()[0]?.customerId ?? 0,
      tableId: slot.tableId,
      reservationDate: this.availDate,
      startTime: this.availStartTime,
      endTime: this.availEndTime,
      guestCount: this.availGuestCount,
      status: 'BOOKED',
      specialRequest: ''
    });
    this.showFormModal.set(true);
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.reset({
      reservationCode: '',
      customerId: this.customers()[0]?.customerId ?? 0,
      tableId: this.tables()[0]?.tableId ?? 0,
      reservationDate: getTodayIsoDate(),
      startTime: '19:00',
      endTime: '20:30',
      guestCount: 2,
      status: 'BOOKED',
      specialRequest: ''
    });
    this.showFormModal.set(true);
  }

  openEdit(r: Reservation): void {
    this.editingId.set(r.reservationId);
    this.form.reset({
      reservationCode: r.reservationCode,
      customerId: r.customerId,
      tableId: r.tableId,
      reservationDate: r.reservationDate,
      startTime: formatTimeShort(r.startTime),
      endTime: formatTimeShort(r.endTime),
      guestCount: r.guestCount,
      status: r.status,
      specialRequest: r.specialRequest ?? ''
    });
    this.showFormModal.set(true);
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
      reservationCode: raw.reservationCode.trim() || null,
      customerId: Number(raw.customerId),
      tableId: Number(raw.tableId),
      reservationDate: raw.reservationDate,
      startTime: raw.startTime,
      endTime: raw.endTime,
      guestCount: Number(raw.guestCount),
      status: raw.status,
      specialRequest: raw.specialRequest.trim() || null
    };

    const id = this.editingId();
    const req$ = id ? this.reservationService.update(id, payload) : this.reservationService.create(payload);
    req$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showFormModal.set(false);
        this.success.set(
          `Reservation ${saved.reservationCode} for Table ${saved.tableNumber} ${id ? 'updated' : 'confirmed'}.`
        );
        this.loadReservations();
        if (this.availabilityChecked()) {
          this.runAvailabilityCheck();
        }
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(extractApiErrorMessage(err));
      }
    });
  }

  updateStatus(r: Reservation, status: ReservationStatus): void {
    this.error.set(null);
    this.reservationService.updateStatus(r.reservationId, status).subscribe({
      next: (updated) => {
        this.success.set(`Reservation ${updated.reservationCode} marked as ${updated.status.replace('_', ' ')}.`);
        this.loadReservations();
        if (this.availabilityChecked()) {
          this.runAvailabilityCheck();
        }
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }

  confirmDelete(): void {
    const target = this.deleteTarget();
    if (!target) return;
    this.deleteTarget.set(null);
    this.reservationService.delete(target.reservationId).subscribe({
      next: () => {
        this.success.set(`Reservation ${target.reservationCode} deleted.`);
        this.loadReservations();
        if (this.availabilityChecked()) {
          this.runAvailabilityCheck();
        }
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }
}

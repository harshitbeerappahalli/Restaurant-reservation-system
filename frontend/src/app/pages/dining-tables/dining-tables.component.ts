import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { DiningTableService } from '../../services/dining-table.service';
import { DiningTable, TableStatus } from '../../models/restaurant.models';
import { extractApiErrorMessage } from '../../services/api-error.util';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog/confirm-dialog.component';
import { AlertBannerComponent } from '../../shared/alert-banner/alert-banner.component';

@Component({
  selector: 'app-dining-tables',
  imports: [ReactiveFormsModule, FormsModule, StatusBadgeComponent, ConfirmDialogComponent, AlertBannerComponent],
  templateUrl: './dining-tables.component.html'
})
export class DiningTablesComponent implements OnInit {
  private readonly tableService = inject(DiningTableService);
  private readonly fb = inject(FormBuilder);

  readonly tables = signal<DiningTable[]>([]);
  readonly loading = signal<boolean>(false);
  readonly saving = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly statusOptions: TableStatus[] = ['AVAILABLE', 'RESERVED', 'OCCUPIED', 'OUT_OF_SERVICE'];

  searchTerm = '';
  statusFilter: TableStatus | '' = '';

  readonly showFormModal = signal<boolean>(false);
  readonly editingId = signal<number | null>(null);
  readonly detailTable = signal<DiningTable | null>(null);
  readonly deleteTarget = signal<DiningTable | null>(null);

  readonly form = this.fb.nonNullable.group({
    tableNumber: ['', [Validators.required, Validators.maxLength(20)]],
    seatingCapacity: [4, [Validators.required, Validators.min(1), Validators.max(30)]],
    sectionName: ['Main Hall', [Validators.required, Validators.minLength(2), Validators.maxLength(60)]],
    tableStatus: ['AVAILABLE' as TableStatus, [Validators.required]]
  });

  ngOnInit(): void {
    this.loadTables();
  }

  loadTables(): void {
    this.loading.set(true);
    this.error.set(null);
    this.tableService.getAll(this.searchTerm, undefined, this.statusFilter).subscribe({
      next: (data) => {
        this.tables.set(data);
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
    this.form.reset({
      tableNumber: '',
      seatingCapacity: 4,
      sectionName: 'Main Hall',
      tableStatus: 'AVAILABLE'
    });
    this.showFormModal.set(true);
  }

  openEdit(table: DiningTable): void {
    this.editingId.set(table.tableId);
    this.form.reset({
      tableNumber: table.tableNumber,
      seatingCapacity: table.seatingCapacity,
      sectionName: table.sectionName,
      tableStatus: table.tableStatus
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
      tableNumber: raw.tableNumber.trim().toUpperCase(),
      seatingCapacity: Number(raw.seatingCapacity),
      sectionName: raw.sectionName.trim(),
      tableStatus: raw.tableStatus
    };

    const id = this.editingId();
    const req$ = id ? this.tableService.update(id, payload) : this.tableService.create(payload);
    req$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showFormModal.set(false);
        this.success.set(`Dining table ${saved.tableNumber} ${id ? 'updated' : 'created'}.`);
        this.loadTables();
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
    this.tableService.delete(target.tableId).subscribe({
      next: () => {
        this.success.set(`Dining table ${target.tableNumber} deleted.`);
        this.loadTables();
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }
}

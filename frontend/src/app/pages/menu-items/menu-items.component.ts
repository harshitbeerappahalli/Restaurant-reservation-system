import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MenuItemService } from '../../services/menu-item.service';
import { MenuCategoryService } from '../../services/menu-category.service';
import { AvailabilityStatus, DietaryLabel, MenuCategory, MenuItem } from '../../models/restaurant.models';
import { extractApiErrorMessage } from '../../services/api-error.util';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog/confirm-dialog.component';
import { AlertBannerComponent } from '../../shared/alert-banner/alert-banner.component';

@Component({
  selector: 'app-menu-items',
  imports: [ReactiveFormsModule, FormsModule, DecimalPipe, StatusBadgeComponent, ConfirmDialogComponent, AlertBannerComponent],
  templateUrl: './menu-items.component.html'
})
export class MenuItemsComponent implements OnInit {
  private readonly menuItemService = inject(MenuItemService);
  private readonly categoryService = inject(MenuCategoryService);
  private readonly fb = inject(FormBuilder);

  readonly items = signal<MenuItem[]>([]);
  readonly categories = signal<MenuCategory[]>([]);
  readonly loading = signal<boolean>(false);
  readonly saving = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly dietaryOptions: DietaryLabel[] = ['VEG', 'NON_VEG', 'VEGAN', 'GLUTEN_FREE', 'EGGETARIAN'];
  readonly availabilityOptions: AvailabilityStatus[] = ['AVAILABLE', 'OUT_OF_STOCK', 'SEASONAL', 'DISCONTINUED'];

  searchTerm = '';
  selectedCategoryId: number | null = null;
  selectedStatus: AvailabilityStatus | '' = '';

  readonly showFormModal = signal<boolean>(false);
  readonly editingId = signal<number | null>(null);
  readonly detailItem = signal<MenuItem | null>(null);
  readonly deleteTarget = signal<MenuItem | null>(null);

  readonly form = this.fb.nonNullable.group({
    itemCode: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(30), Validators.pattern(/^[A-Za-z0-9_-]+$/)]],
    itemName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    categoryId: [0, [Validators.required, Validators.min(1)]],
    price: [0, [Validators.required, Validators.min(0.01)]],
    dietaryLabel: ['VEG' as DietaryLabel, [Validators.required]],
    availabilityStatus: ['AVAILABLE' as AvailabilityStatus, [Validators.required]]
  });

  ngOnInit(): void {
    this.loadCategories();
    this.loadItems();
  }

  loadCategories(): void {
    this.categoryService.getAll().subscribe({
      next: (data) => this.categories.set(data),
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }

  loadItems(): void {
    this.loading.set(true);
    this.error.set(null);
    this.menuItemService.getAll(this.searchTerm, this.selectedCategoryId, this.selectedStatus).subscribe({
      next: (data) => {
        this.items.set(data);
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
    const defaultCat = this.categories()[0]?.categoryId ?? 0;
    this.form.reset({
      itemCode: '',
      itemName: '',
      categoryId: defaultCat,
      price: 150,
      dietaryLabel: 'VEG',
      availabilityStatus: 'AVAILABLE'
    });
    this.showFormModal.set(true);
  }

  openEdit(item: MenuItem): void {
    this.editingId.set(item.menuItemId);
    this.form.reset({
      itemCode: item.itemCode,
      itemName: item.itemName,
      categoryId: item.categoryId,
      price: item.price,
      dietaryLabel: item.dietaryLabel,
      availabilityStatus: item.availabilityStatus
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
      itemCode: raw.itemCode.trim().toUpperCase(),
      itemName: raw.itemName.trim(),
      categoryId: Number(raw.categoryId),
      price: Number(raw.price),
      dietaryLabel: raw.dietaryLabel,
      availabilityStatus: raw.availabilityStatus
    };

    const id = this.editingId();
    const req$ = id ? this.menuItemService.update(id, payload) : this.menuItemService.create(payload);
    req$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showFormModal.set(false);
        this.success.set(`Menu item "${saved.itemName}" (${saved.itemCode}) ${id ? 'updated' : 'created'}.`);
        this.loadItems();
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
    this.menuItemService.delete(target.menuItemId).subscribe({
      next: () => {
        this.success.set(`Menu item "${target.itemName}" deleted.`);
        this.loadItems();
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }
}

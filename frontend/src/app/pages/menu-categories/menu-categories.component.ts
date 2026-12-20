import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MenuCategoryService } from '../../services/menu-category.service';
import { MenuCategory } from '../../models/restaurant.models';
import { extractApiErrorMessage } from '../../services/api-error.util';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog/confirm-dialog.component';
import { AlertBannerComponent } from '../../shared/alert-banner/alert-banner.component';

@Component({
  selector: 'app-menu-categories',
  imports: [ReactiveFormsModule, FormsModule, StatusBadgeComponent, ConfirmDialogComponent, AlertBannerComponent],
  templateUrl: './menu-categories.component.html'
})
export class MenuCategoriesComponent implements OnInit {
  private readonly categoryService = inject(MenuCategoryService);
  private readonly fb = inject(FormBuilder);

  readonly categories = signal<MenuCategory[]>([]);
  readonly loading = signal<boolean>(false);
  readonly saving = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  searchTerm = '';
  activeFilter: '' | 'true' | 'false' = '';

  readonly showFormModal = signal<boolean>(false);
  readonly editingId = signal<number | null>(null);
  readonly detailCategory = signal<MenuCategory | null>(null);
  readonly deleteTarget = signal<MenuCategory | null>(null);

  readonly form = this.fb.nonNullable.group({
    categoryName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    description: ['', [Validators.maxLength(500)]],
    active: [true, [Validators.required]]
  });

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
    this.loading.set(true);
    this.error.set(null);
    const activeParam = this.activeFilter === '' ? null : this.activeFilter === 'true';
    this.categoryService.getAll(this.searchTerm, activeParam).subscribe({
      next: (data) => {
        this.categories.set(data);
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
    this.form.reset({ categoryName: '', description: '', active: true });
    this.showFormModal.set(true);
  }

  openEdit(cat: MenuCategory): void {
    this.editingId.set(cat.categoryId);
    this.form.reset({
      categoryName: cat.categoryName,
      description: cat.description ?? '',
      active: cat.active
    });
    this.showFormModal.set(true);
  }

  closeForm(): void {
    this.showFormModal.set(false);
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
      categoryName: raw.categoryName.trim(),
      description: raw.description.trim() || null,
      active: raw.active
    };

    const id = this.editingId();
    const request$ = id ? this.categoryService.update(id, payload) : this.categoryService.create(payload);

    request$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showFormModal.set(false);
        this.success.set(`Menu category "${saved.categoryName}" ${id ? 'updated' : 'created'} successfully.`);
        this.loadCategories();
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(extractApiErrorMessage(err));
      }
    });
  }

  toggleActive(cat: MenuCategory): void {
    this.error.set(null);
    this.categoryService.toggleActive(cat.categoryId).subscribe({
      next: (updated) => {
        this.success.set(`Category "${updated.categoryName}" is now ${updated.active ? 'ACTIVE' : 'INACTIVE'}.`);
        this.loadCategories();
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }

  confirmDelete(): void {
    const target = this.deleteTarget();
    if (!target) return;
    this.deleteTarget.set(null);
    this.error.set(null);
    this.categoryService.delete(target.categoryId).subscribe({
      next: () => {
        this.success.set(`Category "${target.categoryName}" deleted.`);
        this.loadCategories();
      },
      error: (err) => this.error.set(extractApiErrorMessage(err))
    });
  }
}

import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  template: `<span class="badge rounded-pill px-2 py-1 fw-medium" [class]="badgeClass()">{{ displayLabel() }}</span>`
})
export class StatusBadgeComponent {
  readonly status = input.required<string>();

  readonly displayLabel = computed(() => this.status().replaceAll('_', ' '));

  readonly badgeClass = computed(() => {
    switch (this.status()) {
      case 'AVAILABLE':
      case 'ACTIVE':
      case 'COMPLETED':
      case 'VEG':
        return 'text-bg-success';
      case 'VEGAN':
      case 'GLUTEN_FREE':
        return 'bg-success-subtle text-success-emphasis border border-success-subtle';
      case 'BOOKED':
      case 'RESERVED':
      case 'SEASONAL':
        return 'text-bg-primary';
      case 'CHECKED_IN':
      case 'OCCUPIED':
      case 'EGGETARIAN':
        return 'text-bg-warning';
      case 'CANCELLED':
      case 'OUT_OF_STOCK':
      case 'OUT_OF_SERVICE':
      case 'DISCONTINUED':
      case 'INACTIVE':
      case 'NO_SHOW':
      case 'NON_VEG':
        return 'text-bg-danger';
      default:
        return 'text-bg-secondary';
    }
  });
}

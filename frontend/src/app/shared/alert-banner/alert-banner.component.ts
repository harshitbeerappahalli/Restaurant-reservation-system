import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-alert-banner',
  template: `
    @if (errorMessage()) {
      <div class="alert alert-danger d-flex justify-content-between align-items-start gap-2 shadow-sm" role="alert">
        <div>
          <i class="bi bi-exclamation-octagon-fill me-2"></i>
          <strong>Error:</strong> {{ errorMessage() }}
        </div>
        <button type="button" class="btn-close" aria-label="Close" (click)="clearError.emit()"></button>
      </div>
    }
    @if (successMessage()) {
      <div class="alert alert-success d-flex justify-content-between align-items-start gap-2 shadow-sm" role="alert">
        <div>
          <i class="bi bi-check-circle-fill me-2"></i>
          {{ successMessage() }}
        </div>
        <button type="button" class="btn-close" aria-label="Close" (click)="clearSuccess.emit()"></button>
      </div>
    }
  `
})
export class AlertBannerComponent {
  readonly errorMessage = input<string | null>(null);
  readonly successMessage = input<string | null>(null);

  readonly clearError = output<void>();
  readonly clearSuccess = output<void>();
}

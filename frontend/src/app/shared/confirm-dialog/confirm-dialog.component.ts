import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-confirm-dialog',
  template: `
    @if (open()) {
      <div class="modal-backdrop-custom" (click)="cancelled.emit()">
        <div class="modal-panel-custom p-4" style="max-width: 440px" (click)="$event.stopPropagation()">
          <div class="d-flex align-items-center gap-2 mb-2">
            <i class="bi bi-exclamation-triangle-fill text-danger fs-4"></i>
            <h5 class="mb-0 fw-bold">{{ title() }}</h5>
          </div>
          <p class="text-secondary mb-4">{{ message() }}</p>
          <div class="d-flex justify-content-end gap-2">
            <button type="button" class="btn btn-outline-secondary" (click)="cancelled.emit()">Cancel</button>
            <button type="button" class="btn" [class]="confirmBtnClass()" (click)="confirmed.emit()">
              {{ confirmLabel() }}
            </button>
          </div>
        </div>
      </div>
    }
  `
})
export class ConfirmDialogComponent {
  readonly open = input<boolean>(false);
  readonly title = input<string>('Confirm Action');
  readonly message = input<string>('Are you sure you want to proceed?');
  readonly confirmLabel = input<string>('Confirm');
  readonly confirmBtnClass = input<string>('btn-danger');

  readonly confirmed = output<void>();
  readonly cancelled = output<void>();
}

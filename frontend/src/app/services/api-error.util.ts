import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorResponse } from '../models/restaurant.models';

export function extractApiErrorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Cannot reach the Spring Boot backend at http://localhost:8080. Please verify the backend server is running.';
    }
    const body = err.error as ApiErrorResponse | null;
    if (body && typeof body === 'object') {
      if (body.fieldErrors && Object.keys(body.fieldErrors).length > 0) {
        const details = Object.entries(body.fieldErrors)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(' | ');
        return `${body.message || 'Validation failed'} (${details})`;
      }
      if (body.message) {
        return body.message;
      }
    }
    return `Request failed with status ${err.status}: ${err.statusText || 'Error'}`;
  }
  return 'An unexpected error occurred. Please try again.';
}

export function formatTimeShort(timeValue: string | null | undefined): string {
  if (!timeValue) return '';
  return timeValue.length >= 5 ? timeValue.substring(0, 5) : timeValue;
}

export function getTodayIsoDate(): string {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

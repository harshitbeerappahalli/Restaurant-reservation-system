import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardService } from '../../services/dashboard.service';
import { ReservationService } from '../../services/reservation.service';
import { DashboardSummary, ReservationStatus } from '../../models/restaurant.models';
import { extractApiErrorMessage, formatTimeShort } from '../../services/api-error.util';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner/alert-banner.component';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, StatusBadgeComponent, AlertBannerComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  private readonly reservationService = inject(ReservationService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly loading = signal<boolean>(true);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly formatTime = formatTimeShort;

  ngOnInit(): void {
    this.loadSummary();
  }

  loadSummary(): void {
    this.loading.set(true);
    this.error.set(null);
    this.dashboardService.getSummary().subscribe({
      next: (data) => {
        this.summary.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(extractApiErrorMessage(err));
        this.loading.set(false);
      }
    });
  }

  changeStatus(reservationId: number, status: ReservationStatus): void {
    this.error.set(null);
    this.reservationService.updateStatus(reservationId, status).subscribe({
      next: (updated) => {
        this.success.set(`Reservation ${updated.reservationCode} updated to ${updated.status.replace('_', ' ')}.`);
        this.loadSummary();
      },
      error: (err) => {
        this.error.set(extractApiErrorMessage(err));
      }
    });
  }
}

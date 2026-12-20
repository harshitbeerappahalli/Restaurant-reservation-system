import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Reservation,
  ReservationRequest,
  ReservationStatus,
  TableAvailability
} from '../models/restaurant.models';

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/reservations`;

  getAll(filters?: {
    date?: string;
    status?: ReservationStatus | '';
    customerId?: number | null;
    search?: string;
  }): Observable<Reservation[]> {
    let params = new HttpParams();
    if (filters?.date) params = params.set('date', filters.date);
    if (filters?.status) params = params.set('status', filters.status);
    if (filters?.customerId) params = params.set('customerId', String(filters.customerId));
    if (filters?.search && filters.search.trim()) params = params.set('search', filters.search.trim());
    return this.http.get<Reservation[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Reservation> {
    return this.http.get<Reservation>(`${this.baseUrl}/${id}`);
  }

  checkAvailability(
    date: string,
    startTime: string,
    endTime: string,
    guestCount: number,
    excludeReservationId?: number | null
  ): Observable<TableAvailability[]> {
    let params = new HttpParams()
      .set('date', date)
      .set('startTime', startTime)
      .set('endTime', endTime)
      .set('guestCount', String(guestCount));
    if (excludeReservationId) {
      params = params.set('excludeReservationId', String(excludeReservationId));
    }
    return this.http.get<TableAvailability[]>(`${this.baseUrl}/availability`, { params });
  }

  create(payload: ReservationRequest): Observable<Reservation> {
    return this.http.post<Reservation>(this.baseUrl, payload);
  }

  update(id: number, payload: ReservationRequest): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.baseUrl}/${id}`, payload);
  }

  updateStatus(id: number, status: ReservationStatus): Observable<Reservation> {
    const params = new HttpParams().set('status', status);
    return this.http.patch<Reservation>(`${this.baseUrl}/${id}/status`, {}, { params });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}

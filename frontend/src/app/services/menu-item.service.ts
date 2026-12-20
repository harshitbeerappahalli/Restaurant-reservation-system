import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AvailabilityStatus, MenuItem, MenuItemRequest } from '../models/restaurant.models';

@Injectable({ providedIn: 'root' })
export class MenuItemService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/menu-items`;

  getAll(search?: string, categoryId?: number | null, availabilityStatus?: AvailabilityStatus | ''): Observable<MenuItem[]> {
    let params = new HttpParams();
    if (search && search.trim()) params = params.set('search', search.trim());
    if (categoryId) params = params.set('categoryId', String(categoryId));
    if (availabilityStatus) params = params.set('availabilityStatus', availabilityStatus);
    return this.http.get<MenuItem[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<MenuItem> {
    return this.http.get<MenuItem>(`${this.baseUrl}/${id}`);
  }

  create(payload: MenuItemRequest): Observable<MenuItem> {
    return this.http.post<MenuItem>(this.baseUrl, payload);
  }

  update(id: number, payload: MenuItemRequest): Observable<MenuItem> {
    return this.http.put<MenuItem>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}

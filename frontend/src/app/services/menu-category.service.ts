import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { MenuCategory, MenuCategoryRequest } from '../models/restaurant.models';

@Injectable({ providedIn: 'root' })
export class MenuCategoryService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/menu-categories`;

  getAll(search?: string, active?: boolean | null): Observable<MenuCategory[]> {
    let params = new HttpParams();
    if (search && search.trim()) params = params.set('search', search.trim());
    if (active !== null && active !== undefined) params = params.set('active', String(active));
    return this.http.get<MenuCategory[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<MenuCategory> {
    return this.http.get<MenuCategory>(`${this.baseUrl}/${id}`);
  }

  create(payload: MenuCategoryRequest): Observable<MenuCategory> {
    return this.http.post<MenuCategory>(this.baseUrl, payload);
  }

  update(id: number, payload: MenuCategoryRequest): Observable<MenuCategory> {
    return this.http.put<MenuCategory>(`${this.baseUrl}/${id}`, payload);
  }

  toggleActive(id: number): Observable<MenuCategory> {
    return this.http.patch<MenuCategory>(`${this.baseUrl}/${id}/toggle-active`, {});
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}

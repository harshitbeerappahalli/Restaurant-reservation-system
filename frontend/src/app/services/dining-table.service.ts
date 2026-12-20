import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { DiningTable, DiningTableRequest, TableStatus } from '../models/restaurant.models';

@Injectable({ providedIn: 'root' })
export class DiningTableService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/dining-tables`;

  getAll(search?: string, sectionName?: string, tableStatus?: TableStatus | ''): Observable<DiningTable[]> {
    let params = new HttpParams();
    if (search && search.trim()) params = params.set('search', search.trim());
    if (sectionName && sectionName.trim()) params = params.set('sectionName', sectionName.trim());
    if (tableStatus) params = params.set('tableStatus', tableStatus);
    return this.http.get<DiningTable[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<DiningTable> {
    return this.http.get<DiningTable>(`${this.baseUrl}/${id}`);
  }

  create(payload: DiningTableRequest): Observable<DiningTable> {
    return this.http.post<DiningTable>(this.baseUrl, payload);
  }

  update(id: number, payload: DiningTableRequest): Observable<DiningTable> {
    return this.http.put<DiningTable>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}

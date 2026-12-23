import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApplicationRequest, ProductApplication } from '../models/application.model';

@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private http = inject(HttpClient);
  private readonly baseUrl = '/api/v1/applications';

  list(customerDocument?: string): Observable<ProductApplication[]> {
    let params = new HttpParams();
    if (customerDocument?.trim()) {
      params = params.set('customerDocument', customerDocument.trim());
    }
    return this.http.get<ProductApplication[]>(this.baseUrl, { params });
  }

  getById(id: string): Observable<ProductApplication> {
    return this.http.get<ProductApplication>(`${this.baseUrl}/${id}`);
  }

  create(payload: ApplicationRequest): Observable<ProductApplication> {
    return this.http.post<ProductApplication>(this.baseUrl, payload);
  }

  approve(id: string): Observable<ProductApplication> {
    return this.http.patch<ProductApplication>(`${this.baseUrl}/${id}/approve`, {});
  }
}
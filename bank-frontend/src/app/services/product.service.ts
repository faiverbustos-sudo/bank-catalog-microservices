import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Product, ProductFilter } from '../models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private http = inject(HttpClient);
  private readonly baseUrl = '/api/v1/products';

  list(filter: ProductFilter = {}): Observable<any> {
    let params = new HttpParams()
      .set('page', (filter.page ?? 0).toString())
      .set('size', (filter.size ?? 10).toString());

    if (filter.type) params = params.set('type', filter.type);
    if (filter.status) params = params.set('status', filter.status);
    if (filter.minRate !== null && filter.minRate !== undefined) {
      params = params.set('minRate', filter.minRate.toString());
    }
    if (filter.maxRate !== null && filter.maxRate !== undefined) {
      params = params.set('maxRate', filter.maxRate.toString());
    }

    return this.http.get<any>(this.baseUrl, { params });
  }

  getByCode(code: string): Observable<Product> {
    return this.http.get<Product>(`${this.baseUrl}/${code}`);
  }

  create(product: Product): Observable<Product> {
    return this.http.post<Product>(this.baseUrl, product);
  }

  update(code: string, product: Product): Observable<Product> {
    return this.http.put<Product>(`${this.baseUrl}/${code}`, product);
  }

  deactivate(code: string): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${code}/deactivate`, {});
  }
}
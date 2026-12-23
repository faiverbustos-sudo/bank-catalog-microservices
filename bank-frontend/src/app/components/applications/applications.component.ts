import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApplicationService } from '../../services/application.service';
import { ProductService } from '../../services/product.service';
import { ApplicationRequest, ProductApplication } from '../../models/application.model';
import { Product } from '../../models/product.model';

@Component({
  selector: 'app-applications',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './applications.component.html',
})
export class ApplicationsComponent implements OnInit {
  private applicationService = inject(ApplicationService);
  private productService = inject(ProductService);

  applications: ProductApplication[] = [];
  activeProducts: Product[] = [];
  filterDocument = '';
  message = '';
  error = '';

  form: ApplicationRequest = {
    customerDocument: '',
    productCode: '',
    initialAmount: 0,
    currency: 'COP',
  };

  ngOnInit(): void {
    this.loadActiveProducts();
    this.loadApplications();
  }

  loadActiveProducts(): void {
    this.productService.list({ status: 'ACTIVE', size: 100 }).subscribe({
      next: (res) => {
        this.activeProducts = Array.isArray(res) ? res : (res?.content ?? []);
      },
    });
  }

  loadApplications(): void {
    this.error = '';
    this.applicationService.list(this.filterDocument).subscribe({
      next: (res) => {
        this.applications = Array.isArray(res) ? res : [];
      },
      error: (err) => {
        this.error = err?.error?.message || 'Error al cargar las solicitudes.';
      },
    });
  }

  submitApplication(): void {
    this.message = '';
    this.error = '';
    this.applicationService.create(this.form).subscribe({
      next: (created) => {
        this.message = `Solicitud registrada con estado: ${created.status}`;
        this.form = { customerDocument: '', productCode: '', initialAmount: 0, currency: 'COP' };
        this.loadApplications();
      },
      error: (err) => {
        this.error = err?.error?.message || 'No se pudo registrar la solicitud.';
      },
    });
  }

  approve(id: string): void {
    this.message = '';
    this.error = '';
    this.applicationService.approve(id).subscribe({
      next: () => {
        this.message = 'Solicitud aprobada correctamente.';
        this.loadApplications();
      },
      error: (err) => {
        this.error = err?.error?.message || 'No se pudo aprobar la solicitud.';
      },
    });
  }
}
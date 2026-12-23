import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApplicationService } from '../../services/application.service';
import { ProductService } from '../../services/product.service';
import { ApplicationRequest, ProductApplication } from '../../models/application.model';
import { Product } from '../../models/product.model';

@Component({
  selector: 'app-applications',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatTableModule,
    MatChipsModule,
    MatSnackBarModule,
  ],
  templateUrl: './applications.component.html',
  styleUrl: './applications.component.css',
})
export class ApplicationsComponent implements OnInit {
  private applicationService = inject(ApplicationService);
  private productService = inject(ProductService);
  private snackBar = inject(MatSnackBar);

  applications: ProductApplication[] = [];
  activeProducts: Product[] = [];
  displayedColumns = [
    'id',
    'customerDocument',
    'productCode',
    'initialAmount',
    'currency',
    'status',
    'rejectionReason',
    'actions',
  ];

  filterDocument = '';
  form: ApplicationRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadActiveProducts();
    this.loadApplications();
  }

  emptyForm(): ApplicationRequest {
    return {
      customerDocument: '',
      productCode: '',
      initialAmount: 0,
      currency: 'COP',
    };
  }

  private notify(msg: string, isError = false): void {
    this.snackBar.open(msg, 'Cerrar', {
      duration: 4000,
      panelClass: isError ? ['snack-error'] : ['snack-ok'],
    });
  }

  loadActiveProducts(): void {
    this.productService.list({ status: 'ACTIVE', size: 100 }).subscribe({
      next: (res) => {
        this.activeProducts = Array.isArray(res) ? res : (res?.content ?? []);
      },
      error: (err) =>
        this.notify(err?.error?.message || 'Error al cargar productos activos.', true),
    });
  }

  loadApplications(): void {
    this.applicationService.list(this.filterDocument).subscribe({
      next: (res) => {
        this.applications = Array.isArray(res) ? res : [];
      },
      error: (err) =>
        this.notify(err?.error?.message || 'Error al cargar solicitudes.', true),
    });
  }

  submitApplication(): void {
    this.applicationService.create(this.form).subscribe({
      next: (created) => {
        const isRejected = created.status === 'REJECTED';
        const detail = created.rejectionReason ? ` (${created.rejectionReason})` : '';
        this.notify(
          `Solicitud registrada con estado: ${created.status}${detail}`,
          isRejected
        );
        this.form = this.emptyForm();
        this.loadApplications();
      },
      error: (err) =>
        this.notify(err?.error?.message || 'No se pudo registrar la solicitud.', true),
    });
  }

  approve(id: string): void {
    this.applicationService.approve(id).subscribe({
      next: () => {
        this.notify('Solicitud aprobada correctamente.');
        this.loadApplications();
      },
      error: (err) =>
        this.notify(err?.error?.message || 'No se pudo aprobar la solicitud.', true),
    });
  }
}
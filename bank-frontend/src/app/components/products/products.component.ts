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
import { ProductService } from '../../services/product.service';
import { Product, ProductFilter } from '../../models/product.model';

@Component({
  selector: 'app-products',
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
  templateUrl: './products.component.html',
  styleUrl: './products.component.css',
})
export class ProductsComponent implements OnInit {
  private productService = inject(ProductService);
  private snackBar = inject(MatSnackBar);

  products: Product[] = [];
  displayedColumns = ['code', 'name', 'type', 'rate', 'minAmount', 'currency', 'status', 'actions'];
  filter: ProductFilter = { page: 0, size: 20, type: '', status: '' };
  isEditing = false;
  form: Product = this.emptyForm();

  productTypes = [
    { value: 'SAVINGS_ACCOUNT', label: 'Cuenta de Ahorros' },
    { value: 'CHECKING_ACCOUNT', label: 'Cuenta Corriente' },
    { value: 'CDT', label: 'CDT' },
    { value: 'CREDIT_CARD', label: 'Tarjeta de Crédito' },
    { value: 'CONSUMER_LOAN', label: 'Crédito de Consumo' },
  ];

  ngOnInit(): void {
    this.loadProducts();
  }

  emptyForm(): Product {
    return {
      code: '',
      name: '',
      type: 'SAVINGS_ACCOUNT',
      description: '',
      annualInterestRate: 0,
      minOpeningAmount: 0,
      currency: 'COP',
    };
  }

  private notify(msg: string, isError = false): void {
    this.snackBar.open(msg, 'Cerrar', {
      duration: 4000,
      panelClass: isError ? ['snack-error'] : ['snack-ok'],
    });
  }

  loadProducts(): void {
    this.productService.list(this.filter).subscribe({
      next: (res) => {
        this.products = Array.isArray(res) ? res : (res?.content ?? []);
      },
      error: (err) => this.notify(err?.error?.message || 'Error al cargar productos.', true),
    });
  }

  saveProduct(): void {
    const obs = this.isEditing
      ? this.productService.update(this.form.code, this.form)
      : this.productService.create(this.form);

    obs.subscribe({
      next: () => {
        this.notify(
          this.isEditing
            ? `Producto ${this.form.code} actualizado.`
            : `Producto ${this.form.code} creado.`
        );
        this.resetForm();
        this.loadProducts();
      },
      error: (err) => this.notify(err?.error?.message || 'No se pudo guardar el producto.', true),
    });
  }

  editProduct(p: Product): void {
    this.isEditing = true;
    this.form = { ...p };
  }

  deactivateProduct(code: string): void {
    this.productService.deactivate(code).subscribe({
      next: () => {
        this.notify(`Producto ${code} desactivado.`);
        this.loadProducts();
      },
      error: (err) => this.notify(err?.error?.message || 'No se pudo desactivar.', true),
    });
  }

  resetForm(): void {
    this.isEditing = false;
    this.form = this.emptyForm();
  }
}
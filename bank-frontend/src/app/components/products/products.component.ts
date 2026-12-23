import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { Product, ProductFilter } from '../../models/product.model';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products.component.html',
})
export class ProductsComponent implements OnInit {
  private productService = inject(ProductService);

  products: Product[] = [];
  filter: ProductFilter = { page: 0, size: 10, type: '', status: '' };
  isEditing = false;
  message = '';
  error = '';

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

  loadProducts(): void {
    this.error = '';
    this.productService.list(this.filter).subscribe({
      next: (res) => {
        this.products = Array.isArray(res) ? res : (res?.content ?? []);
      },
      error: (err) => {
        this.error = err?.error?.message || 'Error al cargar los productos.';
      },
    });
  }

  saveProduct(): void {
    this.message = '';
    this.error = '';

    const obs = this.isEditing
      ? this.productService.update(this.form.code, this.form)
      : this.productService.create(this.form);

    obs.subscribe({
      next: () => {
        this.message = this.isEditing
          ? `Producto ${this.form.code} actualizado.`
          : `Producto ${this.form.code} creado.`;
        this.resetForm();
        this.loadProducts();
      },
      error: (err) => {
        this.error = err?.error?.message || 'No se pudo guardar el producto.';
      },
    });
  }

  editProduct(p: Product): void {
    this.isEditing = true;
    this.form = { ...p };
    this.message = '';
    this.error = '';
  }

  deactivateProduct(code: string): void {
    if (!confirm(`¿Desactivar el producto ${code}?`)) return;
    this.productService.deactivate(code).subscribe({
      next: () => {
        this.message = `Producto ${code} desactivado.`;
        this.loadProducts();
      },
      error: (err) => {
        this.error = err?.error?.message || 'No se pudo desactivar el producto.';
      },
    });
  }

  resetForm(): void {
    this.isEditing = false;
    this.form = this.emptyForm();
  }
}
import { Routes } from '@angular/router';
import { ProductsComponent } from './components/products/products.component';
import { ApplicationsComponent } from './components/applications/applications.component';

export const routes: Routes = [
    { path: '', redirectTo: 'products', pathMatch: 'full' },
    { path: 'products', component: ProductsComponent },
    { path: 'applications', component: ApplicationsComponent },
];

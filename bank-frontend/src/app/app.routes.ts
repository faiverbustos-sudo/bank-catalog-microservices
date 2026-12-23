import { Routes } from '@angular/router';
import { ProductsComponent } from './components/products/products.component';
import { ApplicationsComponent } from './components/applications/applications.component';
import { HomeComponent } from './components/home/home.component';

export const routes: Routes = [
    { path: '', component: HomeComponent, pathMatch: 'full' },
    { path: 'products', component: ProductsComponent },
    { path: 'applications', component: ApplicationsComponent },
];

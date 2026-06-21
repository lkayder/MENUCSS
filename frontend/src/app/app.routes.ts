import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Catalogo } from './catalogo/catalogo';
import { Cocina } from './cocina/cocina';
import { Admin } from './admin/admin';

export const routes: Routes = [
    { path: '', redirectTo: '/login', pathMatch: 'full' },
    { path: 'login', component: Login },
    { path: 'catalogo', component: Catalogo },
    { path: 'cocina', component: Cocina },
    { path: 'admin', component: Admin }
];

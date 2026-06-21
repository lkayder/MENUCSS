import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  codigo: string = '';
  contrasena: string = '';
  loading: boolean = false;
  errorMessage: string = '';

  constructor(private apiService: ApiService, private router: Router) {}

  onLogin(event: Event) {
    event.preventDefault();
    this.loading = true;
    this.errorMessage = '';

    this.apiService.login(this.codigo, this.contrasena).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.usuario) {
          // Guardar usuario en localStorage para uso local
          localStorage.setItem('usuario', JSON.stringify(response.usuario));
          
          // Redirección según rol
          const rol = response.usuario.rol;
          if (rol === 'Estudiante') {
            this.router.navigate(['/catalogo']);
          } else if (rol === 'Cocina') {
            this.router.navigate(['/cocina']);
          } else if (rol === 'Administrador') {
            this.router.navigate(['/admin']);
          }
        }
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Error de conexión con el servidor.';
      }
    });
  }
}

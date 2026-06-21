import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class Admin implements OnInit {
  usuario: any;
  
  // Sidebar
  vistaActual: string = 'dashboard'; // 'dashboard' o 'catalogo'

  // Dashboard
  metrics: any = null;
  
  // CRUD
  platos: any[] = [];
  mostrarFormulario: boolean = false;
  platoActual: any = { nombre: '', descripcion: '', precio: 0, categoria: '', variantesFijas: '', imagen: '', mostrar: true, tipo: 'MENU' };
  esEdicion: boolean = false;

  // Filtros de Catálogo
  filtroTipo: string = 'TODOS';

  // Categorías Dinámicas
  categoriasUnicas: string[] = [];
  esNuevaCategoria: boolean = false;
  nuevaCategoriaNombre: string = '';

  constructor(private apiService: ApiService, private router: Router) {}

  ngOnInit() {
    const userStr = localStorage.getItem('usuario');
    if (!userStr) {
      this.router.navigate(['/login']);
      return;
    }
    this.usuario = JSON.parse(userStr);
    
    if (this.usuario.rol !== 'Administrador') {
      this.router.navigate(['/login']);
      return;
    }

    this.cargarDashboard();
    this.cargarPlatos();
  }

  cambiarVista(vista: string) {
    this.vistaActual = vista;
    if (vista === 'dashboard') this.cargarDashboard();
    if (vista === 'catalogo') this.cargarPlatos();
  }

  cargarDashboard() {
    this.apiService.getMetrics().subscribe({
      next: (data) => this.metrics = data,
      error: (err) => console.error(err)
    });
  }

  cargarPlatos() {
    this.apiService.getPlatos().subscribe({
      next: (data) => {
        this.platos = data;
        this.extraerCategorias();
      },
      error: (err) => console.error(err)
    });
  }

  get platosFiltrados() {
    if (this.filtroTipo === 'TODOS') return this.platos;
    return this.platos.filter(p => p.tipo === this.filtroTipo);
  }

  extraerCategorias() {
    const cats = this.platos.map(p => p.categoria).filter(c => c);
    this.categoriasUnicas = [...new Set(cats)];
  }

  onCategoriaChange(event: any) {
    if (event.target.value === 'NUEVA') {
      this.esNuevaCategoria = true;
      this.platoActual.categoria = '';
    } else {
      this.esNuevaCategoria = false;
      this.platoActual.categoria = event.target.value;
    }
  }

  onTipoChange(event: any) {
    this.platoActual.tipo = event.target.value;
    if (this.platoActual.tipo !== 'MENU') {
      this.platoActual.precio = 0;
    }
  }

  onFileChange(event: any) {
    const file = event.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.platoActual.imagen = e.target.result;
      };
      reader.readAsDataURL(file);
    }
  }

  abrirFormularioNuevo() {
    this.esEdicion = false;
    this.platoActual = { nombre: '', descripcion: '', precio: 0, categoria: '', variantesFijas: 'ninguna', imagen: '', mostrar: true, tipo: 'MENU' };
    this.esNuevaCategoria = false;
    this.nuevaCategoriaNombre = '';
    this.mostrarFormulario = true;
  }

  abrirFormularioEdicion(plato: any) {
    this.esEdicion = true;
    this.platoActual = { ...plato };
    this.esNuevaCategoria = false;
    this.nuevaCategoriaNombre = '';
    this.mostrarFormulario = true;
  }

  cerrarFormulario() {
    this.mostrarFormulario = false;
  }

  guardarPlato() {
    if (this.esNuevaCategoria && this.nuevaCategoriaNombre.trim() !== '') {
      this.platoActual.categoria = this.nuevaCategoriaNombre.trim();
    }
    
    // Forzar precio 0 si no es menu
    if (this.platoActual.tipo !== 'MENU') {
      this.platoActual.precio = 0;
    }

    if (this.esEdicion) {
      this.apiService.updatePlato(this.platoActual.idPlato, this.platoActual).subscribe({
        next: () => {
          this.cargarPlatos();
          this.cerrarFormulario();
        },
        error: () => alert('Error al actualizar')
      });
    } else {
      this.apiService.createPlato(this.platoActual).subscribe({
        next: () => {
          this.cargarPlatos();
          this.cerrarFormulario();
        },
        error: () => alert('Error al crear')
      });
    }
  }

  toggleMostrar(plato: any) {
    // Llama al endpoint de cambio rápido
    this.apiService.toggleMostrarPlato(plato.idPlato).subscribe({
      next: (data) => {
        plato.mostrar = data.mostrar;
      },
      error: () => alert('Error al cambiar visibilidad')
    });
  }

  eliminarPlato(id: number) {
    if(confirm('¿Seguro que desea eliminar este plato?')) {
      this.apiService.deletePlato(id).subscribe({
        next: () => this.cargarPlatos(),
        error: () => alert('Error al eliminar')
      });
    }
  }

  cerrarSesion() {
    localStorage.removeItem('usuario');
    this.router.navigate(['/login']);
  }
}

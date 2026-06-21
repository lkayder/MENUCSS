import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';

@Component({
  selector: 'app-cocina',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './cocina.html',
  styleUrl: './cocina.css'
})
export class Cocina implements OnInit, OnDestroy {
  usuario: any;
  ordenesRecibidas: any[] = [];
  ordenesEnProceso: any[] = [];
  ordenesListas: any[] = [];
  intervalId: any;

  constructor(private apiService: ApiService, private router: Router) {}

  ngOnInit() {
    const userStr = localStorage.getItem('usuario');
    if (!userStr) {
      this.router.navigate(['/login']);
      return;
    }
    this.usuario = JSON.parse(userStr);
    
    if (this.usuario.rol !== 'Cocina' && this.usuario.rol !== 'Administrador') {
      this.router.navigate(['/login']);
      return;
    }

    this.cargarOrdenes();
    this.intervalId = setInterval(() => {
      this.cargarOrdenes();
    }, 5000);
  }

  ngOnDestroy() {
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }

  cargarOrdenes() {
    this.apiService.getOrdenes().subscribe({
      next: (data) => {
        // Sort newest first (highest ID or reverse date)
        const sortedData = data.sort((a: any, b: any) => b.idOrden - a.idOrden);
        
        this.ordenesRecibidas = sortedData.filter((o: any) => o.estado === 'Recibida');
        this.ordenesEnProceso = sortedData.filter((o: any) => o.estado === 'En_proceso');
        this.ordenesListas = sortedData.filter((o: any) => o.estado === 'Lista_para_entrega');
      },
      error: (err) => console.error(err)
    });
  }

  cambiarEstado(orden: any, nuevoEstado: string) {
    this.apiService.cambiarEstadoOrden(orden.idOrden, nuevoEstado).subscribe({
      next: () => this.cargarOrdenes(),
      error: (err) => alert('Error al actualizar estado')
    });
  }

  cancelarOrden(id: number) {
    if(confirm('¿Está seguro de cancelar esta orden?')) {
      this.apiService.cancelarOrden(id).subscribe({
        next: () => this.cargarOrdenes(),
        error: () => alert('Error al cancelar orden')
      });
    }
  }

  entregarOrden(orden: any) {
    if(confirm('¿Marcar pedido como entregado? Esto lo ocultará del panel.')) {
      this.cambiarEstado(orden, 'Entregado');
    }
  }

  cerrarSesion() {
    localStorage.removeItem('usuario');
    this.router.navigate(['/login']);
  }
}

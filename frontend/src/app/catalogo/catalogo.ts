import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';

@Component({
  selector: 'app-catalogo',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './catalogo.html',
  styleUrl: './catalogo.css'
})
export class Catalogo implements OnInit {
  usuario: any;
  platos: any[] = [];
  
  entradas: any[] = [];
  menus: any[] = [];
  bebidas: any[] = [];

  // Estado del Combo Actual
  comboEntrada: any | 'NONE' = null;
  comboMenu: any = null;
  comboBebida: any | 'NONE' = null;
  cantidadCombo: number = 1;

  carrito: any[] = [];
  total: number = 0;
  
  ticketGenerado: any = null;
  loading: boolean = false;

  constructor(private apiService: ApiService, private router: Router) {}

  ngOnInit() {
    const userStr = localStorage.getItem('usuario');
    if (!userStr) {
      this.router.navigate(['/login']);
      return;
    }
    this.usuario = JSON.parse(userStr);
    
    if (this.usuario.rol !== 'Estudiante') {
      // Opcional: redirigir si no es estudiante
    }

    this.cargarPlatos();
  }

  cargarPlatos() {
    this.apiService.getPlatos().subscribe({
      next: (data) => {
        const visibles = data.filter((p: any) => p.mostrar).map((p: any) => ({
          ...p,
          variantes: p.variantesFijas && p.variantesFijas !== 'ninguna' 
            ? p.variantesFijas.split('/') 
            : [],
          seleccionVariante: p.variantesFijas && p.variantesFijas !== 'ninguna' 
            ? p.variantesFijas.split('/')[0] 
            : null
        }));

        this.platos = visibles;
        this.entradas = visibles.filter((p: any) => p.tipo === 'ENTRADA');
        this.menus = visibles.filter((p: any) => p.tipo === 'MENU');
        this.bebidas = visibles.filter((p: any) => p.tipo === 'BEBIDA');
      },
      error: (err) => console.error(err)
    });
  }

  // Selección de partes del combo
  seleccionarEntrada(entrada: any | 'NONE') {
    this.comboEntrada = entrada;
  }

  seleccionarMenu(menu: any) {
    this.comboMenu = menu;
  }

  seleccionarBebida(bebida: any | 'NONE') {
    this.comboBebida = bebida;
  }

  get precioUnitarioCombo(): number {
    if (!this.comboMenu) return 0;
    let precio = this.comboMenu.precio;
    if (this.comboEntrada === 'NONE') precio -= 2;
    if (this.comboBebida === 'NONE') precio -= 1;
    return precio > 0 ? precio : 0;
  }

  get subtotalComboActual(): number {
    return this.precioUnitarioCombo * this.cantidadCombo;
  }

  get comboCompleto(): boolean {
    return this.comboEntrada !== null && this.comboMenu !== null && this.comboBebida !== null;
  }

  agregarComboAlCarrito() {
    if (!this.comboCompleto) return;

    const item = {
      menu: this.comboMenu,
      entrada: this.comboEntrada === 'NONE' ? null : this.comboEntrada,
      bebida: this.comboBebida === 'NONE' ? null : this.comboBebida,
      cantidad: this.cantidadCombo,
      varianteSeleccionada: this.comboMenu.seleccionVariante,
      precioUnitario: this.precioUnitarioCombo,
      subtotal: this.subtotalComboActual
    };
    
    this.carrito.push(item);
    this.calcularTotal();
    
    // Resetear formulario de combo
    this.comboEntrada = null;
    this.comboMenu = null;
    this.comboBebida = null;
    this.cantidadCombo = 1;
  }

  removerDelCarrito(index: number) {
    this.carrito.splice(index, 1);
    this.calcularTotal();
  }

  calcularTotal() {
    this.total = this.carrito.reduce((acc, item) => acc + item.subtotal, 0);
  }

  simularPago() {
    if (this.carrito.length === 0) return;
    
    this.loading = true;
    
    const ordenRequest = {
      idUsuario: this.usuario.idUsuario,
      detalles: this.carrito.map(item => ({
        idMenu: item.menu.idPlato,
        idEntrada: item.entrada ? item.entrada.idPlato : null,
        idBebida: item.bebida ? item.bebida.idPlato : null,
        cantidad: item.cantidad,
        varianteSeleccionada: item.varianteSeleccionada
      }))
    };

    this.apiService.createOrden(ordenRequest).subscribe({
      next: (orden) => {
        this.loading = false;
        this.ticketGenerado = orden;
        this.carrito = [];
        this.calcularTotal();
      },
      error: (err) => {
        this.loading = false;
        alert('Error al generar la orden.');
        console.error(err);
      }
    });
  }

  cerrarSesion() {
    localStorage.removeItem('usuario');
    this.router.navigate(['/login']);
  }
}

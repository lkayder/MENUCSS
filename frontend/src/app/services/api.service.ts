import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  // Auth
  login(codigo: string, contrasena: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/login`, { codigo, contrasena });
  }

  // Platos
  getPlatos(): Observable<any> {
    return this.http.get(`${this.baseUrl}/platos`);
  }

  createPlato(plato: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/platos`, plato);
  }

  updatePlato(id: number, plato: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/platos/${id}`, plato);
  }

  deletePlato(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/platos/${id}`);
  }

  toggleMostrarPlato(id: number): Observable<any> {
    return this.http.patch(`${this.baseUrl}/platos/${id}/toggle-mostrar`, {});
  }

  // Ordenes
  createOrden(ordenRequest: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/ordenes`, ordenRequest);
  }

  getOrdenes(): Observable<any> {
    return this.http.get(`${this.baseUrl}/ordenes`);
  }

  cambiarEstadoOrden(id: number, nuevoEstado: string): Observable<any> {
    return this.http.put(`${this.baseUrl}/ordenes/${id}/estado`, nuevoEstado);
  }

  cancelarOrden(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/ordenes/${id}`);
  }

  // Dashboard
  getMetrics(): Observable<any> {
    return this.http.get(`${this.baseUrl}/dashboard/metrics`);
  }
}

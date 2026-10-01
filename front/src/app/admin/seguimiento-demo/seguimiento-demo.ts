import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { Volver } from '../../shared/volver/volver';
import { AdminService } from '../admin.service';
import { SesionDemo } from '../admin.types';

/**
 * Cuándo ha entrado la cuenta demo pública (666666666) y cuánto rato se le ve
 * navegar. "Cuánto rato" es una aproximación: es la última petición vista
 * menos la entrada, no hay evento de logout explícito (ver `SesionDemoService`
 * en el back). Cualquier admin/superadmin, igual que `AdminLogs`.
 */
@Component({
  selector: 'app-admin-seguimiento-demo',
  imports: [Volver, DatePipe],
  templateUrl: './seguimiento-demo.html',
})
export class AdminSeguimientoDemo implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly esAdmin = computed(() => {
    const u = this.auth.usuarioActual();
    return u?.rol === 'ADMIN' || u?.esSuperadmin === true;
  });

  protected readonly estado = signal<'cargando' | 'lista' | 'error'>('cargando');
  protected readonly filas = signal<SesionDemo[]>([]);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly tamano = 50;

  ngOnInit(): void {
    this.auth.asegurarYo().subscribe(() => {
      if (!this.esAdmin()) {
        this.router.navigateByUrl('/panel');
        return;
      }
      this.cargar();
    });
  }

  protected cargar(): void {
    this.estado.set('cargando');
    this.adminService.listarSesionesDemo({ pagina: this.pagina(), tamano: this.tamano }).subscribe({
      next: (p) => {
        this.filas.set(p.contenido);
        this.total.set(p.total);
        this.estado.set('lista');
      },
      error: () => this.estado.set('error'),
    });
  }

  protected anterior(): void {
    if (this.pagina() === 0) return;
    this.pagina.update((p) => p - 1);
    this.cargar();
  }

  protected siguiente(): void {
    if ((this.pagina() + 1) * this.tamano >= this.total()) return;
    this.pagina.update((p) => p + 1);
    this.cargar();
  }

  /** "3 h 12 min", "8 min", "45 s" — lo que tenga sentido para la magnitud. */
  protected duracion(segundos: number): string {
    const horas = Math.floor(segundos / 3600);
    const minutos = Math.floor((segundos % 3600) / 60);
    const segs = segundos % 60;
    if (horas > 0) return `${horas} h ${minutos} min`;
    if (minutos > 0) return `${minutos} min ${segs} s`;
    return `${segs} s`;
  }
}

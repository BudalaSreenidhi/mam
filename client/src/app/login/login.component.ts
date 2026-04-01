import {
  Component,
  OnInit,
  AfterViewInit,
  ElementRef,
  ViewChild,
  OnDestroy
} from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpService } from '../../services/http.service';
import { AuthService } from '../../services/auth.service';

declare const Swal: any;

interface Particle {
  x: number;
  y: number;
  baseX: number;
  baseY: number;
  vx: number;
  vy: number;
  size: number;
  color: string;
}

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent
  implements OnInit, AfterViewInit, OnDestroy {

  @ViewChild('particleCanvas', { static: false })
  canvasRef!: ElementRef<HTMLCanvasElement>;

  itemForm!: FormGroup;

  // Particle system variables
  private canvas!: HTMLCanvasElement;
  private ctx!: CanvasRenderingContext2D;
  private particles: Particle[] = [];
  private animationFrameId = 0;
  private mouse = { x: 0, y: 0 };
  private particleCount = 100;
  private connectionDistance = 150;
  private mouseRadius = 200;

  constructor(
    private router: Router,
    private httpService: HttpService,
    private formBuilder: FormBuilder,
    private authService: AuthService
  ) {}

  // ==============================
  // LIFECYCLE HOOKS
  // ==============================

  ngOnInit(): void {
    this.itemForm = this.formBuilder.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  ngAfterViewInit(): void {
    this.initParticleSystem();
  }

  ngOnDestroy(): void {
    if (this.animationFrameId) {
      cancelAnimationFrame(this.animationFrameId);
    }
  }

  // ==============================
  // PARTICLE SYSTEM
  // ==============================

  initParticleSystem(): void {
    this.canvas = this.canvasRef.nativeElement;
    this.ctx = this.canvas.getContext('2d')!;
    this.resizeCanvas();
    this.createParticles();
    this.animate();

    window.addEventListener('resize', () => this.resizeCanvas());
    this.canvas.addEventListener('mousemove', e => this.onMouseMove(e));
    this.canvas.addEventListener('mouseleave', () => this.onMouseLeave());
  }

  resizeCanvas(): void {
    this.canvas.width = window.innerWidth;
    this.canvas.height = window.innerHeight;
    this.createParticles();
  }

  createParticles(): void {
    this.particles = [];
    const colors = [
      'rgba(66, 133, 244, 0.8)',
      'rgba(234, 67, 53, 0.8)',
      'rgba(251, 188, 5, 0.8)',
      'rgba(52, 168, 83, 0.8)'
    ];

    for (let i = 0; i < this.particleCount; i++) {
      const x = Math.random() * this.canvas.width;
      const y = Math.random() * this.canvas.height;

      this.particles.push({
        x,
        y,
        baseX: x,
        baseY: y,
        vx: (Math.random() - 0.5) * 0.5,
        vy: (Math.random() - 0.5) * 0.5,
        size: Math.random() * 3 + 2,
        color: colors[Math.floor(Math.random() * colors.length)]
      });
    }
  }

  onMouseMove(event: MouseEvent): void {
    const rect = this.canvas.getBoundingClientRect();
    this.mouse.x = event.clientX - rect.left;
    this.mouse.y = event.clientY - rect.top;
  }

  onMouseLeave(): void {
    this.mouse.x = -1000;
    this.mouse.y = -1000;
  }

  animate(): void {
    this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);

    this.particles.forEach((p, i) => {
      const dx = this.mouse.x - p.x;
      const dy = this.mouse.y - p.y;
      const dist = Math.sqrt(dx * dx + dy * dy);

      if (dist < this.mouseRadius) {
        const angle = Math.atan2(dy, dx);
        const force = (this.mouseRadius - dist) / this.mouseRadius;
        p.x -= Math.cos(angle) * force * 8;
        p.y -= Math.sin(angle) * force * 8;
      }

      p.x += (p.baseX - p.x) * 0.05 + p.vx;
      p.y += (p.baseY - p.y) * 0.05 + p.vy;

      this.ctx.beginPath();
      this.ctx.arc(p.x, p.y, p.size, 0, Math.PI * 2);
      this.ctx.fillStyle = p.color;
      this.ctx.fill();

      for (let j = i + 1; j < this.particles.length; j++) {
        const other = this.particles[j];
        const d =
          Math.sqrt(
            (p.x - other.x) ** 2 +
            (p.y - other.y) ** 2
          );

        if (d < this.connectionDistance) {
          this.ctx.beginPath();
          this.ctx.strokeStyle =
            `rgba(66,133,244,${1 - d / this.connectionDistance})`;
          this.ctx.lineWidth = 0.5;
          this.ctx.moveTo(p.x, p.y);
          this.ctx.lineTo(other.x, other.y);
          this.ctx.stroke();
        }
      }
    });

    this.animationFrameId = requestAnimationFrame(() => this.animate());
  }

  // ==============================
  // LOGIN LOGIC
  // ==============================

  onLogin(): void {
    if (this.itemForm.invalid) {
      Swal.fire('Invalid Form', 'Please enter username and password', 'warning');
      return;
    }

    this.httpService.Login(this.itemForm.value).subscribe({
      next: (data: any) => {
        if (data?.token) {
          this.authService.saveToken(data.token);
          this.authService.SetRole(data.role);
          this.authService.SetId(data.id);
          this.authService.setUsername(data.username);

          Swal.fire('Login Successful', `Welcome ${data.username}`, 'success')
            .then(() => this.router.navigateByUrl('/dashboard'));
        }
      },
      error: () => {
        Swal.fire(
          'Login Failed',
          'Invalid username or password',
          'error'
        );
      }
    });
  }

  registration(): void {
    this.router.navigateByUrl('/registration');
  }
}

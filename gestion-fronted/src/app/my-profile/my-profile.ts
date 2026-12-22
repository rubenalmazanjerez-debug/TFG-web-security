import { Component, OnInit, Inject, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { Student } from '../module/student';
import { Auth } from '../service/auth';
import { StudentService } from '../service/student.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-my-profile',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './my-profile.html',
  styleUrl: './my-profile.css',
})
export class MyProfile implements OnInit {
  student: Student | null = null;

  constructor(
    private router: Router,
    private auth: Auth,
    private studentService: StudentService,
    @Inject(PLATFORM_ID) private platformId: Object,
  ) {}

  ngOnInit(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }

    const id = this.auth.getStudentId();
    if (!id) {
      this.router.navigate(['/login']);
      return;
    }

    this.studentService.getStudentById(id).subscribe({
      next: (data: Student) => {
        this.student = data;

        // Opcional: mantener actualizado el objeto student en localStorage
        if (isPlatformBrowser(this.platformId)) {
          localStorage.setItem('student', JSON.stringify(data));
        }
      },
      error: (err) => {
        console.error('Error loading profile:', err);

        // Si el token ha caducado o es inválido (401/403), cerramos sesión
        if (err.status === 401 || err.status === 403) {
          this.auth.logout();
          this.router.navigate(['/login']);
        } else {
          Swal.fire('Error', 'Could not load your profile', 'error');
        }
      },
    });
  }

  goToUpdate(): void {
    if (this.student) {
      this.router.navigate(['/', this.auth.getStudentId(), 'update-student', this.student.id]);
    }
  }

  goToList(): void {
    this.router.navigate(['/', this.auth.getStudentId(), 'social-plans']);
  }

  deleteMyProfile(): void {
    if (!this.student) return;

    Swal.fire({
      title: 'Are you sure?',
      text: 'This will permanently delete your account. You will be logged out!',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#3085d6',
      confirmButtonText: 'Yes, delete my account',
      cancelButtonText: 'Cancel',
    }).then((result) => {
      if (result.isConfirmed) {
        this.studentService.deleteStudent(this.student!.id).subscribe({
          next: (): void => {
            this.auth.logout();
            this.router.navigate(['/login']);
            Swal.fire('Deleted!', 'Your account has been deleted successfully.', 'success');
          },
          error: (err) => {
            console.error('Error deleting account:', err);
            const errorMsg =
              err.error?.message || 'Could not delete your account. Please try again.';
            Swal.fire('Error', errorMsg, 'error');
          },
        });
      }
    });
  }
}

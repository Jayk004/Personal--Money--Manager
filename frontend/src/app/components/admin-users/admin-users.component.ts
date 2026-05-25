import { Component, OnInit } from '@angular/core';
import { AdminService } from '../../services/admin.service';
import { User } from '../../models/models';

@Component({
  selector: 'app-admin-users',
  templateUrl: './admin-users.component.html',
  styleUrls: ['./admin-users.component.css']
})
export class AdminUsersComponent implements OnInit {
  users: User[] = [];
  loading = true;
  error: string | null = null;
  isSidebarOpen = false;

  constructor(private adminService: AdminService) { }

  ngOnInit(): void {
    this.fetchUsers();
  }

  fetchUsers(): void {
    this.loading = true;
    this.adminService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to fetch users. You might not have permission.';
        this.loading = false;
      }
    });
  }

  confirmDelete(u: User): void {
    if (confirm(`Are you sure you want to delete user ${u.fullName}?`)) {
      this.adminService.deleteUser(u.id!).subscribe(() => {
        this.fetchUsers();
      });
    }
  }

  toggleBlock(u: User): void {
    this.adminService.toggleUserStatus(u.id!).subscribe(() => {
      this.fetchUsers();
    });
  }

  viewDetails(u: User): void {
    alert(`User Details:\nName: ${u.fullName}\nEmail: ${u.email}\nRole: ${u.role}\nStatus: ${u.enabled ? 'Active' : 'Blocked'}`);
  }
}

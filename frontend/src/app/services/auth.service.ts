import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { AuthenticationResponse, User } from '../models/models';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private apiUrl = 'http://localhost:8080/api/auth';
    private userSubject = new BehaviorSubject<User | null>(this.getUserFromStorage());
    public user$ = this.userSubject.asObservable();

    constructor(
        private http: HttpClient,
        private router: Router
    ) { }

    private getUserFromStorage(): User | null {
        const user = localStorage.getItem('user');
        return user ? JSON.parse(user) : null;
    }

    register(userData: any): Observable<AuthenticationResponse> {
        return this.http.post<AuthenticationResponse>(`${this.apiUrl}/register`, userData).pipe(
            tap(response => this.handleAuthentication(response))
        );
    }

    login(credentials: any): Observable<AuthenticationResponse> {
        return this.http.post<AuthenticationResponse>(`${this.apiUrl}/authenticate`, credentials).pipe(
            tap(response => this.handleAuthentication(response))
        );
    }

    private handleAuthentication(response: AuthenticationResponse) {
        const user: User = {
            fullName: response.fullName,
            email: response.email,
            role: response.role,
            enabled: true, // User is always enabled if login was successful
            token: response.token
        };
        localStorage.setItem('user', JSON.stringify(user));
        this.userSubject.next(user);
    }

    logout() {
        localStorage.removeItem('user');
        this.userSubject.next(null);
        this.router.navigate(['/login']);
    }

    getToken(): string | null {
        return this.userSubject.value?.token || null;
    }

    isLoggedIn(): boolean {
        return !!this.userSubject.value;
    }
}

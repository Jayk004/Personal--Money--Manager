import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Debt, DebtPayment } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class DebtService {
  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getDebts(): Observable<Debt[]> {
    return this.http.get<Debt[]>(`${this.apiUrl}/debts`);
  }

  createDebt(debt: Debt): Observable<Debt> {
    return this.http.post<Debt>(`${this.apiUrl}/debts`, debt);
  }

  updateDebt(id: number, debt: Partial<Debt>): Observable<Debt> {
    return this.http.put<Debt>(`${this.apiUrl}/debts/${id}`, debt);
  }

  deleteDebt(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/debts/${id}`);
  }

  getPayments(debtId: number): Observable<DebtPayment[]> {
    return this.http.get<DebtPayment[]>(`${this.apiUrl}/debts/${debtId}/payments`);
  }

  addPayment(debtId: number, payment: DebtPayment): Observable<DebtPayment> {
    return this.http.post<DebtPayment>(`${this.apiUrl}/debts/${debtId}/payments`, payment);
  }

  updatePayment(paymentId: number, payment: Partial<DebtPayment>): Observable<DebtPayment> {
    return this.http.put<DebtPayment>(`${this.apiUrl}/debts/payments/${paymentId}`, payment);
  }

  deletePayment(paymentId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/debts/payments/${paymentId}`);
  }
}

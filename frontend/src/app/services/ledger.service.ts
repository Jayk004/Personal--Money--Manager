import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Ledger } from '../models/models';

@Injectable({
    providedIn: 'root'
})
export class LedgerService {
    private apiUrl = 'http://localhost:8080/api/ledgers';

    constructor(private http: HttpClient) { }

    getAllLedgers(): Observable<Ledger[]> {
        return this.http.get<Ledger[]>(this.apiUrl);
    }

    createLedger(ledger: Partial<Ledger>): Observable<Ledger> {
        return this.http.post<Ledger>(this.apiUrl, ledger);
    }

    updateLedger(id: number, ledger: Partial<Ledger>): Observable<Ledger> {
        return this.http.put<Ledger>(`${this.apiUrl}/${id}`, ledger);
    }

    deleteLedger(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }
}

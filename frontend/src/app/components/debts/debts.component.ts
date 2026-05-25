import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { DebtService } from '../../services/debt.service';
import { Debt, DebtPayment, DebtDirection, RelationshipType, User } from '../../models/models';
import * as XLSX from 'xlsx';

@Component({
  selector: 'app-debts',
  templateUrl: './debts.component.html',
  styleUrls: ['./debts.component.css']
})
export class DebtsComponent implements OnInit {
  user: User | null = null;
  debts: Debt[] = [];
  debtForm: FormGroup;
  debtEditForm: FormGroup;
  paymentForms: { [key: number]: FormGroup } = {};
  paymentEditForms: { [key: number]: FormGroup } = {};
  paymentsByDebt: { [key: number]: DebtPayment[] } = {};
  isDarkMode: boolean = false;
  isSidebarOpen = false;
  filterDirection: 'ALL' | DebtDirection = 'ALL';
  filterLender: string = 'ALL';
  editingDebtId: number | null = null;
  editingPaymentId: number | null = null;

  relationshipOptions: { label: string; value: RelationshipType }[] = [
    { label: 'Father', value: 'FATHER' },
    { label: 'Mother', value: 'MOTHER' },
    { label: 'Relative', value: 'RELATIVE' },
    { label: 'Friend', value: 'FRIEND' },
    { label: 'Loan', value: 'LOAN' },
    { label: 'Other', value: 'OTHER' }
  ];

  directionOptions: { label: string; value: DebtDirection }[] = [
    { label: 'Borrowed (You owe)', value: 'BORROWED' },
    { label: 'Lent (They owe you)', value: 'LENT' }
  ];

  constructor(
    private authService: AuthService,
    private debtService: DebtService,
    private fb: FormBuilder
  ) {
    this.debtForm = this.fb.group({
      lenderName: ['', Validators.required],
      relationshipType: ['FRIEND', Validators.required],
      direction: ['BORROWED', Validators.required],
      originalAmount: ['', [Validators.required, Validators.min(0.01)]],
      description: [''],
      createdAt: [this.getCurrentDateString(), Validators.required]
    });

    this.debtEditForm = this.fb.group({
      lenderName: ['', Validators.required],
      relationshipType: ['FRIEND', Validators.required],
      direction: ['BORROWED', Validators.required],
      originalAmount: ['', [Validators.required, Validators.min(0.01)]],
      description: [''],
      createdAt: [this.getCurrentDateString(), Validators.required]
    });
  }

  ngOnInit(): void {
    this.authService.user$.subscribe(user => this.user = user);
    this.loadDebts();

    this.isDarkMode = localStorage.getItem('darkMode') === 'true';
    if (this.isDarkMode) document.body.classList.add('dark-mode');
  }

  toggleDarkMode() {
    this.isDarkMode = !this.isDarkMode;
    localStorage.setItem('darkMode', this.isDarkMode.toString());
    if (this.isDarkMode) {
      document.body.classList.add('dark-mode');
    } else {
      document.body.classList.remove('dark-mode');
    }
  }

  getCurrentDateString(): string {
    const now = new Date();
    return now.toISOString().substring(0, 10);
  }

  loadDebts() {
    this.debtService.getDebts().subscribe(debts => {
      this.debts = debts;
      this.ensurePaymentForms();
      this.loadPaymentsForDebts();
    });
  }

  ensurePaymentForms() {
    this.debts.forEach(debt => {
      if (debt.id !== undefined && !this.paymentForms[debt.id]) {
        this.paymentForms[debt.id] = this.fb.group({
          amount: ['', [Validators.required, Validators.min(0.01)]],
          date: [this.getCurrentDateString(), Validators.required],
          note: ['']
        });
      }
    });
  }

  loadPaymentsForDebts() {
    this.debts.forEach(debt => {
      if (debt.id === undefined) return;
      this.debtService.getPayments(debt.id).subscribe(payments => {
        this.paymentsByDebt[debt.id!] = payments;
      });
    });
  }

  get filteredDebts(): Debt[] {
    let result = this.debts;
    if (this.filterDirection !== 'ALL') {
      result = result.filter(d => d.direction === this.filterDirection);
    }
    if (this.filterLender !== 'ALL') {
      result = result.filter(d => d.lenderName === this.filterLender);
    }
    return result;
  }

  get lenderOptions(): string[] {
    const names = this.debts
      .map(d => (d.lenderName || '').trim())
      .filter(name => name.length > 0);
    return Array.from(new Set(names)).sort((a, b) => a.localeCompare(b));
  }

  get visibleDebts(): Debt[] {
    return this.filteredDebts;
  }

  get borrowedRemaining(): number {
    return this.debts
      .filter(d => d.direction === 'BORROWED')
      .reduce((sum, d) => sum + (d.remainingAmount || 0), 0);
  }

  get lentRemaining(): number {
    return this.debts
      .filter(d => d.direction === 'LENT')
      .reduce((sum, d) => sum + (d.remainingAmount || 0), 0);
  }

  onCreateDebt() {
    if (this.debtForm.invalid) return;

    const formValue = this.debtForm.value;
    const createdAt = new Date(formValue.createdAt);
    const now = new Date();
    createdAt.setHours(now.getHours(), now.getMinutes(), now.getSeconds());

    const debtData: Debt = {
      lenderName: formValue.lenderName,
      relationshipType: formValue.relationshipType,
      direction: formValue.direction,
      originalAmount: Number(formValue.originalAmount),
      description: formValue.description,
      createdAt: createdAt.toISOString()
    };

    this.debtService.createDebt(debtData).subscribe({
      next: () => {
        this.debtForm.reset({
          relationshipType: 'FRIEND',
          direction: 'BORROWED',
          createdAt: this.getCurrentDateString()
        });
        this.loadDebts();
      },
      error: (err) => {
        console.error('Error creating debt:', err);
        alert('Failed to add debt. Please check all fields.');
      }
    });
  }

  startEditDebt(debt: Debt) {
    if (debt.id === undefined) return;
    this.editingDebtId = debt.id;
    this.debtEditForm.reset({
      lenderName: debt.lenderName,
      relationshipType: debt.relationshipType,
      direction: debt.direction,
      originalAmount: debt.originalAmount,
      description: debt.description || '',
      createdAt: debt.createdAt ? debt.createdAt.substring(0, 10) : this.getCurrentDateString()
    });
  }

  cancelEditDebt() {
    this.editingDebtId = null;
  }

  saveEditDebt() {
    if (this.editingDebtId === null || this.debtEditForm.invalid) return;
    const formValue = this.debtEditForm.value;
    const createdAt = new Date(formValue.createdAt);
    const now = new Date();
    createdAt.setHours(now.getHours(), now.getMinutes(), now.getSeconds());

    const updateData: Partial<Debt> = {
      lenderName: formValue.lenderName,
      relationshipType: formValue.relationshipType,
      direction: formValue.direction,
      originalAmount: Number(formValue.originalAmount),
      description: formValue.description,
      createdAt: createdAt.toISOString()
    };

    this.debtService.updateDebt(this.editingDebtId, updateData).subscribe({
      next: () => {
        this.editingDebtId = null;
        this.loadDebts();
      },
      error: (err) => {
        console.error('Error updating debt:', err);
        alert('Failed to update debt. Please check all fields.');
      }
    });
  }

  onAddPayment(debt: Debt) {
    if (debt.id === undefined) return;
    const form = this.paymentForms[debt.id];
    if (!form || form.invalid) return;

    const formValue = form.value;
    const date = new Date(formValue.date);
    const now = new Date();
    date.setHours(now.getHours(), now.getMinutes(), now.getSeconds());

    const paymentData: DebtPayment = {
      debtId: debt.id,
      amount: Number(formValue.amount),
      date: date.toISOString(),
      note: formValue.note
    };

    this.debtService.addPayment(debt.id, paymentData).subscribe({
      next: () => {
        form.reset({
          date: this.getCurrentDateString()
        });
        this.loadDebts();
      },
      error: (err) => {
        console.error('Error adding payment:', err);
        alert('Failed to add payment. Please check all fields.');
      }
    });
  }

  startEditPayment(payment: DebtPayment) {
    if (payment.id === undefined) return;
    this.editingPaymentId = payment.id;
    if (!this.paymentEditForms[payment.id]) {
      this.paymentEditForms[payment.id] = this.fb.group({
        amount: [payment.amount, [Validators.required, Validators.min(0.01)]],
        date: [payment.date ? payment.date.substring(0, 10) : this.getCurrentDateString(), Validators.required],
        note: [payment.note || '']
      });
    } else {
      this.paymentEditForms[payment.id].reset({
        amount: payment.amount,
        date: payment.date ? payment.date.substring(0, 10) : this.getCurrentDateString(),
        note: payment.note || ''
      });
    }
  }

  cancelEditPayment() {
    this.editingPaymentId = null;
  }

  saveEditPayment(payment: DebtPayment) {
    if (payment.id === undefined) return;
    const form = this.paymentEditForms[payment.id];
    if (!form || form.invalid) return;

    const formValue = form.value;
    const date = new Date(formValue.date);
    const now = new Date();
    date.setHours(now.getHours(), now.getMinutes(), now.getSeconds());

    const updateData: Partial<DebtPayment> = {
      amount: Number(formValue.amount),
      date: date.toISOString(),
      note: formValue.note
    };

    this.debtService.updatePayment(payment.id, updateData).subscribe({
      next: () => {
        this.editingPaymentId = null;
        this.loadDebts();
      },
      error: (err) => {
        console.error('Error updating payment:', err);
        alert('Failed to update payment. Please check all fields.');
      }
    });
  }

  deletePayment(paymentId: number | undefined) {
    if (!paymentId) return;
    if (confirm('Are you sure you want to delete this payment?')) {
      this.debtService.deletePayment(paymentId).subscribe(() => this.loadDebts());
    }
  }

  exportDebtsToExcel() {
    const data = this.visibleDebts.map(d => ({
      'Name': d.lenderName,
      'Relationship': d.relationshipType,
      'Direction': d.direction,
      'Borrowed/Lent Amount': d.originalAmount,
      'Total Paid': d.totalPaid || 0,
      'Remaining': d.remainingAmount || 0,
      'Date': d.createdAt ? new Date(d.createdAt).toLocaleDateString() : '',
      'Description': d.description || ''
    }));
    const totalOriginal = this.visibleDebts.reduce((sum, d) => sum + (d.originalAmount || 0), 0);
    const totalPaid = this.visibleDebts.reduce((sum, d) => sum + (d.totalPaid || 0), 0);
    const totalRemaining = this.visibleDebts.reduce((sum, d) => sum + (d.remainingAmount || 0), 0);
    const borrowedOriginal = this.visibleDebts
      .filter(d => d.direction === 'BORROWED')
      .reduce((sum, d) => sum + (d.originalAmount || 0), 0);
    const borrowedPaid = this.visibleDebts
      .filter(d => d.direction === 'BORROWED')
      .reduce((sum, d) => sum + (d.totalPaid || 0), 0);
    const borrowedRemaining = this.visibleDebts
      .filter(d => d.direction === 'BORROWED')
      .reduce((sum, d) => sum + (d.remainingAmount || 0), 0);
    const lentOriginal = this.visibleDebts
      .filter(d => d.direction === 'LENT')
      .reduce((sum, d) => sum + (d.originalAmount || 0), 0);
    const lentPaid = this.visibleDebts
      .filter(d => d.direction === 'LENT')
      .reduce((sum, d) => sum + (d.totalPaid || 0), 0);
    const lentRemaining = this.visibleDebts
      .filter(d => d.direction === 'LENT')
      .reduce((sum, d) => sum + (d.remainingAmount || 0), 0);
    const allDescriptions = Array.from(
      new Set(
        this.visibleDebts
          .map(d => (d.description || '').trim())
          .filter(desc => desc.length > 0)
      )
    ).join(' | ');

    const summaryRows = [
      { 'Metric': 'As Of Date', 'Value': new Date().toLocaleDateString() },
      { 'Metric': 'Total Original Amount', 'Value': totalOriginal },
      { 'Metric': 'Total Paid', 'Value': totalPaid },
      { 'Metric': 'Total Remaining', 'Value': totalRemaining },
      { 'Metric': 'Borrowed Original Amount', 'Value': borrowedOriginal },
      { 'Metric': 'Borrowed Paid', 'Value': borrowedPaid },
      { 'Metric': 'Borrowed Remaining', 'Value': borrowedRemaining },
      { 'Metric': 'Lent Original Amount', 'Value': lentOriginal },
      { 'Metric': 'Lent Paid', 'Value': lentPaid },
      { 'Metric': 'Lent Remaining', 'Value': lentRemaining },
      { 'Metric': 'All Descriptions', 'Value': allDescriptions }
    ];

    const debtsByPerson: any[] = [];
    const debtsByPersonMap = new Map<string, Debt[]>();
    this.visibleDebts.forEach(d => {
      const key = (d.lenderName || '').trim();
      if (!key) return;
      const group = debtsByPersonMap.get(key) || [];
      group.push(d);
      debtsByPersonMap.set(key, group);
    });
    debtsByPersonMap.forEach((debts, name) => {
      const dates = debts
        .map(d => d.createdAt)
        .filter((date): date is string => !!date)
        .map(date => new Date(date).getTime())
        .sort((a, b) => a - b);
      const descriptions = Array.from(
        new Set(
          debts
            .map(d => (d.description || '').trim())
            .filter(desc => desc.length > 0)
        )
      ).join(' | ');
      const borrowedDebts = debts.filter(d => d.direction === 'BORROWED');
      const lentDebts = debts.filter(d => d.direction === 'LENT');
      debtsByPerson.push({
        'Name': name,
        'Borrowed Original': borrowedDebts.reduce((sum, d) => sum + (d.originalAmount || 0), 0),
        'Borrowed Paid': borrowedDebts.reduce((sum, d) => sum + (d.totalPaid || 0), 0),
        'Borrowed Remaining': borrowedDebts.reduce((sum, d) => sum + (d.remainingAmount || 0), 0),
        'Lent Original': lentDebts.reduce((sum, d) => sum + (d.originalAmount || 0), 0),
        'Lent Paid': lentDebts.reduce((sum, d) => sum + (d.totalPaid || 0), 0),
        'Lent Remaining': lentDebts.reduce((sum, d) => sum + (d.remainingAmount || 0), 0),
        'Total Original Amount': debts.reduce((sum, d) => sum + (d.originalAmount || 0), 0),
        'Total Paid': debts.reduce((sum, d) => sum + (d.totalPaid || 0), 0),
        'Total Remaining': debts.reduce((sum, d) => sum + (d.remainingAmount || 0), 0),
        'First Debt Date': dates.length > 0 ? new Date(dates[0]).toLocaleDateString() : '',
        'Last Debt Date': dates.length > 0 ? new Date(dates[dates.length - 1]).toLocaleDateString() : '',
        'Descriptions': descriptions
      });
    });

    const worksheet = XLSX.utils.json_to_sheet(data);
    const summarySheet = XLSX.utils.json_to_sheet(summaryRows);
    const byPersonSheet = XLSX.utils.json_to_sheet(debtsByPerson);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, summarySheet, 'Debts Summary');
    XLSX.utils.book_append_sheet(workbook, byPersonSheet, 'Debts By Person');
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Debts');
    XLSX.writeFile(workbook, `Debts_${new Date().toISOString().substring(0, 10)}.xlsx`);
  }

  exportPaymentsToExcel() {
    const rows: any[] = [];
    const summaryRows: any[] = [];
    this.visibleDebts.forEach(d => {
      const payments = this.paymentsByDebt[d.id || 0] || [];
      const sortedDates = payments
        .map(p => p.date)
        .filter((date): date is string => !!date)
        .map(date => new Date(date).getTime())
        .sort((a, b) => a - b);
      const totalPaid = payments.reduce((sum, p) => sum + (p.amount || 0), 0);
      const paymentNotes = Array.from(
        new Set(
          payments
            .map(p => (p.note || '').trim())
            .filter(note => note.length > 0)
        )
      ).join(' | ');
      const firstPaymentDate = sortedDates.length > 0 ? new Date(sortedDates[0]).toLocaleDateString() : '';
      const lastPaymentDate = sortedDates.length > 0 ? new Date(sortedDates[sortedDates.length - 1]).toLocaleDateString() : '';

      payments.forEach(p => {
        rows.push({
          'Name': d.lenderName,
          'Direction': d.direction,
          'Payment Amount': p.amount,
          'Payment Date': p.date ? new Date(p.date).toLocaleDateString() : '',
          'Payment Note': p.note || ''
        });
      });

      summaryRows.push({
        'Name': d.lenderName,
        'Direction': d.direction,
        'Total Paid': totalPaid,
        'Remaining': d.remainingAmount || 0,
        'Borrowed Remaining': d.direction === 'BORROWED' ? (d.remainingAmount || 0) : 0,
        'Lent Remaining': d.direction === 'LENT' ? (d.remainingAmount || 0) : 0,
        'First Payment Date': firstPaymentDate,
        'Last Payment Date': lastPaymentDate,
        'Description': d.description || '',
        'Payment Notes': paymentNotes
      });
    });
    const totalPaidAll = summaryRows.reduce((sum, r) => sum + (r['Total Paid'] || 0), 0);
    const totalRemainingAll = summaryRows.reduce((sum, r) => sum + (r['Remaining'] || 0), 0);
    const totalsSheet = XLSX.utils.json_to_sheet([
      { 'Metric': 'As Of Date', 'Value': new Date().toLocaleDateString() },
      { 'Metric': 'Total Paid (All Debts)', 'Value': totalPaidAll },
      { 'Metric': 'Total Remaining (All Debts)', 'Value': totalRemainingAll }
    ]);

    const paymentsByPerson: any[] = [];
    const paymentsByPersonMap = new Map<string, { borrowed: DebtPayment[]; lent: DebtPayment[] }>();
    const remainingByPersonMap = new Map<string, { borrowedRemaining: number; lentRemaining: number }>();
    this.visibleDebts.forEach(d => {
      const key = (d.lenderName || '').trim();
      if (!key) return;
      const payments = this.paymentsByDebt[d.id || 0] || [];
      const entry = paymentsByPersonMap.get(key) || { borrowed: [], lent: [] };
      const remainingEntry = remainingByPersonMap.get(key) || { borrowedRemaining: 0, lentRemaining: 0 };
      if (d.direction === 'BORROWED') {
        entry.borrowed = entry.borrowed.concat(payments);
        remainingEntry.borrowedRemaining += d.remainingAmount || 0;
      } else {
        entry.lent = entry.lent.concat(payments);
        remainingEntry.lentRemaining += d.remainingAmount || 0;
      }
      paymentsByPersonMap.set(key, entry);
      remainingByPersonMap.set(key, remainingEntry);
    });
    paymentsByPersonMap.forEach((bucket, name) => {
      const allPayments = bucket.borrowed.concat(bucket.lent);
      const dates = allPayments
        .map(p => p.date)
        .filter((date): date is string => !!date)
        .map(date => new Date(date).getTime())
        .sort((a, b) => a - b);
      const notes = Array.from(
        new Set(
          allPayments
            .map(p => (p.note || '').trim())
            .filter(note => note.length > 0)
        )
      ).join(' | ');
      const remainingEntry = remainingByPersonMap.get(name) || { borrowedRemaining: 0, lentRemaining: 0 };
      paymentsByPerson.push({
        'Name': name,
        'Borrowed Paid': bucket.borrowed.reduce((sum, p) => sum + (p.amount || 0), 0),
        'Lent Paid': bucket.lent.reduce((sum, p) => sum + (p.amount || 0), 0),
        'Total Paid': allPayments.reduce((sum, p) => sum + (p.amount || 0), 0),
        'Borrowed Remaining': remainingEntry.borrowedRemaining,
        'Lent Remaining': remainingEntry.lentRemaining,
        'Total Remaining': remainingEntry.borrowedRemaining + remainingEntry.lentRemaining,
        'First Payment Date': dates.length > 0 ? new Date(dates[0]).toLocaleDateString() : '',
        'Last Payment Date': dates.length > 0 ? new Date(dates[dates.length - 1]).toLocaleDateString() : '',
        'Payment Notes': notes
      });
    });

    const worksheet = XLSX.utils.json_to_sheet(rows);
    const summarySheet = XLSX.utils.json_to_sheet(summaryRows);
    const byPersonSheet = XLSX.utils.json_to_sheet(paymentsByPerson);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, totalsSheet, 'Payments Totals');
    XLSX.utils.book_append_sheet(workbook, summarySheet, 'Payments Summary');
    XLSX.utils.book_append_sheet(workbook, byPersonSheet, 'Payments By Person');
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Payments');
    XLSX.writeFile(workbook, `Debt_Payments_${new Date().toISOString().substring(0, 10)}.xlsx`);
  }

  deleteDebt(id: number | undefined) {
    if (!id) return;
    if (confirm('Are you sure you want to delete this debt?')) {
      this.debtService.deleteDebt(id).subscribe(() => this.loadDebts());
    }
  }

  logout() {
    this.authService.logout();
  }
}

import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { TransactionService } from '../../services/transaction.service';
import { LedgerService } from '../../services/ledger.service';
import { AuthService } from '../../services/auth.service';
import { Transaction, Category, User, Ledger } from '../../models/models';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import * as XLSX from 'xlsx';

@Component({
    selector: 'app-dashboard',
    templateUrl: './dashboard.component.html',
    styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
    allTransactions: Transaction[] = [];
    filteredTransactions: Transaction[] = [];
    categories: Category[] = [];
    ledgers: Ledger[] = [];
    user: User | null = null;
    transactionForm: FormGroup;
    transactionEditForm: FormGroup;
    loading: boolean = false;
    totalBalance: number = 0;
    totalIncome: number = 0;
    totalExpenses: number = 0;
    isDarkMode: boolean = false;

    searchTerm: string = '';
    selectedType: 'ALL' | 'INCOME' | 'EXPENSE' = 'ALL';
    selectedCategoryId: number | 'ALL' = 'ALL';
    selectedLedgerId: number | 'ALL' = 'ALL';
    dateRange: 'THIS_MONTH' | 'LAST_MONTH' | 'ALL_TIME' | 'CUSTOM' = 'THIS_MONTH';
    customStartDate: string = '';
    customEndDate: string = '';
    editingTransactionId: number | null = null;

    isSidebarOpen = false;
    private routeLedgerId: number | null = null;

    constructor(
        private transactionService: TransactionService,
        private ledgerService: LedgerService,
        private authService: AuthService,
        private fb: FormBuilder,
        private route: ActivatedRoute
    ) {
        this.transactionForm = this.fb.group({
            description: ['', Validators.required],
            amount: ['', [Validators.required, Validators.min(0.01)]],
            type: ['EXPENSE', Validators.required],
            categoryId: ['', Validators.required],
            ledgerId: ['', Validators.required],
            date: [this.getCurrentDateString(), Validators.required]
        });

        this.transactionEditForm = this.fb.group({
            description: ['', Validators.required],
            amount: ['', [Validators.required, Validators.min(0.01)]],
            type: ['EXPENSE', Validators.required],
            categoryId: ['', Validators.required],
            ledgerId: ['', Validators.required],
            date: [this.getCurrentDateString(), Validators.required]
        });
    }

    ngOnInit(): void {
        this.authService.user$.subscribe(user => this.user = user);
        this.route.queryParams.subscribe(params => {
            this.routeLedgerId = params['ledgerId'] ? Number(params['ledgerId']) : null;
            if (this.ledgers.length > 0) this.applyRouteLedgerFilter();
        });
        this.transactionService.getCategories().subscribe(categories => {
            this.categories = categories;
            if (this.categories.length > 0) {
                this.transactionForm.patchValue({ categoryId: this.categories[0].id });
            }
        });
        this.ledgerService.getAllLedgers().subscribe(ledgers => {
            this.setLedgers(ledgers);
            this.applyRouteLedgerFilter();
            if (this.ledgers.length > 0 && this.selectedLedgerId === 'ALL') {
                this.transactionForm.patchValue({ ledgerId: this.ledgers[0].id });
            } else if (typeof this.selectedLedgerId === 'number') {
                this.transactionForm.patchValue({ ledgerId: this.selectedLedgerId });
            }
            this.loadTransactions();
        });

        this.isDarkMode = localStorage.getItem('darkMode') === 'true';
        if (this.isDarkMode) document.body.classList.add('dark-mode');
    }

    private setLedgers(ledgers: Ledger[]) {
        this.ledgers = ledgers.sort((a, b) => {
            const nameA = a.name.toLowerCase();
            const nameB = b.name.toLowerCase();
            if (nameA === 'general transaction') return -1;
            if (nameB === 'general transaction') return 1;
            return 0;
        });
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

    private applyRouteLedgerFilter() {
        if (this.routeLedgerId) {
            const match = this.ledgers.find(l => l.id === this.routeLedgerId);
            if (match) this.selectedLedgerId = match.id;
        }
    }

    getCurrentDateString(): string {
        const now = new Date();
        return now.toISOString().substring(0, 10);
    }

    loadTransactions() {
        this.loading = true;
        this.transactionService.getTransactions().subscribe(transactions => {
            this.allTransactions = transactions;
            this.applyFilters();
            this.loading = false;
        });
    }

    calculateTotals(transactions: Transaction[]) {
        this.totalIncome = transactions
            .filter(t => t.type === 'INCOME')
            .reduce((sum, t) => sum + t.amount, 0);

        this.totalExpenses = transactions
            .filter(t => t.type === 'EXPENSE')
            .reduce((sum, t) => sum + t.amount, 0);

        this.totalBalance = this.totalIncome - this.totalExpenses;
    }

    onFiltersChanged() {
        this.applyFilters();
    }

    onDateRangeChanged() {
        if (this.dateRange === 'CUSTOM' && (!this.customStartDate || !this.customEndDate)) {
            const today = new Date();
            const start = new Date(today.getFullYear(), today.getMonth(), 1);
            const end = new Date(today.getFullYear(), today.getMonth() + 1, 0);
            this.customStartDate = start.toISOString().substring(0, 10);
            this.customEndDate = end.toISOString().substring(0, 10);
        }
        this.applyFilters();
    }

    onLedgerFilterChanged() {
        if (typeof this.selectedLedgerId === 'number') {
            this.transactionForm.patchValue({ ledgerId: this.selectedLedgerId });
        }
        this.applyFilters();
    }

    resetFilters() {
        this.searchTerm = '';
        this.selectedType = 'ALL';
        this.selectedCategoryId = 'ALL';
        this.selectedLedgerId = 'ALL';
        this.dateRange = 'THIS_MONTH';
        this.customStartDate = '';
        this.customEndDate = '';
        this.applyFilters();
    }

    private applyFilters() {
        const { start, end } = this.getActiveDateRange();
        const search = this.searchTerm.trim().toLowerCase();

        this.filteredTransactions = this.allTransactions.filter(t => {
            if (this.selectedType !== 'ALL' && t.type !== this.selectedType) return false;
            if (this.selectedCategoryId !== 'ALL' && t.categoryId !== this.selectedCategoryId) return false;
            if (this.selectedLedgerId !== 'ALL' && t.ledgerId !== this.selectedLedgerId) return false;
            if (search && !t.description.toLowerCase().includes(search)) return false;
            if (start && end) {
                const txDate = new Date(t.date);
                txDate.setHours(0, 0, 0, 0);
                if (txDate < start || txDate > end) return false;
            }
            return true;
        });

        this.calculateTotals(this.filteredTransactions);
    }

    private getActiveDateRange(): { start: Date | null; end: Date | null } {
        const now = new Date();
        if (this.dateRange === 'ALL_TIME') return { start: null, end: null };
        if (this.dateRange === 'THIS_MONTH') {
            const start = new Date(now.getFullYear(), now.getMonth(), 1);
            const end = new Date(now.getFullYear(), now.getMonth() + 1, 0);
            end.setHours(23, 59, 59, 999);
            return { start, end };
        }
        if (this.dateRange === 'LAST_MONTH') {
            const start = new Date(now.getFullYear(), now.getMonth() - 1, 1);
            const end = new Date(now.getFullYear(), now.getMonth(), 0);
            end.setHours(23, 59, 59, 999);
            return { start, end };
        }
        if (this.dateRange === 'CUSTOM' && this.customStartDate && this.customEndDate) {
            const start = new Date(this.customStartDate);
            const end = new Date(this.customEndDate);
            end.setHours(23, 59, 59, 999);
            return { start, end };
        }
        return { start: null, end: null };
    }

    onSubmit() {
        if (this.transactionForm.invalid) return;

        const formValue = this.transactionForm.value;
        const selectedDate = new Date(formValue.date);
        const now = new Date();
        selectedDate.setHours(now.getHours(), now.getMinutes(), now.getSeconds());

        const transactionData: Transaction = {
            ...formValue,
            amount: Number(formValue.amount),
            categoryId: Number(formValue.categoryId),
            ledgerId: Number(formValue.ledgerId),
            date: selectedDate.toISOString()
        };

        this.transactionService.createTransaction(transactionData).subscribe({
            next: () => {
                this.transactionForm.reset({
                    type: 'EXPENSE',
                    date: this.getCurrentDateString(),
                    categoryId: this.categories.length > 0 ? this.categories[0].id : '',
                    ledgerId: typeof this.selectedLedgerId === 'number' ? this.selectedLedgerId : ''
                });
                this.loadTransactions();
            },
            error: (err) => {
                console.error('Error creating transaction:', err);
                alert('Failed to add transaction. Please check all fields.');
            }
        });
    }

    startEditTransaction(transaction: Transaction) {
        if (!transaction.id) return;
        this.editingTransactionId = transaction.id;
        const dateValue = transaction.date ? new Date(transaction.date).toISOString().substring(0, 10) : this.getCurrentDateString();
        this.transactionEditForm.reset({
            description: transaction.description,
            amount: transaction.amount,
            type: transaction.type,
            categoryId: transaction.categoryId || '',
            ledgerId: transaction.ledgerId,
            date: dateValue
        });
    }

    cancelEditTransaction() {
        this.editingTransactionId = null;
    }

    saveEditTransaction() {
        if (this.editingTransactionId === null || this.transactionEditForm.invalid) return;
        const formValue = this.transactionEditForm.value;
        const selectedDate = new Date(formValue.date);
        const now = new Date();
        selectedDate.setHours(now.getHours(), now.getMinutes(), now.getSeconds());

        const updateData: Partial<Transaction> = {
            description: formValue.description,
            amount: Number(formValue.amount),
            type: formValue.type,
            categoryId: Number(formValue.categoryId),
            ledgerId: Number(formValue.ledgerId),
            date: selectedDate.toISOString()
        };

        this.transactionService.updateTransaction(this.editingTransactionId, updateData).subscribe({
            next: () => {
                this.editingTransactionId = null;
                this.loadTransactions();
            },
            error: (err) => {
                console.error('Error updating transaction:', err);
                alert('Failed to update transaction. Please check all fields.');
            }
        });
    }

    deleteTransaction(id: number | undefined) {
        if (!id) return;
        if (confirm('Are you sure you want to delete this transaction?')) {
            this.transactionService.deleteTransaction(id).subscribe(() => this.loadTransactions());
        }
    }

    exportToExcel() {
        if (!this.filteredTransactions.length) return;
        const reportData = this.filteredTransactions.map(t => ({
            'Date': new Date(t.date).toLocaleString(),
            'Description': t.description,
            'Type': t.type,
            'Category': t.categoryName,
            'Amount': t.amount,
            'Ledger': this.ledgers.find(l => l.id === t.ledgerId)?.name || 'Unknown'
        }));

        const worksheet = XLSX.utils.json_to_sheet(reportData);
        const workbook = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(workbook, worksheet, 'Transactions');
        const ledgerLabel = this.selectedLedgerId === 'ALL'
            ? 'All'
            : (this.ledgers.find(l => l.id === this.selectedLedgerId)?.name || 'Ledger');
        XLSX.writeFile(workbook, `Report_${ledgerLabel}_${new Date().toISOString().substring(0, 10)}.xlsx`);
    }

    getLedgerName(id: number): string {
        const ledger = this.ledgers.find(l => l.id === id);
        return ledger ? ledger.name : 'Unknown';
    }

    createLedger() {
        const name = prompt('Enter Ledger Name:');
        if (!name) return;
        this.ledgerService.createLedger({ name }).subscribe(() => {
            this.ledgerService.getAllLedgers().subscribe(ledgers => {
                this.setLedgers(ledgers);
            });
        });
    }

    renameSelectedLedger() {
        if (this.selectedLedgerId === 'ALL') return;
        const ledger = this.ledgers.find(l => l.id === this.selectedLedgerId);
        if (!ledger) return;
        const newName = prompt('Enter new Ledger Name:', ledger.name);
        if (newName && newName !== ledger.name) {
            this.ledgerService.updateLedger(ledger.id, { name: newName }).subscribe(() => {
                this.ledgerService.getAllLedgers().subscribe(ledgers => {
                    this.setLedgers(ledgers);
                });
            });
        }
    }

    deleteSelectedLedger() {
        if (this.selectedLedgerId === 'ALL') return;
        if (confirm('Are you sure you want to delete this ledger?')) {
            const ledgerId = this.selectedLedgerId;
            this.ledgerService.deleteLedger(ledgerId).subscribe(() => {
                this.selectedLedgerId = 'ALL';
                this.ledgerService.getAllLedgers().subscribe(ledgers => {
                    this.setLedgers(ledgers);
                });
                this.applyFilters();
            });
        }
    }

    logout() {
        this.authService.logout();
    }
}

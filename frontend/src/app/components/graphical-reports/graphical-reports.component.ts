import { Component, OnInit } from '@angular/core';
import { TransactionService } from '../../services/transaction.service';
import { LedgerService } from '../../services/ledger.service';
import { AuthService } from '../../services/auth.service';
import { Transaction, Category, User, Ledger } from '../../models/models';
import { ChartConfiguration, ChartData, ChartType } from 'chart.js';

@Component({
    selector: 'app-graphical-reports',
    templateUrl: './graphical-reports.component.html',
    styleUrls: ['./graphical-reports.component.css']
})
export class GraphicalReportsComponent implements OnInit {
    allTransactions: Transaction[] = [];
    filteredTransactions: Transaction[] = [];
    categories: Category[] = [];
    ledgers: Ledger[] = [];
    user: User | null = null;
    loading: boolean = false;
    isDarkMode: boolean = false;
    isSidebarOpen = false;

    searchTerm: string = '';
    selectedType: 'ALL' | 'INCOME' | 'EXPENSE' = 'ALL';
    selectedCategoryId: number | 'ALL' = 'ALL';
    selectedLedgerId: number | 'ALL' = 'ALL';
    dateRange: 'THIS_MONTH' | 'LAST_MONTH' | 'ALL_TIME' | 'CUSTOM' = 'THIS_MONTH';
    customStartDate: string = '';
    customEndDate: string = '';

    // Pie Chart Properties
    public pieChartOptions: ChartConfiguration['options'] = {
        responsive: true,
        plugins: {
            legend: {
                display: true,
                position: 'top',
                labels: {
                    color: '#64748b'
                }
            },
        }
    };
    public pieChartData: ChartData<'pie', number[], string | string[]> = {
        labels: [],
        datasets: [{
            data: [],
            backgroundColor: [
                '#FF6384', '#36A2EB', '#FFCE56', '#4BC0C0', '#9966FF', '#FF9F40', '#C9CBCF'
            ],
            hoverBackgroundColor: [
                '#FF6384', '#36A2EB', '#FFCE56', '#4BC0C0', '#9966FF', '#FF9F40', '#C9CBCF'
            ]
        }]
    };
    public pieChartType: ChartType = 'pie';

    // Bar Chart Properties
    public barChartOptions: ChartConfiguration['options'] = {
        responsive: true,
        scales: {
            x: {
                ticks: { color: '#64748b' },
                grid: { display: false }
            },
            y: {
                min: 0,
                ticks: { color: '#64748b' },
                grid: { color: 'rgba(0,0,0,0.05)' }
            }
        },
        plugins: {
            legend: {
                display: true,
                position: 'top',
                labels: { color: '#64748b' }
            }
        }
    };
    public barChartData: ChartData<'bar'> = {
        labels: [],
        datasets: [
            { data: [], label: 'Income', backgroundColor: '#48bb78' },
            { data: [], label: 'Expense', backgroundColor: '#f56565' }
        ]
    };
    public barChartType: ChartType = 'bar';

    constructor(
        private transactionService: TransactionService,
        private ledgerService: LedgerService,
        private authService: AuthService
    ) {}

    ngOnInit(): void {
        this.authService.user$.subscribe(user => this.user = user);
        this.transactionService.getCategories().subscribe(categories => this.categories = categories);
        this.ledgerService.getAllLedgers().subscribe(ledgers => {
            this.ledgers = ledgers;
            this.loadTransactions();
        });

        this.isDarkMode = localStorage.getItem('darkMode') === 'true';
        if (this.isDarkMode) {
            document.body.classList.add('dark-mode');
            this.updateChartTheme();
        }
    }

    toggleDarkMode() {
        this.isDarkMode = !this.isDarkMode;
        localStorage.setItem('darkMode', this.isDarkMode.toString());
        if (this.isDarkMode) {
            document.body.classList.add('dark-mode');
        } else {
            document.body.classList.remove('dark-mode');
        }
        this.updateChartTheme();
    }

    private updateChartTheme() {
        const color = this.isDarkMode ? '#e2e8f0' : '#64748b';
        const gridColor = this.isDarkMode ? 'rgba(255,255,255,0.1)' : 'rgba(0,0,0,0.05)';

        if (this.pieChartOptions?.plugins?.legend?.labels) {
            this.pieChartOptions.plugins.legend.labels.color = color;
        }

        if (this.barChartOptions?.scales?.['x']?.ticks) {
            this.barChartOptions.scales['x'].ticks.color = color;
        }
        if (this.barChartOptions?.scales?.['y']?.ticks) {
            this.barChartOptions.scales['y'].ticks.color = color;
        }
        if (this.barChartOptions?.scales?.['y']?.grid) {
            this.barChartOptions.scales['y'].grid.color = gridColor;
        }
        if (this.barChartOptions?.plugins?.legend?.labels) {
            this.barChartOptions.plugins.legend.labels.color = color;
        }
        
        this.updateCharts();
    }

    loadTransactions() {
        this.loading = true;
        this.transactionService.getTransactions().subscribe(transactions => {
            this.allTransactions = transactions;
            this.applyFilters();
            this.loading = false;
        });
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

        this.updateCharts();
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

    private updateCharts() {
        this.updatePieChart();
        this.updateBarChart();
    }

    private updatePieChart() {
        const expensesByCategory: { [key: string]: number } = {};
        this.filteredTransactions.filter(t => t.type === 'EXPENSE').forEach(t => {
            const categoryName = t.categoryName || 'Uncategorized';
            expensesByCategory[categoryName] = (expensesByCategory[categoryName] || 0) + t.amount;
        });

        this.pieChartData = {
            labels: Object.keys(expensesByCategory),
            datasets: [{ ...this.pieChartData.datasets[0], data: Object.values(expensesByCategory) }]
        };
    }

    private updateBarChart() {
        if (this.filteredTransactions.length === 0) {
            this.barChartData = { labels: [], datasets: this.barChartData.datasets.map(d => ({ ...d, data: [] })) };
            return;
        }

        const sortedT = [...this.filteredTransactions].sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime());
        const firstDate = new Date(sortedT[0].date);
        const lastDate = new Date(sortedT[sortedT.length - 1].date);
        const monthlyData: { [key: string]: { income: number, expense: number } } = {};
        
        let current = new Date(firstDate.getFullYear(), firstDate.getMonth(), 1);
        const end = new Date(lastDate.getFullYear(), lastDate.getMonth(), 1);

        while (current <= end) {
            const key = current.toLocaleString('default', { month: 'short', year: 'numeric' });
            monthlyData[key] = { income: 0, expense: 0 };
            current.setMonth(current.getMonth() + 1);
        }

        this.filteredTransactions.forEach(t => {
            const key = new Date(t.date).toLocaleString('default', { month: 'short', year: 'numeric' });
            if (monthlyData[key]) {
                if (t.type === 'INCOME') monthlyData[key].income += t.amount;
                else monthlyData[key].expense += t.amount;
            }
        });

        const labels = Object.keys(monthlyData);
        this.barChartData = {
            labels,
            datasets: [
                { ...this.barChartData.datasets[0], data: labels.map(l => monthlyData[l].income) },
                { ...this.barChartData.datasets[1], data: labels.map(l => monthlyData[l].expense) }
            ]
        };
    }

    logout() {
        this.authService.logout();
    }
}

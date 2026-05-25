export interface User {
  id?: number;
  fullName: string;
  email: string;
  role: string;
  enabled?: boolean;
  token?: string;
}

export interface AuthenticationResponse {
  token: string;
  fullName: string;
  email: string;
  role: string;
}

export interface Transaction {
  id?: number;
  description: string;
  amount: number;
  date: string;
  type: 'INCOME' | 'EXPENSE';
  categoryId?: number;
  categoryName?: string;
  ledgerId: number;
}

export interface Category {
  id: number;
  name: string;
  icon?: string;
  color?: string;
}

export interface Ledger {
  id: number;
  name: string;
  description?: string;
  createdAt: string;
}

export type RelationshipType = 'FATHER' | 'MOTHER' | 'RELATIVE' | 'FRIEND' | 'LOAN' | 'OTHER';
export type DebtDirection = 'BORROWED' | 'LENT';

export interface Debt {
  id?: number;
  lenderName: string;
  relationshipType: RelationshipType;
  direction: DebtDirection;
  description?: string;
  originalAmount: number;
  createdAt?: string;
  totalPaid?: number;
  remainingAmount?: number;
}

export interface DebtPayment {
  id?: number;
  debtId: number;
  amount: number;
  date?: string;
  note?: string;
}

export type ProductType =
  | 'SAVINGS_ACCOUNT'
  | 'CHECKING_ACCOUNT'
  | 'CDT'
  | 'CREDIT_CARD'
  | 'CONSUMER_LOAN';

export type ProductStatus = 'ACTIVE' | 'INACTIVE';
export type Currency = 'COP' | 'USD';

export interface Product {
  code: string;
  name: string;
  type: ProductType;
  description: string;
  annualInterestRate: number;
  minOpeningAmount: number;
  currency: Currency;
  status?: ProductStatus;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductFilter {
  type?: string;
  status?: string;
  minRate?: number | null;
  maxRate?: number | null;
  page?: number;
  size?: number;
}
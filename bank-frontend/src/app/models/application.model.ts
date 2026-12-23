import { Currency } from './product.model';

export interface ApplicationRequest {
  customerDocument: string;
  productCode: string;
  initialAmount: number;
  currency: Currency;
}

export interface ProductApplication {
  id: string;
  customerDocument: string;
  productCode: string;
  initialAmount: number;
  currency: Currency;
  status: string; // PENDING, APPROVED, REJECTED
  rejectionReason?: string;
  createdAt?: string;
  updatedAt?: string;
}
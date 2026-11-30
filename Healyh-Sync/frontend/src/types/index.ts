import type { ReactNode } from 'react';

declare global {
  interface ImportMetaEnv {
    readonly VITE_API_URL?: string;
  }

  interface ImportMeta {
    readonly env: ImportMetaEnv;
  }
}

export type Role =
  | 'SUPER_ADMIN'
  | 'HOSPITAL_ADMIN'
  | 'DOCTOR'
  | 'NURSE'
  | 'RECEPTIONIST'
  | 'PHARMACIST'
  | 'BILLING_OFFICER'
  | 'PATIENT';

export type ID = string | number;

export interface ApiEnvelope<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: Record<string, string>;
}

export interface AuthUser {
  id: ID;
  name: string;
  email: string;
  roles: Role[];
}

export interface AuthTokens {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface AuthSession extends AuthTokens {
  user?: AuthUser;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface Patient {
  id: ID;
  name: string;
  mrn: string;
  age: number;
  gender: string;
  phone: string;
  email: string;
  status: string;
  ward: string;
  admittedAt: string;
}

export interface Appointment {
  id: ID;
  patientName: string;
  doctorName: string;
  date: string;
  time: string;
  department: string;
  type: string;
  status: string;
  notes: string;
}

export interface Doctor {
  id: ID;
  name: string;
  specialty: string;
  department: string;
  licenseNumber: string;
  email: string;
  phone: string;
  status: string;
  experienceYears: number;
}

export interface MedicalRecord {
  id: ID;
  patientName: string;
  recordNumber: string;
  visitDate: string;
  clinician: string;
  department: string;
  summary: string;
  status: string;
}

export interface InventoryItem {
  id: ID;
  name: string;
  category: string;
  sku: string;
  quantity: number;
  unit: string;
  reorderLevel: number;
  expiryDate: string;
  status: string;
}

export interface LabRequest {
  id: ID;
  patientName: string;
  testName: string;
  orderedBy: string;
  priority: string;
  status: string;
  requestedAt: string;
  resultDue: string;
}

export interface Invoice {
  id: ID;
  invoiceNumber: string;
  patientName: string;
  amount: number;
  currency: string;
  status: string;
  issuedAt: string;
  dueDate: string;
  method: string;
}

export interface InsurancePolicy {
  id: ID;
  policyNumber: string;
  patientName: string;
  provider: string;
  plan: string;
  coverage: string;
  status: string;
  validUntil: string;
}

export interface InsuranceClaim {
  id: ID;
  claimNumber: string;
  patientName: string;
  provider: string;
  amount: number;
  status: string;
  submittedAt: string;
}

export interface Bed {
  id: ID;
  bedNumber: string;
  ward: string;
  room: string;
  type: string;
  status: string;
  patientName: string;
}

export interface Ward {
  id: ID;
  name: string;
  department: string;
  totalBeds: number;
  occupiedBeds: number;
  status: string;
}

export interface DepartmentStat {
  name: string;
  patients: number;
  appointments: number;
}

export interface AnalyticsSummary {
  totalPatients: number;
  dailyAppointments: number;
  availableDoctors: number;
  bedOccupancyRate: number;
  inventoryItems: number;
  labRequests: number;
  revenue: number;
  departmentStats: DepartmentStat[];
}

export interface AdminUser {
  id: ID;
  name: string;
  email: string;
  roles: Role[];
  status: string;
  lastActive: string;
}

export interface AuditLog {
  id: ID;
  actor: string;
  action: string;
  resource: string;
  timestamp: string;
  status: string;
  ipAddress: string;
}

export interface ResourceEntity {
  id: ID;
}

export interface TableColumn<T> {
  key: string;
  header: string;
  render?: (row: T) => ReactNode;
  sortable?: boolean;
  width?: string;
  align?: 'left' | 'center' | 'right';
}

export interface SelectOption {
  label: string;
  value: string;
}

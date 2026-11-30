import type { IconName } from '../components/Icon';
import type { Role } from '../types';

export interface NavItem {
  label: string;
  path: string;
  icon: IconName;
  roles: Role[];
  section: 'workspace' | 'operations' | 'system';
}

const administrativeRoles: Role[] = ['SUPER_ADMIN', 'HOSPITAL_ADMIN'];
const clinicalRoles: Role[] = ['SUPER_ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE'];
const frontOfficeRoles: Role[] = ['SUPER_ADMIN', 'HOSPITAL_ADMIN', 'RECEPTIONIST', 'BILLING_OFFICER'];
const allRoles: Role[] = [
  'SUPER_ADMIN',
  'HOSPITAL_ADMIN',
  'DOCTOR',
  'NURSE',
  'RECEPTIONIST',
  'PHARMACIST',
  'BILLING_OFFICER',
  'PATIENT'
];

export const navigationItems: NavItem[] = [
  { label: 'Hospital Dashboard', path: '/dashboard', icon: 'dashboard', roles: allRoles, section: 'workspace' },
  { label: 'Patient Management', path: '/patients', icon: 'patients', roles: [...clinicalRoles, 'RECEPTIONIST', 'PHARMACIST', 'BILLING_OFFICER', 'PATIENT'], section: 'workspace' },
  { label: 'Appointment Management', path: '/appointments', icon: 'appointments', roles: [...allRoles.filter((role) => role !== 'PHARMACIST')], section: 'workspace' },
  { label: 'Doctor Management', path: '/doctors', icon: 'doctors', roles: [...administrativeRoles, 'RECEPTIONIST'], section: 'workspace' },
  { label: 'Medical Records', path: '/medical-records', icon: 'records', roles: [...clinicalRoles, 'PATIENT'], section: 'workspace' },
  { label: 'Pharmacy', path: '/pharmacy', icon: 'pharmacy', roles: [...administrativeRoles, 'PHARMACIST', 'NURSE'], section: 'operations' },
  { label: 'Laboratory', path: '/laboratory', icon: 'laboratory', roles: [...clinicalRoles, 'PATIENT'], section: 'operations' },
  { label: 'Billing', path: '/billing', icon: 'billing', roles: [...frontOfficeRoles, 'PATIENT'], section: 'operations' },
  { label: 'Insurance', path: '/insurance', icon: 'insurance', roles: [...frontOfficeRoles, 'PATIENT'], section: 'operations' },
  { label: 'Bed Management', path: '/beds', icon: 'beds', roles: [...clinicalRoles, 'RECEPTIONIST'], section: 'operations' },
  { label: 'Analytics', path: '/analytics', icon: 'analytics', roles: [...administrativeRoles, 'DOCTOR', 'BILLING_OFFICER'], section: 'system' },
  { label: 'Administration', path: '/administration', icon: 'administration', roles: administrativeRoles, section: 'system' }
];

export const routeAccess: Record<string, Role[]> = Object.fromEntries(
  navigationItems.map((item) => [item.path, item.roles])
);

export const roleNotes: { role: Role; title: string; note: string }[] = [
  { role: 'SUPER_ADMIN', title: 'Super Admin', note: 'Full platform access, user governance, and audit oversight.' },
  { role: 'HOSPITAL_ADMIN', title: 'Hospital Admin', note: 'Operational visibility across departments and resources.' },
  { role: 'DOCTOR', title: 'Doctor', note: 'Appointments, patients, records, laboratory, and analytics.' },
  { role: 'NURSE', title: 'Nurse', note: 'Ward activity, patient updates, appointments, and records.' },
  { role: 'RECEPTIONIST', title: 'Receptionist', note: 'Patient registration, scheduling, and provider directory.' },
  { role: 'PHARMACIST', title: 'Pharmacist', note: 'Inventory control and medication supply monitoring.' },
  { role: 'BILLING_OFFICER', title: 'Billing Officer', note: 'Invoices, claims, policies, and revenue reporting.' },
  { role: 'PATIENT', title: 'Patient', note: 'Personal appointments, records, billing, and insurance.' }
];

import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockPatients } from '../services/mockData';
import type { Patient, TableColumn } from '../types';

const columns: TableColumn<Patient>[] = [
  {
    key: 'name',
    header: 'Patient',
    sortable: true,
    render: (row) => (
      <div className="cell-primary">
        <strong>{row.name}</strong>
        <small>{row.mrn}</small>
      </div>
    )
  },
  { key: 'age', header: 'Age', sortable: true },
  { key: 'gender', header: 'Gender', sortable: true },
  { key: 'phone', header: 'Phone' },
  { key: 'ward', header: 'Ward', sortable: true },
  statusColumn<Patient>('status'),
  { key: 'admittedAt', header: 'Admitted', sortable: true }
];

const config: CrudPageConfig<Patient> = {
  title: 'Patient Management',
  description: 'Maintain accurate patient demographics, admission status, and care placement.',
  endpoint: '/patients',
  entityName: 'Patients',
  singularName: 'Patient',
  fallback: mockPatients,
  columns,
  fields: [
    { key: 'name', label: 'Full name', required: true, placeholder: 'Patient full name' },
    { key: 'mrn', label: 'Medical record number', required: true, placeholder: 'MRN-000000' },
    { key: 'age', label: 'Age', type: 'number', min: 0, required: true },
    { key: 'gender', label: 'Gender', type: 'select', options: ['Female', 'Male', 'Other', 'Prefer not to say'], required: true },
    { key: 'phone', label: 'Phone', required: true, placeholder: '+1 415 000 0000' },
    { key: 'email', label: 'Email', type: 'email', required: true, placeholder: 'patient@example.com' },
    { key: 'ward', label: 'Ward', type: 'select', options: ['North Wing', 'East Wing', 'West Wing', 'South Wing', 'Ambulatory', 'Critical Care'], required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Admitted', 'Observation', 'Outpatient', 'Discharged'], required: true },
    { key: 'admittedAt', label: 'Admission date', type: 'date', required: true }
  ],
  searchKeys: ['name', 'mrn', 'phone', 'email', 'ward'],
  statusKey: 'status',
  statusOptions: ['Admitted', 'Observation', 'Outpatient', 'Discharged'],
  defaultValues: { status: 'Outpatient', ward: 'Ambulatory', admittedAt: '2026-12-01' }
};

export default function PatientsPage() {
  return <CrudPage config={config} />;
}

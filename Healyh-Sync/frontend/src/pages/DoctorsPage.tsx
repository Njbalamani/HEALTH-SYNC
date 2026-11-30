import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockDoctors } from '../services/mockData';
import type { Doctor, TableColumn } from '../types';

const columns: TableColumn<Doctor>[] = [
  {
    key: 'name',
    header: 'Doctor',
    sortable: true,
    render: (row) => (
      <div className="cell-primary">
        <strong>{row.name}</strong>
        <small>{row.licenseNumber}</small>
      </div>
    )
  },
  { key: 'specialty', header: 'Specialty', sortable: true },
  { key: 'department', header: 'Department', sortable: true },
  { key: 'email', header: 'Email' },
  { key: 'phone', header: 'Phone' },
  { key: 'experienceYears', header: 'Experience', sortable: true, render: (row) => `${row.experienceYears} yrs` },
  statusColumn<Doctor>('status')
];

const config: CrudPageConfig<Doctor> = {
  title: 'Doctor Management',
  description: 'Manage the provider directory, credentials, availability, and departmental coverage.',
  endpoint: '/doctors',
  entityName: 'Doctors',
  singularName: 'Doctor',
  fallback: mockDoctors,
  columns,
  fields: [
    { key: 'name', label: 'Full name', required: true, placeholder: 'Dr. Full Name' },
    { key: 'specialty', label: 'Specialty', required: true, placeholder: 'Specialty' },
    { key: 'department', label: 'Department', type: 'select', options: ['Heart Center', 'Neurosciences', 'Skin Health', 'Musculoskeletal', 'General Medicine', 'Children’s Health'], required: true },
    { key: 'licenseNumber', label: 'License number', required: true, placeholder: 'MED-00000' },
    { key: 'email', label: 'Email', type: 'email', required: true },
    { key: 'phone', label: 'Phone', required: true },
    { key: 'experienceYears', label: 'Experience (years)', type: 'number', min: 0, required: true },
    { key: 'status', label: 'Availability', type: 'select', options: ['Available', 'In Surgery', 'On Leave'], required: true }
  ],
  searchKeys: ['name', 'specialty', 'department', 'licenseNumber', 'email'],
  statusKey: 'status',
  statusOptions: ['Available', 'In Surgery', 'On Leave'],
  defaultValues: { status: 'Available', experienceYears: 0 }
};

export default function DoctorsPage() {
  return <CrudPage config={config} />;
}

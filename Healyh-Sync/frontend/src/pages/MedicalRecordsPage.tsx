import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockMedicalRecords } from '../services/mockData';
import type { MedicalRecord, TableColumn } from '../types';

const columns: TableColumn<MedicalRecord>[] = [
  {
    key: 'patientName',
    header: 'Patient',
    sortable: true,
    render: (row) => <strong>{row.patientName}</strong>
  },
  { key: 'recordNumber', header: 'Record #', sortable: true },
  { key: 'visitDate', header: 'Visit date', sortable: true },
  { key: 'clinician', header: 'Clinician', sortable: true },
  { key: 'department', header: 'Department', sortable: true },
  { key: 'summary', header: 'Summary note' },
  statusColumn<MedicalRecord>('status')
];

const config: CrudPageConfig<MedicalRecord> = {
  title: 'Medical Records',
  description: 'Review documentation status and maintain a consistent clinical record index.',
  endpoint: '/medical-records',
  entityName: 'Medical Records',
  singularName: 'Record',
  fallback: mockMedicalRecords,
  columns,
  fields: [
    { key: 'patientName', label: 'Patient', required: true },
    { key: 'recordNumber', label: 'Record number', required: true, placeholder: 'REC-00000' },
    { key: 'visitDate', label: 'Visit date', type: 'date', required: true },
    { key: 'clinician', label: 'Clinician', required: true },
    { key: 'department', label: 'Department', type: 'select', options: ['Cardiology', 'Neurology', 'Dermatology', 'Orthopedics', 'General Medicine', 'Pediatrics'], required: true },
    { key: 'summary', label: 'Summary note', type: 'textarea', required: true, placeholder: 'Enter a neutral documentation summary' },
    { key: 'status', label: 'Status', type: 'select', options: ['Draft', 'Pending', 'Signed'], required: true }
  ],
  searchKeys: ['patientName', 'recordNumber', 'clinician', 'department', 'summary'],
  statusKey: 'status',
  statusOptions: ['Draft', 'Pending', 'Signed'],
  defaultValues: { status: 'Draft', summary: '' }
};

export default function MedicalRecordsPage() {
  return <CrudPage config={config} />;
}

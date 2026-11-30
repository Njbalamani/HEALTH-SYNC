import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockLabRequests } from '../services/mockData';
import type { LabRequest, TableColumn } from '../types';

const columns: TableColumn<LabRequest>[] = [
  {
    key: 'patientName',
    header: 'Patient',
    sortable: true,
    render: (row) => <strong>{row.patientName}</strong>
  },
  { key: 'testName', header: 'Test / panel', sortable: true },
  { key: 'orderedBy', header: 'Ordered by', sortable: true },
  {
    key: 'priority',
    header: 'Priority',
    sortable: true,
    render: (row) => <span className={`priority-tag priority-${row.priority.toLowerCase()}`}>{row.priority}</span>
  },
  statusColumn<LabRequest>('status'),
  { key: 'requestedAt', header: 'Requested', sortable: true },
  { key: 'resultDue', header: 'Due', sortable: true }
];

const config: CrudPageConfig<LabRequest> = {
  title: 'Laboratory',
  description: 'Monitor requests, prioritization, and turnaround across the laboratory workflow.',
  endpoint: '/laboratory/requests',
  entityName: 'Lab Requests',
  singularName: 'Request',
  fallback: mockLabRequests,
  columns,
  fields: [
    { key: 'patientName', label: 'Patient', required: true },
    { key: 'testName', label: 'Test / panel', required: true },
    { key: 'orderedBy', label: 'Ordered by', required: true },
    { key: 'priority', label: 'Priority', type: 'select', options: ['Routine', 'Urgent'], required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Scheduled', 'Sample Collected', 'In Progress', 'Completed'], required: true },
    { key: 'requestedAt', label: 'Requested at', required: true, placeholder: 'YYYY-MM-DD HH:mm' },
    { key: 'resultDue', label: 'Result due', required: true, placeholder: 'YYYY-MM-DD HH:mm' }
  ],
  searchKeys: ['patientName', 'testName', 'orderedBy', 'status'],
  statusKey: 'status',
  statusOptions: ['Scheduled', 'Sample Collected', 'In Progress', 'Completed'],
  defaultValues: { priority: 'Routine', status: 'Scheduled' }
};

export default function LaboratoryPage() {
  return <CrudPage config={config} />;
}

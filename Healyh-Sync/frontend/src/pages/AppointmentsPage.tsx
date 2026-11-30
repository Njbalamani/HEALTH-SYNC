import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockAppointments } from '../services/mockData';
import type { Appointment, TableColumn } from '../types';

const columns: TableColumn<Appointment>[] = [
  {
    key: 'patientName',
    header: 'Patient',
    sortable: true,
    render: (row) => <strong>{row.patientName}</strong>
  },
  { key: 'doctorName', header: 'Provider', sortable: true },
  {
    key: 'schedule',
    header: 'Schedule',
    sortable: true,
    render: (row) => (
      <div className="cell-primary">
        <strong>{row.date}</strong>
        <small>{row.time}</small>
      </div>
    )
  },
  { key: 'department', header: 'Department', sortable: true },
  { key: 'type', header: 'Type' },
  statusColumn<Appointment>('status')
];

const config: CrudPageConfig<Appointment> = {
  title: 'Appointment Management',
  description: 'Coordinate scheduling, check-ins, and daily clinical flow across departments.',
  endpoint: '/appointments',
  entityName: 'Appointments',
  singularName: 'Appointment',
  fallback: mockAppointments,
  columns,
  fields: [
    { key: 'patientName', label: 'Patient', required: true, placeholder: 'Patient name' },
    { key: 'doctorName', label: 'Provider', required: true, placeholder: 'Doctor name' },
    { key: 'date', label: 'Date', type: 'date', required: true },
    { key: 'time', label: 'Time', type: 'time', required: true },
    { key: 'department', label: 'Department', type: 'select', options: ['Cardiology', 'Neurology', 'Dermatology', 'Orthopedics', 'General Medicine', 'Pediatrics'], required: true },
    { key: 'type', label: 'Visit type', type: 'select', options: ['Consultation', 'Follow-up', 'Routine Check', 'Procedure Review'], required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Confirmed', 'Checked In', 'In Progress', 'Completed', 'Cancelled'], required: true },
    { key: 'notes', label: 'Guidance', type: 'textarea', placeholder: 'Add scheduling guidance for the care team' }
  ],
  searchKeys: ['patientName', 'doctorName', 'department', 'type'],
  statusKey: 'status',
  statusOptions: ['Confirmed', 'Checked In', 'In Progress', 'Completed', 'Cancelled'],
  defaultValues: { date: '2026-12-01', time: '09:00', status: 'Confirmed', notes: '' }
};

export default function AppointmentsPage() {
  return <CrudPage config={config} />;
}

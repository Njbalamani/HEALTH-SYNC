import { useState } from 'react';
import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockBeds, mockWards } from '../services/mockData';
import type { Bed, TableColumn, Ward } from '../types';

const wardColumns: TableColumn<Ward>[] = [
  {
    key: 'name',
    header: 'Ward',
    sortable: true,
    render: (row) => <strong>{row.name}</strong>
  },
  { key: 'department', header: 'Department', sortable: true },
  { key: 'totalBeds', header: 'Total beds', sortable: true, align: 'right' },
  { key: 'occupiedBeds', header: 'Occupied', sortable: true, align: 'right' },
  {
    key: 'occupancy',
    header: 'Occupancy',
    sortable: true,
    render: (row) => {
      const rate = Math.round((row.occupiedBeds / row.totalBeds) * 100);
      return (
        <div className="occupancy-cell">
          <span>{rate}%</span>
          <span className="occupancy-track"><span style={{ width: `${rate}%` }} /></span>
        </div>
      );
    }
  },
  statusColumn<Ward>('status')
];

const bedColumns: TableColumn<Bed>[] = [
  {
    key: 'bedNumber',
    header: 'Bed',
    sortable: true,
    render: (row) => <strong>{row.bedNumber}</strong>
  },
  { key: 'ward', header: 'Ward', sortable: true },
  { key: 'room', header: 'Room', sortable: true },
  { key: 'type', header: 'Type', sortable: true },
  { key: 'patientName', header: 'Patient', render: (row) => row.patientName || '—' },
  statusColumn<Bed>('status')
];

const wardConfig: CrudPageConfig<Ward> = {
  title: 'Bed Management',
  description: 'Monitor ward capacity, occupancy trends, and bed readiness across the hospital.',
  endpoint: '/beds/wards',
  entityName: 'Wards',
  singularName: 'Ward',
  fallback: mockWards,
  columns: wardColumns,
  fields: [
    { key: 'name', label: 'Ward name', required: true },
    { key: 'department', label: 'Department', required: true },
    { key: 'totalBeds', label: 'Total beds', type: 'number', min: 1, required: true },
    { key: 'occupiedBeds', label: 'Occupied beds', type: 'number', min: 0, required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Operational', 'High Occupancy', 'Maintenance'], required: true }
  ],
  searchKeys: ['name', 'department'],
  statusKey: 'status',
  statusOptions: ['Operational', 'High Occupancy', 'Maintenance'],
  defaultValues: { status: 'Operational', totalBeds: 1, occupiedBeds: 0 }
};

const bedConfig: CrudPageConfig<Bed> = {
  title: 'Bed Management',
  description: 'Assign and track individual beds with clear status and patient placement.',
  endpoint: '/beds',
  entityName: 'Beds',
  singularName: 'Bed',
  fallback: mockBeds,
  columns: bedColumns,
  fields: [
    { key: 'bedNumber', label: 'Bed number', required: true, placeholder: 'N-101' },
    { key: 'ward', label: 'Ward', type: 'select', options: ['North Wing', 'East Wing', 'West Wing', 'South Wing', 'Critical Care'], required: true },
    { key: 'room', label: 'Room', required: true },
    { key: 'type', label: 'Bed type', type: 'select', options: ['Standard', 'Monitoring', 'Private', 'Observation'], required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Available', 'Occupied', 'Cleaning', 'Reserved'], required: true },
    { key: 'patientName', label: 'Patient', placeholder: 'Leave blank when unassigned' }
  ],
  searchKeys: ['bedNumber', 'ward', 'room', 'patientName'],
  statusKey: 'status',
  statusOptions: ['Available', 'Occupied', 'Cleaning', 'Reserved'],
  defaultValues: { status: 'Available', ward: 'North Wing', type: 'Standard', patientName: '' }
};

export default function BedsPage() {
  const [activeTab, setActiveTab] = useState<'wards' | 'beds'>('wards');

  return (
    <div className="page-stack">
      <div className="tab-nav" role="tablist" aria-label="Bed management sections">
        <button className={`tab-button ${activeTab === 'wards' ? 'tab-active' : ''}`} type="button" role="tab" aria-selected={activeTab === 'wards'} onClick={() => setActiveTab('wards')}>
          Wards
        </button>
        <button className={`tab-button ${activeTab === 'beds' ? 'tab-active' : ''}`} type="button" role="tab" aria-selected={activeTab === 'beds'} onClick={() => setActiveTab('beds')}>
          Beds
        </button>
      </div>
      {activeTab === 'wards' ? <CrudPage config={wardConfig} /> : <CrudPage config={bedConfig} />}
    </div>
  );
}

import { useState } from 'react';
import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockClaims, mockPolicies } from '../services/mockData';
import type { InsuranceClaim, InsurancePolicy, TableColumn } from '../types';

const currency = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0
});

const policyColumns: TableColumn<InsurancePolicy>[] = [
  {
    key: 'policyNumber',
    header: 'Policy',
    sortable: true,
    render: (row) => <strong>{row.policyNumber}</strong>
  },
  { key: 'patientName', header: 'Patient', sortable: true },
  { key: 'provider', header: 'Provider', sortable: true },
  { key: 'plan', header: 'Plan' },
  { key: 'coverage', header: 'Coverage', align: 'right' },
  statusColumn<InsurancePolicy>('status'),
  { key: 'validUntil', header: 'Valid until', sortable: true }
];

const claimColumns: TableColumn<InsuranceClaim>[] = [
  {
    key: 'claimNumber',
    header: 'Claim',
    sortable: true,
    render: (row) => <strong>{row.claimNumber}</strong>
  },
  { key: 'patientName', header: 'Patient', sortable: true },
  { key: 'provider', header: 'Provider', sortable: true },
  { key: 'amount', header: 'Amount', sortable: true, align: 'right', render: (row) => currency.format(row.amount) },
  statusColumn<InsuranceClaim>('status'),
  { key: 'submittedAt', header: 'Submitted', sortable: true }
];

const policyConfig: CrudPageConfig<InsurancePolicy> = {
  title: 'Insurance',
  description: 'Maintain coverage information and verify active policies for patient accounting.',
  endpoint: '/insurance/policies',
  entityName: 'Policies',
  singularName: 'Policy',
  fallback: mockPolicies,
  columns: policyColumns,
  fields: [
    { key: 'policyNumber', label: 'Policy number', required: true, placeholder: 'POL-00000' },
    { key: 'patientName', label: 'Patient', required: true },
    { key: 'provider', label: 'Provider', type: 'select', options: ['BlueCross Health', 'Meridian Care', 'Northstar Health'], required: true },
    { key: 'plan', label: 'Plan', required: true },
    { key: 'coverage', label: 'Coverage', required: true, placeholder: '85%' },
    { key: 'status', label: 'Status', type: 'select', options: ['Active', 'Pending', 'Expired'], required: true },
    { key: 'validUntil', label: 'Valid until', type: 'date', required: true }
  ],
  searchKeys: ['policyNumber', 'patientName', 'provider', 'plan'],
  statusKey: 'status',
  statusOptions: ['Active', 'Pending', 'Expired'],
  defaultValues: { status: 'Active', provider: 'BlueCross Health' }
};

const claimConfig: CrudPageConfig<InsuranceClaim> = {
  title: 'Insurance',
  description: 'Track claim submission, review progress, and payer outcomes.',
  endpoint: '/insurance/claims',
  entityName: 'Claims',
  singularName: 'Claim',
  fallback: mockClaims,
  columns: claimColumns,
  fields: [
    { key: 'claimNumber', label: 'Claim number', required: true, placeholder: 'CLM-00000' },
    { key: 'patientName', label: 'Patient', required: true },
    { key: 'provider', label: 'Provider', type: 'select', options: ['BlueCross Health', 'Meridian Care', 'Northstar Health'], required: true },
    { key: 'amount', label: 'Amount', type: 'number', min: 0, required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Draft', 'Under Review', 'Approved', 'Paid', 'Rejected'], required: true },
    { key: 'submittedAt', label: 'Submitted date', type: 'date', required: true }
  ],
  searchKeys: ['claimNumber', 'patientName', 'provider'],
  statusKey: 'status',
  statusOptions: ['Draft', 'Under Review', 'Approved', 'Paid', 'Rejected'],
  defaultValues: { status: 'Draft', amount: 0, provider: 'BlueCross Health' }
};

export default function InsurancePage() {
  const [activeTab, setActiveTab] = useState<'policies' | 'claims'>('policies');

  return (
    <div className="page-stack">
      <div className="tab-nav" role="tablist" aria-label="Insurance sections">
        <button className={`tab-button ${activeTab === 'policies' ? 'tab-active' : ''}`} type="button" role="tab" aria-selected={activeTab === 'policies'} onClick={() => setActiveTab('policies')}>
          Policies
        </button>
        <button className={`tab-button ${activeTab === 'claims' ? 'tab-active' : ''}`} type="button" role="tab" aria-selected={activeTab === 'claims'} onClick={() => setActiveTab('claims')}>
          Claims
        </button>
      </div>
      {activeTab === 'policies' ? <CrudPage config={policyConfig} /> : <CrudPage config={claimConfig} />}
    </div>
  );
}

import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockInvoices } from '../services/mockData';
import type { Invoice, TableColumn } from '../types';

const currency = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0
});

const columns: TableColumn<Invoice>[] = [
  {
    key: 'invoiceNumber',
    header: 'Invoice',
    sortable: true,
    render: (row) => <strong>{row.invoiceNumber}</strong>
  },
  { key: 'patientName', header: 'Patient', sortable: true },
  { key: 'amount', header: 'Amount', sortable: true, align: 'right', render: (row) => currency.format(row.amount) },
  statusColumn<Invoice>('status'),
  { key: 'issuedAt', header: 'Issued', sortable: true },
  { key: 'dueDate', header: 'Due', sortable: true },
  { key: 'method', header: 'Method' }
];

const config: CrudPageConfig<Invoice> = {
  title: 'Billing',
  description: 'Manage invoices, payment progress, and revenue follow-up in one operational view.',
  endpoint: '/billing/invoices',
  entityName: 'Invoices',
  singularName: 'Invoice',
  fallback: mockInvoices,
  columns,
  fields: [
    { key: 'invoiceNumber', label: 'Invoice number', required: true, placeholder: 'INV-2026-0000' },
    { key: 'patientName', label: 'Patient', required: true },
    { key: 'amount', label: 'Amount', type: 'number', min: 0, required: true },
    { key: 'currency', label: 'Currency', type: 'select', options: ['USD', 'EUR', 'GBP'], required: true },
    { key: 'status', label: 'Status', type: 'select', options: ['Pending', 'Paid', 'Overdue'], required: true },
    { key: 'issuedAt', label: 'Issued date', type: 'date', required: true },
    { key: 'dueDate', label: 'Due date', type: 'date', required: true },
    { key: 'method', label: 'Payment method', type: 'select', options: ['Card', 'Insurance', 'Bank Transfer', 'Cash'], required: true }
  ],
  searchKeys: ['invoiceNumber', 'patientName', 'method'],
  statusKey: 'status',
  statusOptions: ['Pending', 'Paid', 'Overdue'],
  defaultValues: { status: 'Pending', currency: 'USD', method: 'Card', amount: 0 }
};

export default function BillingPage() {
  return <CrudPage config={config} />;
}

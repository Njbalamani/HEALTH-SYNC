import { useState } from 'react';
import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockAdminUsers, mockAuditLogs } from '../services/mockData';
import type { AdminUser, AuditLog, Role, TableColumn } from '../types';

const userColumns: TableColumn<AdminUser>[] = [
  {
    key: 'name',
    header: 'User',
    sortable: true,
    render: (row) => (
      <div className="cell-primary">
        <strong>{row.name}</strong>
        <small>{row.email}</small>
      </div>
    )
  },
  { key: 'roles', header: 'Roles', sortable: true, render: (row) => <div className="role-tags">{row.roles.map((role) => <span className="role-tag" key={role}>{role}</span>)}</div> },
  statusColumn<AdminUser>('status'),
  { key: 'lastActive', header: 'Last active', sortable: true }
];

const auditColumns: TableColumn<AuditLog>[] = [
  { key: 'actor', header: 'Actor', sortable: true },
  { key: 'action', header: 'Action', sortable: true, render: (row) => <span className="audit-action">{row.action}</span> },
  { key: 'resource', header: 'Resource' },
  statusColumn<AuditLog>('status'),
  { key: 'timestamp', header: 'Timestamp', sortable: true },
  { key: 'ipAddress', header: 'IP address' }
];

const userConfig: CrudPageConfig<AdminUser> = {
  title: 'Administration',
  description: 'Manage platform access, role assignments, and account standing for your organization.',
  endpoint: '/admin/users',
  entityName: 'Users',
  singularName: 'User',
  fallback: mockAdminUsers,
  columns: userColumns,
  fields: [
    { key: 'name', label: 'Full name', required: true },
    { key: 'email', label: 'Email', type: 'email', required: true },
    { key: 'roles', label: 'Roles', required: true, helper: 'Comma-separated roles such as DOCTOR, NURSE, or BILLING_OFFICER.' },
    { key: 'status', label: 'Status', type: 'select', options: ['Active', 'Invited', 'Suspended'], required: true },
    { key: 'lastActive', label: 'Last active', placeholder: 'YYYY-MM-DD HH:mm' }
  ],
  searchKeys: ['name', 'email', 'roles'],
  statusKey: 'status',
  statusOptions: ['Active', 'Invited', 'Suspended'],
  defaultValues: { status: 'Invited', roles: ['PATIENT'] as Role[] }
};

const auditConfig: CrudPageConfig<AuditLog> = {
  title: 'Administration',
  description: 'Review security and operational events recorded across the platform.',
  endpoint: '/admin/audit-logs',
  entityName: 'Audit Logs',
  singularName: 'Log',
  fallback: mockAuditLogs,
  columns: auditColumns,
  fields: [],
  searchKeys: ['actor', 'action', 'resource', 'ipAddress'],
  statusKey: 'status',
  statusOptions: ['Success', 'Failed'],
  readOnly: true
};

export default function AdministrationPage() {
  const [activeTab, setActiveTab] = useState<'users' | 'logs'>('users');

  return (
    <div className="page-stack">
      <div className="tab-nav" role="tablist" aria-label="Administration sections">
        <button className={`tab-button ${activeTab === 'users' ? 'tab-active' : ''}`} type="button" role="tab" aria-selected={activeTab === 'users'} onClick={() => setActiveTab('users')}>
          Users
        </button>
        <button className={`tab-button ${activeTab === 'logs' ? 'tab-active' : ''}`} type="button" role="tab" aria-selected={activeTab === 'logs'} onClick={() => setActiveTab('logs')}>
          Audit Logs
        </button>
      </div>
      {activeTab === 'users' ? <CrudPage config={userConfig} /> : <CrudPage config={auditConfig} />}
    </div>
  );
}

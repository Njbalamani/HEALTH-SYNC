import {
  useEffect,
  useId,
  useMemo,
  useState,
  type FormEvent
} from 'react';
import { PageHeader } from './PageHeader';
import { DataTable } from './DataTable';
import { Icon } from './Icon';
import { StatusBadge } from './StatusBadge';
import { useResource } from '../hooks/useResource';
import { resourceService } from '../services/resources';
import type { ResourceEntity, Role, TableColumn } from '../types';

type FormFieldType = 'text' | 'number' | 'email' | 'date' | 'time' | 'select' | 'textarea';

export interface ResourceField<T> {
  key: Extract<keyof T, string>;
  label: string;
  type?: FormFieldType;
  options?: readonly string[];
  required?: boolean;
  placeholder?: string;
  min?: number;
  helper?: string;
}

export interface CrudPageConfig<T extends ResourceEntity> {
  title: string;
  description: string;
  endpoint: string;
  entityName: string;
  singularName?: string;
  fallback: T[];
  columns: TableColumn<T>[];
  fields: ResourceField<T>[];
  searchKeys: Extract<keyof T, string>[];
  statusKey?: Extract<keyof T, string>;
  statusOptions?: string[];
  defaultValues?: Partial<T>;
  readOnly?: boolean;
}

function formatFieldValue(value: unknown): string {
  if (value === null || value === undefined) {
    return '';
  }
  if (Array.isArray(value)) {
    return value.join(', ');
  }
  return String(value);
}

function getRowValue<T extends ResourceEntity>(row: T, key: Extract<keyof T, string>): unknown {
  return row[key];
}

export function CrudPage<T extends ResourceEntity>({ config }: { config: CrudPageConfig<T> }) {
  const resource = useResource<T>(config.endpoint, config.fallback);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('all');
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<T | null>(null);
  const [formValues, setFormValues] = useState<Record<string, string>>({});
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [saving, setSaving] = useState(false);
  const formTitleId = useId();

  useEffect(() => {
    if (!formOpen) {
      return;
    }
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setFormOpen(false);
        setFormErrors({});
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [formOpen]);

  const statusOptions = useMemo(() => {
    if (config.statusOptions) {
      return config.statusOptions;
    }
    if (!config.statusKey) {
      return [];
    }
    return Array.from(
      new Set(resource.data.map((row) => formatFieldValue(getRowValue(row, config.statusKey as Extract<keyof T, string>))).filter(Boolean))
    );
  }, [config.statusKey, config.statusOptions, resource.data]);

  const filteredData = useMemo(() => {
    const query = search.trim().toLowerCase();
    return resource.data.filter((row) => {
      const matchesSearch =
        query === '' ||
        config.searchKeys.some((key) => formatFieldValue(getRowValue(row, key)).toLowerCase().includes(query));
      const statusValue = config.statusKey ? formatFieldValue(getRowValue(row, config.statusKey)) : '';
      const matchesStatus = statusFilter === 'all' || statusValue === statusFilter;
      return matchesSearch && matchesStatus;
    });
  }, [config.searchKeys, config.statusKey, resource.data, search, statusFilter]);

  const tableColumns: TableColumn<T>[] = config.readOnly
    ? config.columns
    : [
        ...config.columns,
        {
          key: 'actions',
          header: 'Actions',
          align: 'right',
          width: '120px',
          render: (row) => (
            <div className="row-actions">
              <button
                className="icon-button"
                type="button"
                aria-label={`Edit ${config.singularName || config.entityName}`}
                onClick={() => openEdit(row)}
              >
                <Icon name="edit" size={16} />
              </button>
              <button
                className="icon-button danger"
                type="button"
                aria-label={`Delete ${config.singularName || config.entityName}`}
                onClick={() => void handleDelete(row)}
              >
                <Icon name="trash" size={16} />
              </button>
            </div>
          )
        }
      ];

  function valuesFromRow(row?: T): Record<string, string> {
    const values: Record<string, string> = {};
    config.fields.forEach((field) => {
      const value = row ? row[field.key] : config.defaultValues?.[field.key];
      values[field.key] = formatFieldValue(value);
    });
    return values;
  }

  function openCreate() {
    setEditing(null);
    setFormValues(valuesFromRow());
    setFormErrors({});
    setFormOpen(true);
  }

  function openEdit(row: T) {
    setEditing(row);
    setFormValues(valuesFromRow(row));
    setFormErrors({});
    setFormOpen(true);
  }

  function validateForm(): Record<string, string> {
    const errors: Record<string, string> = {};
    config.fields.forEach((field) => {
      const value = formValues[field.key] ?? '';
      if (field.required && value.trim() === '') {
        errors[field.key] = `${field.label} is required`;
        return;
      }
      if (field.type === 'number' && value !== '') {
        const numericValue = Number(value);
        if (!Number.isFinite(numericValue)) {
          errors[field.key] = 'Enter a valid number';
        } else if (field.min !== undefined && numericValue < field.min) {
          errors[field.key] = `Minimum value is ${field.min}`;
        }
      }
      if (field.type === 'email' && value !== '' && !/^\S+@\S+\.\S+$/.test(value)) {
        errors[field.key] = 'Enter a valid email address';
      }
    });
    return errors;
  }

  function buildPayload(): Record<string, unknown> {
    const payload: Record<string, unknown> = {};
    config.fields.forEach((field) => {
      const rawValue = formValues[field.key] ?? '';
      if (field.key === 'roles') {
        payload[field.key] = rawValue
          .split(',')
          .map((role) => role.trim().toUpperCase())
          .filter(Boolean) as Role[];
        return;
      }
      if (field.type === 'number') {
        payload[field.key] = rawValue === '' ? 0 : Number(rawValue);
        return;
      }
      payload[field.key] = rawValue;
    });
    return payload;
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const errors = validateForm();
    setFormErrors(errors);
    if (Object.keys(errors).length > 0) {
      return;
    }

    const payload = buildPayload();
    setSaving(true);
    try {
      if (editing) {
        const updated = await resourceService.update<T>(config.endpoint, editing.id, payload);
        resource.setData((current) => current.map((item) => (item.id === editing.id ? updated : item)));
      } else {
        const created = await resourceService.create<T>(config.endpoint, payload);
        resource.setData((current) => [...current, created]);
      }
    } catch {
      resource.setOffline(true);
      if (editing) {
        resource.setData((current) =>
          current.map((item) => (item.id === editing.id ? ({ ...item, ...payload } as unknown as T) : item))
        );
      } else {
        const created = {
          ...(config.defaultValues || {}),
          ...payload,
          id: Date.now()
        } as unknown as T;
        resource.setData((current) => [...current, created]);
      }
    } finally {
      setSaving(false);
      setFormOpen(false);
      setFormErrors({});
    }
  }

  async function handleDelete(row: T) {
    const name = config.singularName || config.entityName;
    if (!window.confirm(`Remove this ${name.toLowerCase()} record?`)) {
      return;
    }

    try {
      await resourceService.remove(config.endpoint, row.id);
    } catch {
      resource.setOffline(true);
    }
    resource.setData((current) => current.filter((item) => item.id !== row.id));
  }

  return (
    <div className="page-stack">
      <PageHeader
        eyebrow="HealthSync Operations"
        title={config.title}
        description={config.description}
        actions={
          <>
            <button className="btn btn-ghost" type="button" onClick={() => void resource.reload()}>
              <Icon name="refresh" size={17} />
              Refresh
            </button>
            {!config.readOnly && (
              <button className="btn btn-primary" type="button" onClick={openCreate}>
                <Icon name="plus" size={17} />
                Add {config.singularName || config.entityName}
              </button>
            )}
          </>
        }
      />

      {resource.offline && (
        <div className="notice notice-warning" role="status">
          <Icon name="info" size={18} />
          <span>
            Live API unavailable. Showing local demo data; changes stay in this browser session.
            {resource.error ? ` ${resource.error}` : ''}
          </span>
        </div>
      )}

      <section className="panel">
        <div className="toolbar">
          <label className="search-field">
            <Icon name="search" size={18} />
            <input
              type="search"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder={`Search ${config.entityName.toLowerCase()}…`}
              aria-label={`Search ${config.entityName}`}
            />
          </label>
          {config.statusKey && statusOptions.length > 0 && (
            <label className="filter-field">
              <Icon name="filter" size={17} />
              <select
                value={statusFilter}
                onChange={(event) => setStatusFilter(event.target.value)}
                aria-label={`Filter by status`}
              >
                <option value="all">All statuses</option>
                {statusOptions.map((option) => (
                  <option value={option} key={option}>{option}</option>
                ))}
              </select>
            </label>
          )}
          <span className="result-count">{filteredData.length} records</span>
        </div>

        <DataTable
          data={filteredData}
          columns={tableColumns}
          loading={resource.loading}
          emptyTitle={`No ${config.entityName.toLowerCase()} found`}
          emptyMessage="Try another search or add a new record."
        />
      </section>

      {formOpen && (
        <div
          className="modal-backdrop"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) {
              setFormOpen(false);
              setFormErrors({});
            }
          }}
        >
          <div className="modal-card" role="dialog" aria-modal="true" aria-labelledby={formTitleId}>
            <div className="modal-header">
              <div>
                <p className="page-eyebrow">{editing ? 'Update record' : 'New record'}</p>
                <h2 id={formTitleId}>
                  {editing ? `Edit ${config.singularName || config.entityName}` : `Add ${config.singularName || config.entityName}`}
                </h2>
              </div>
              <button className="icon-button" type="button" aria-label="Close form" onClick={() => setFormOpen(false)}>
                <Icon name="close" size={18} />
              </button>
            </div>
            <form onSubmit={(event) => void handleSubmit(event)} noValidate>
              <div className="modal-body form-grid">
                {config.fields.map((field, index) => (
                  <label className={`form-field ${field.type === 'textarea' ? 'form-field-wide' : ''}`} key={field.key}>
                    <span>{field.label}</span>
                    {field.type === 'select' ? (
                      <select
                        value={formValues[field.key] ?? ''}
                        onChange={(event) => setFormValues((current) => ({ ...current, [field.key]: event.target.value }))}
                        aria-invalid={Boolean(formErrors[field.key])}
                        autoFocus={index === 0}
                      >
                        <option value="">Select {field.label.toLowerCase()}</option>
                        {field.options?.map((option) => (
                          <option value={option} key={option}>{option}</option>
                        ))}
                      </select>
                    ) : field.type === 'textarea' ? (
                      <textarea
                        value={formValues[field.key] ?? ''}
                        onChange={(event) => setFormValues((current) => ({ ...current, [field.key]: event.target.value }))}
                        placeholder={field.placeholder}
                        aria-invalid={Boolean(formErrors[field.key])}
                        rows={3}
                        autoFocus={index === 0}
                      />
                    ) : (
                      <input
                        type={field.type || 'text'}
                        value={formValues[field.key] ?? ''}
                        onChange={(event) => setFormValues((current) => ({ ...current, [field.key]: event.target.value }))}
                        placeholder={field.placeholder}
                        min={field.min}
                        required={field.required}
                        aria-invalid={Boolean(formErrors[field.key])}
                        autoFocus={index === 0}
                      />
                    )}
                    {field.helper && !formErrors[field.key] && <small>{field.helper}</small>}
                    {formErrors[field.key] && <small className="field-error">{formErrors[field.key]}</small>}
                  </label>
                ))}
              </div>
              <div className="modal-footer">
                <button className="btn btn-ghost" type="button" onClick={() => setFormOpen(false)}>Cancel</button>
                <button className="btn btn-primary" type="submit" disabled={saving}>
                  {saving ? 'Saving…' : editing ? 'Save changes' : 'Create record'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export function statusColumn<T extends ResourceEntity>(
  key: Extract<keyof T, string>,
  header = 'Status'
): TableColumn<T> {
  return {
    key,
    header,
    render: (row) => <StatusBadge value={formatFieldValue(getRowValue(row, key))} />
  };
}

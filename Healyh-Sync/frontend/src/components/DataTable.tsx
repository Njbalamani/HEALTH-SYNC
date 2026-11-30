import { useMemo, useState } from 'react';
import type { TableColumn } from '../types';
import { EmptyState } from './EmptyState';

interface DataTableProps<T> {
  data: T[];
  columns: TableColumn<T>[];
  loading?: boolean;
  emptyTitle?: string;
  emptyMessage?: string;
  dense?: boolean;
  onRowClick?: (row: T) => void;
}

type SortDirection = 'asc' | 'desc';

interface SortState {
  key: string;
  direction: SortDirection;
}

function formatValue(value: unknown): string {
  if (value === null || value === undefined || value === '') {
    return '—';
  }
  if (Array.isArray(value)) {
    return value.join(', ');
  }
  if (typeof value === 'boolean') {
    return value ? 'Yes' : 'No';
  }
  return String(value);
}

function getSortValue(row: unknown, key: string): string | number {
  const value = (row as Record<string, unknown>)[key];
  if (typeof value === 'number') {
    return value;
  }
  if (Array.isArray(value)) {
    return value.join(' ').toLowerCase();
  }
  return formatValue(value).toLowerCase();
}

export function DataTable<T>({
  data,
  columns,
  loading = false,
  emptyTitle = 'No records found',
  emptyMessage = 'Adjust your filters or add a new record to get started.',
  dense = false,
  onRowClick
}: DataTableProps<T>) {
  const [sort, setSort] = useState<SortState | null>(null);

  const sortedData = useMemo(() => {
    if (!sort) {
      return data;
    }

    return [...data].sort((left, right) => {
      const leftValue = getSortValue(left, sort.key);
      const rightValue = getSortValue(right, sort.key);
      const comparison =
        typeof leftValue === 'number' && typeof rightValue === 'number'
          ? leftValue - rightValue
          : String(leftValue).localeCompare(String(rightValue));
      return sort.direction === 'asc' ? comparison : -comparison;
    });
  }, [data, sort]);

  function toggleSort(column: TableColumn<T>) {
    if (!column.sortable) {
      return;
    }
    setSort((current) => {
      if (current?.key !== column.key) {
        return { key: column.key, direction: 'asc' };
      }
      return current.direction === 'asc'
        ? { key: column.key, direction: 'desc' }
        : null;
    });
  }

  if (loading) {
    return (
      <div className="table-state">
        <div className="skeleton-table">
          {Array.from({ length: 6 }).map((_, index) => (
            <div className="skeleton-row" key={index}>
              <span /><span /><span /><span />
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (data.length === 0) {
    return <EmptyState title={emptyTitle} message={emptyMessage} icon="clipboard" />;
  }

  return (
    <div className={`table-wrap ${dense ? 'table-dense' : ''}`}>
      <table className="data-table">
        <thead>
          <tr>
            {columns.map((column) => {
              const sortDirection = sort?.key === column.key ? sort.direction : undefined;
              return (
                <th
                  key={column.key}
                  scope="col"
                  style={column.width ? { width: column.width } : undefined}
                  className={column.align ? `align-${column.align}` : undefined}
                  aria-sort={sortDirection ? (sortDirection === 'asc' ? 'ascending' : 'descending') : undefined}
                >
                  {column.sortable ? (
                    <button className="table-sort" type="button" onClick={() => toggleSort(column)}>
                      {column.header}
                      <span className={`sort-indicator ${sortDirection ? 'sort-active' : ''}`}>↕</span>
                    </button>
                  ) : (
                    column.header
                  )}
                </th>
              );
            })}
          </tr>
        </thead>
        <tbody>
          {sortedData.map((row, rowIndex) => (
            <tr
              key={(row as { id?: string | number }).id ?? rowIndex}
              className={onRowClick ? 'clickable-row' : undefined}
              onClick={onRowClick ? () => onRowClick(row) : undefined}
              tabIndex={onRowClick ? 0 : undefined}
              onKeyDown={onRowClick ? (event) => {
                if (event.key === 'Enter' || event.key === ' ') {
                  event.preventDefault();
                  onRowClick(row);
                }
              } : undefined}
            >
              {columns.map((column) => (
                <td key={column.key} className={column.align ? `align-${column.align}` : undefined}>
                  {column.render ? column.render(row) : formatValue((row as Record<string, unknown>)[column.key])}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

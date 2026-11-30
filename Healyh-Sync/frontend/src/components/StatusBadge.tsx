interface StatusBadgeProps {
  value: string;
}

const successStatuses = new Set(['active', 'available', 'confirmed', 'completed', 'paid', 'signed', 'approved', 'success', 'operational', 'in stock']);
const warningStatuses = new Set(['pending', 'observation', 'scheduled', 'in progress', 'cleaning', 'reserved', 'draft', 'under review', 'low stock', 'invited', 'checked in']);
const dangerStatuses = new Set(['cancelled', 'overdue', 'critical', 'rejected', 'failed', 'on leave', 'expired', 'high occupancy']);

function getTone(value: string): string {
  const normalized = value.trim().toLowerCase();
  if (successStatuses.has(normalized)) {
    return 'success';
  }
  if (warningStatuses.has(normalized)) {
    return 'warning';
  }
  if (dangerStatuses.has(normalized)) {
    return 'danger';
  }
  return 'info';
}

export function StatusBadge({ value }: StatusBadgeProps) {
  return <span className={`status-badge status-${getTone(value)}`}>{value}</span>;
}

import type { IconName } from './Icon';
import { Icon } from './Icon';

type StatTone = 'blue' | 'teal' | 'violet' | 'amber' | 'green' | 'rose';

interface StatCardProps {
  label: string;
  value: string | number;
  icon: IconName;
  tone?: StatTone;
  trend?: string;
  trendDirection?: 'up' | 'down';
  footer?: string;
}

export function StatCard({ label, value, icon, tone = 'blue', trend, trendDirection = 'up', footer }: StatCardProps) {
  return (
    <article className={`stat-card stat-${tone}`}>
      <div className="stat-card-head">
        <span className="stat-icon"><Icon name={icon} size={21} /></span>
        {trend && (
          <span className={`stat-trend ${trendDirection === 'down' ? 'trend-down' : 'trend-up'}`}>
            <Icon name={trendDirection === 'down' ? 'trendDown' : 'trendUp'} size={14} />
            {trend}
          </span>
        )}
      </div>
      <p className="stat-label">{label}</p>
      <strong className="stat-value">{value}</strong>
      {footer && <small className="stat-footer">{footer}</small>}
    </article>
  );
}

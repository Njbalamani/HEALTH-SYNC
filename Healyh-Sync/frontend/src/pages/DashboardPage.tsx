import { Bar, Doughnut } from 'react-chartjs-2';
import type { ChartOptions } from 'chart.js';
import { Link } from 'react-router-dom';
import { DataTable } from '../components/DataTable';
import { Icon, type IconName } from '../components/Icon';
import { PageHeader } from '../components/PageHeader';
import { StatCard } from '../components/StatCard';
import { statusColumn } from '../components/CrudPage';
import { useResource } from '../hooks/useResource';
import { useSummary } from '../hooks/useSummary';
import { mockAppointments, mockAppointmentTrend } from '../services/mockData';
import type { Appointment, TableColumn } from '../types';

const recentFallback = mockAppointments.slice(0, 5);

const appointmentColumns: TableColumn<Appointment>[] = [
  { key: 'patientName', header: 'Patient', sortable: true, render: (row) => <strong>{row.patientName}</strong> },
  { key: 'doctorName', header: 'Provider', sortable: true },
  { key: 'time', header: 'Time', sortable: true },
  { key: 'department', header: 'Department' },
  statusColumn<Appointment>('status')
];

const appointmentChartData = {
  labels: mockAppointmentTrend.map((item) => item.day),
  datasets: [
    {
      label: 'Scheduled',
      data: mockAppointmentTrend.map((item) => item.appointments),
      backgroundColor: 'rgba(23, 105, 224, 0.86)',
      borderRadius: 8,
      borderSkipped: false as const,
      maxBarThickness: 26
    },
    {
      label: 'Completed',
      data: mockAppointmentTrend.map((item) => item.completed),
      backgroundColor: 'rgba(14, 165, 164, 0.85)',
      borderRadius: 8,
      borderSkipped: false as const,
      maxBarThickness: 26
    }
  ]
};

const appointmentChartOptions: ChartOptions<'bar'> = {
  responsive: true,
  maintainAspectRatio: false,
  interaction: { mode: 'index', intersect: false },
  plugins: {
    legend: { position: 'bottom', labels: { usePointStyle: true, boxWidth: 8, color: '#64748b' } },
    tooltip: { backgroundColor: '#071a2f', padding: 12, cornerRadius: 10 }
  },
  scales: {
    x: { grid: { display: false }, ticks: { color: '#64748b' } },
    y: { beginAtZero: true, grid: { color: 'rgba(148, 163, 184, 0.18)' }, ticks: { color: '#64748b' } }
  }
};

const bedChartData = {
  labels: ['Occupied', 'Available'],
  datasets: [
    {
      data: [78.4, 21.6],
      backgroundColor: ['#1769e0', '#dbeafe'],
      borderWidth: 0,
      hoverOffset: 6
    }
  ]
};

const bedChartOptions: ChartOptions<'doughnut'> = {
  responsive: true,
  maintainAspectRatio: false,
  cutout: '76%',
  plugins: {
    legend: { position: 'bottom', labels: { usePointStyle: true, boxWidth: 8, color: '#64748b' } },
    tooltip: { backgroundColor: '#071a2f', padding: 12, cornerRadius: 10 }
  }
};

const quickLinks: { label: string; description: string; icon: IconName; path: string }[] = [
  { label: 'Register patient', description: 'Add a new patient record', icon: 'patients', path: '/patients' },
  { label: 'Schedule visit', description: 'Coordinate the daily roster', icon: 'calendar', path: '/appointments' },
  { label: 'Bed assignment', description: 'Review capacity and placement', icon: 'bed', path: '/beds' },
  { label: 'View analytics', description: 'Explore operational trends', icon: 'analytics', path: '/analytics' }
];

export default function DashboardPage() {
  const summary = useSummary();
  const appointments = useResource<Appointment>('/appointments', recentFallback);

  return (
    <div className="page-stack">
      <PageHeader
        eyebrow="Hospital Dashboard"
        title="Good morning, welcome back."
        description="Here is the current picture across your hospital, updated from every connected department."
        actions={
          <button className="btn btn-ghost" type="button" onClick={() => { void summary.reload(); void appointments.reload(); }}>
            <Icon name="refresh" size={17} />
            Refresh data
          </button>
        }
      />

      {(summary.offline || appointments.offline) && (
        <div className="notice notice-warning" role="status">
          <Icon name="info" size={18} />
          <span>Live API unavailable. Dashboard metrics and activity use local demo data.</span>
        </div>
      )}

      <section className="stats-grid">
        <StatCard label="Total patients" value={summary.data.totalPatients.toLocaleString()} icon="patients" tone="blue" trend="8.2%" footer="vs previous month" />
        <StatCard label="Daily appointments" value={summary.data.dailyAppointments} icon="calendar" tone="teal" trend="12.4%" footer="scheduled today" />
        <StatCard label="Available doctors" value={summary.data.availableDoctors} icon="doctors" tone="violet" trend="3.1%" footer="on active roster" />
        <StatCard label="Bed occupancy" value={`${summary.data.bedOccupancyRate}%`} icon="bed" tone="amber" trend="2.6%" footer="across all wards" />
      </section>

      <section className="dashboard-grid">
        <article className="panel chart-panel chart-panel-large">
          <div className="panel-head">
            <div>
              <h2>Appointment activity</h2>
              <p>Scheduled and completed visits this week</p>
            </div>
            <span className="panel-tag">Last 7 days</span>
          </div>
          <div className="chart-container"><Bar data={appointmentChartData} options={appointmentChartOptions} /></div>
        </article>

        <article className="panel chart-panel">
          <div className="panel-head">
            <div>
              <h2>Bed capacity</h2>
              <p>Current occupancy distribution</p>
            </div>
          </div>
          <div className="chart-container chart-container-doughnut"><Doughnut data={bedChartData} options={bedChartOptions} /></div>
          <div className="chart-center-label"><strong>{summary.data.bedOccupancyRate}%</strong><span>occupied</span></div>
        </article>
      </section>

      <section className="dashboard-grid dashboard-grid-bottom">
        <article className="panel">
          <div className="panel-head">
            <div>
              <h2>Upcoming appointments</h2>
              <p>Today’s priority schedule</p>
            </div>
            <Link className="text-link" to="/appointments">View all <Icon name="arrowRight" size={15} /></Link>
          </div>
          <DataTable data={appointments.data.slice(0, 5)} columns={appointmentColumns} loading={appointments.loading} dense />
        </article>

        <article className="panel">
          <div className="panel-head">
            <div>
              <h2>Quick actions</h2>
              <p>Move directly into common workflows</p>
            </div>
          </div>
          <div className="quick-links">
            {quickLinks.map((link) => (
              <Link className="quick-link" to={link.path} key={link.label}>
                <span><Icon name={link.icon} size={19} /></span>
                <div><strong>{link.label}</strong><small>{link.description}</small></div>
                <Icon name="chevronRight" size={16} />
              </Link>
            ))}
          </div>
        </article>
      </section>
    </div>
  );
}

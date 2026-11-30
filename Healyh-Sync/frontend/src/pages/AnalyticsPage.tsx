import { Bar, Doughnut, Line } from 'react-chartjs-2';
import type { ChartOptions } from 'chart.js';
import { DataTable } from '../components/DataTable';
import { Icon } from '../components/Icon';
import { PageHeader } from '../components/PageHeader';
import { StatCard } from '../components/StatCard';
import { useSummary } from '../hooks/useSummary';
import { mockAppointmentTrend, mockRevenueTrend } from '../services/mockData';
import type { DepartmentStat, TableColumn } from '../types';

const currency = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0
});

const departmentColumns: TableColumn<DepartmentStat>[] = [
  { key: 'name', header: 'Department', sortable: true, render: (row) => <strong>{row.name}</strong> },
  { key: 'patients', header: 'Patients', sortable: true, align: 'right' },
  { key: 'appointments', header: 'Appointments', sortable: true, align: 'right' },
  {
    key: 'share',
    header: 'Share of visits',
    render: (row) => `${Math.round((row.appointments / 96) * 100)}%`
  }
];

const departmentData = {
  labels: ['Cardiology', 'Neurology', 'Orthopedics', 'General Medicine', 'Pediatrics'],
  datasets: [
    {
      label: 'Patients',
      data: [284, 198, 246, 356, 200],
      backgroundColor: 'rgba(23, 105, 224, 0.88)',
      borderRadius: 8,
      borderSkipped: false as const,
      maxBarThickness: 30
    },
    {
      label: 'Appointments',
      data: [22, 18, 21, 25, 10],
      backgroundColor: 'rgba(14, 165, 164, 0.86)',
      borderRadius: 8,
      borderSkipped: false as const,
      maxBarThickness: 30
    }
  ]
};

const barOptions: ChartOptions<'bar'> = {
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

const revenueData = {
  labels: mockRevenueTrend.map((item) => item.month),
  datasets: [
    {
      label: 'Revenue',
      data: mockRevenueTrend.map((item) => item.revenue),
      borderColor: '#1769e0',
      backgroundColor: 'rgba(23, 105, 224, 0.12)',
      pointBackgroundColor: '#1769e0',
      pointBorderColor: '#ffffff',
      pointBorderWidth: 2,
      pointRadius: 4,
      tension: 0.38,
      fill: true
    },
    {
      label: 'Expenses',
      data: mockRevenueTrend.map((item) => item.expenses),
      borderColor: '#0ea5a4',
      backgroundColor: 'rgba(14, 165, 164, 0.08)',
      pointBackgroundColor: '#0ea5a4',
      pointBorderColor: '#ffffff',
      pointBorderWidth: 2,
      pointRadius: 4,
      tension: 0.38,
      fill: true
    }
  ]
};

const lineOptions: ChartOptions<'line'> = {
  responsive: true,
  maintainAspectRatio: false,
  interaction: { mode: 'index', intersect: false },
  plugins: {
    legend: { position: 'bottom', labels: { usePointStyle: true, boxWidth: 8, color: '#64748b' } },
    tooltip: {
      backgroundColor: '#071a2f',
      padding: 12,
      cornerRadius: 10,
      callbacks: {
        label: (context) => `${context.dataset.label}: ${currency.format(Number(context.parsed.y ?? 0))}`
      }
    }
  },
  scales: {
    x: { grid: { display: false }, ticks: { color: '#64748b' } },
    y: {
      beginAtZero: false,
      grid: { color: 'rgba(148, 163, 184, 0.18)' },
      ticks: { color: '#64748b', callback: (value) => currency.format(Number(value)) }
    }
  }
};

const weeklyData = {
  labels: mockAppointmentTrend.map((item) => item.day),
  datasets: [
    {
      label: 'Scheduled appointments',
      data: mockAppointmentTrend.map((item) => item.appointments),
      borderColor: '#7c3aed',
      backgroundColor: 'rgba(124, 58, 237, 0.1)',
      pointBackgroundColor: '#7c3aed',
      pointRadius: 4,
      tension: 0.35,
      fill: true
    }
  ]
};

const weeklyOptions: ChartOptions<'line'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { display: false },
    tooltip: { backgroundColor: '#071a2f', padding: 12, cornerRadius: 10 }
  },
  scales: {
    x: { grid: { display: false }, ticks: { color: '#64748b' } },
    y: { beginAtZero: true, grid: { color: 'rgba(148, 163, 184, 0.18)' }, ticks: { color: '#64748b' } }
  }
};

const occupancyData = {
  labels: ['Occupied', 'Available'],
  datasets: [
    {
      data: [78.4, 21.6],
      backgroundColor: ['#0ea5a4', '#e2e8f0'],
      borderWidth: 0,
      hoverOffset: 6
    }
  ]
};

const occupancyOptions: ChartOptions<'doughnut'> = {
  responsive: true,
  maintainAspectRatio: false,
  cutout: '74%',
  plugins: {
    legend: { position: 'bottom', labels: { usePointStyle: true, boxWidth: 8, color: '#64748b' } },
    tooltip: { backgroundColor: '#071a2f', padding: 12, cornerRadius: 10 }
  }
};

export default function AnalyticsPage() {
  const summary = useSummary();

  return (
    <div className="page-stack">
      <PageHeader
        eyebrow="Executive Insights"
        title="Analytics"
        description="Understand demand, capacity, and financial performance across the enterprise."
        actions={
          <button className="btn btn-ghost" type="button" onClick={() => void summary.reload()}>
            <Icon name="refresh" size={17} />
            Refresh data
          </button>
        }
      />

      {summary.offline && (
        <div className="notice notice-warning" role="status">
          <Icon name="info" size={18} />
          <span>Live analytics API unavailable. Showing local demo metrics.</span>
        </div>
      )}

      <section className="stats-grid">
        <StatCard label="Patient population" value={summary.data.totalPatients.toLocaleString()} icon="patients" tone="blue" trend="8.2%" />
        <StatCard label="Lab requests" value={summary.data.labRequests} icon="flask" tone="teal" trend="4.8%" />
        <StatCard label="Inventory items" value={summary.data.inventoryItems} icon="pill" tone="violet" trend="1.9%" />
        <StatCard label="Revenue" value={currency.format(summary.data.revenue)} icon="chart" tone="green" trend="6.4%" />
      </section>

      <section className="dashboard-grid">
        <article className="panel chart-panel chart-panel-large">
          <div className="panel-head">
            <div><h2>Department performance</h2><p>Patient volume and appointment demand</p></div>
            <span className="panel-tag">Current month</span>
          </div>
          <div className="chart-container"><Bar data={departmentData} options={barOptions} /></div>
        </article>
        <article className="panel chart-panel">
          <div className="panel-head"><div><h2>Bed occupancy</h2><p>Capacity across all wards</p></div></div>
          <div className="chart-container chart-container-doughnut"><Doughnut data={occupancyData} options={occupancyOptions} /></div>
          <div className="chart-center-label"><strong>{summary.data.bedOccupancyRate}%</strong><span>occupied</span></div>
        </article>
      </section>

      <section className="dashboard-grid">
        <article className="panel chart-panel chart-panel-large">
          <div className="panel-head"><div><h2>Revenue trend</h2><p>Revenue and expenses over six months</p></div></div>
          <div className="chart-container"><Line data={revenueData} options={lineOptions} /></div>
        </article>
        <article className="panel chart-panel">
          <div className="panel-head"><div><h2>Appointment demand</h2><p>Weekly scheduled volume</p></div></div>
          <div className="chart-container"><Line data={weeklyData} options={weeklyOptions} /></div>
        </article>
      </section>

      <section className="panel">
        <div className="panel-head">
          <div><h2>Department breakdown</h2><p>Operational distribution by service line</p></div>
        </div>
        <DataTable data={summary.data.departmentStats} columns={departmentColumns} loading={summary.loading} />
      </section>
    </div>
  );
}

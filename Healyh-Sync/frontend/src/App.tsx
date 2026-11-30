import { Navigate, Route, Routes } from 'react-router-dom';
import { AppShell } from './components/AppShell';
import { ProtectedRoute } from './components/ProtectedRoute';
import AdministrationPage from './pages/AdministrationPage';
import AnalyticsPage from './pages/AnalyticsPage';
import AppointmentsPage from './pages/AppointmentsPage';
import BillingPage from './pages/BillingPage';
import BedsPage from './pages/BedsPage';
import DashboardPage from './pages/DashboardPage';
import DoctorsPage from './pages/DoctorsPage';
import InsurancePage from './pages/InsurancePage';
import LaboratoryPage from './pages/LaboratoryPage';
import LandingPage from './pages/LandingPage';
import LoginPage from './pages/LoginPage';
import MedicalRecordsPage from './pages/MedicalRecordsPage';
import PatientsPage from './pages/PatientsPage';
import PharmacyPage from './pages/PharmacyPage';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppShell />}>
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/patients" element={<PatientsPage />} />
          <Route path="/appointments" element={<AppointmentsPage />} />
          <Route path="/doctors" element={<DoctorsPage />} />
          <Route path="/medical-records" element={<MedicalRecordsPage />} />
          <Route path="/pharmacy" element={<PharmacyPage />} />
          <Route path="/laboratory" element={<LaboratoryPage />} />
          <Route path="/billing" element={<BillingPage />} />
          <Route path="/insurance" element={<InsurancePage />} />
          <Route path="/beds" element={<BedsPage />} />
          <Route path="/analytics" element={<AnalyticsPage />} />
          <Route path="/administration" element={<AdministrationPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

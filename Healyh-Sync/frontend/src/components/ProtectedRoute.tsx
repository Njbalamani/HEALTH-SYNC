import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { routeAccess } from '../config/navigation';
import { useAuth } from '../context/AuthContext';

export function ProtectedRoute() {
  const { isAuthenticated, isLoading, canAccess } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="route-loader" role="status" aria-live="polite">
        <span className="loader-ring" />
        <p>Preparing your workspace…</p>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }

  const allowedRoles = routeAccess[location.pathname];
  if (!canAccess(allowedRoles)) {
    return <Navigate to="/dashboard" replace />;
  }

  return <Outlet />;
}

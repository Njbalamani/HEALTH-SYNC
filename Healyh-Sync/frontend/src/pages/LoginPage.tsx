import { useState, type FormEvent } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { Icon } from '../components/Icon';
import { roleNotes } from '../config/navigation';
import { useAuth } from '../context/AuthContext';
import { getErrorMessage, getFieldErrors } from '../services/api';
import type { Role } from '../types';

export default function LoginPage() {
  const { isAuthenticated, login, startDemoSession } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [selectedRole, setSelectedRole] = useState<Role>('HOSPITAL_ADMIN');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />;
  }

  const destination = (location.state as { from?: string } | null)?.from || '/dashboard';

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    setFieldErrors({});
    setLoading(true);

    try {
      await login(email, password);
      navigate(destination, { replace: true });
    } catch (requestError) {
      setError(getErrorMessage(requestError));
      setFieldErrors(getFieldErrors(requestError));
    } finally {
      setLoading(false);
    }
  }

  function handleDemo() {
    startDemoSession(selectedRole);
    navigate('/dashboard', { replace: true });
  }

  return (
    <div className="auth-layout">
      <section className="auth-panel">
        <Link className="auth-brand" to="/">
          <span className="brand-mark"><Icon name="heartPulse" size={22} /></span>
          <span><strong>HealthSync</strong><small>Enterprise Care Platform</small></span>
        </Link>
        <div className="auth-panel-content">
          <span className="hero-badge"><Icon name="shield" size={15} /> Secure enterprise access</span>
          <h2>Every department. One clear view.</h2>
          <p>
            A single workspace for patient flow, clinical teams, pharmacy, laboratory,
            revenue, and governance.
          </p>
          <div className="auth-highlights">
            <div><Icon name="activity" size={18} /><span>Live operational visibility</span></div>
            <div><Icon name="users" size={18} /><span>Role-based team workspaces</span></div>
            <div><Icon name="chart" size={18} /><span>Decision-ready analytics</span></div>
          </div>
        </div>
        <div className="auth-panel-footer">
          <span className="live-pill"><span /> Platform online</span>
          <small>Authorized personnel only</small>
        </div>
      </section>

      <section className="auth-form-panel">
        <div className="auth-form-wrap">
          <div className="auth-form-heading">
            <p className="page-eyebrow">Welcome back</p>
            <h1>Sign in to your workspace</h1>
            <p>Use credentials issued by your hospital administrator.</p>
          </div>

          <form className="auth-form" onSubmit={(event) => void handleSubmit(event)} noValidate>
            <label className="form-field">
              <span>Email address</span>
              <div className="input-with-icon">
                <Icon name="mail" size={18} />
                <input
                  type="email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  placeholder="name@hospital.com"
                  autoComplete="email"
                  required
                  aria-invalid={Boolean(fieldErrors.email)}
                />
              </div>
              {fieldErrors.email && <small className="field-error">{fieldErrors.email}</small>}
            </label>

            <label className="form-field">
              <span>Password</span>
              <div className="input-with-icon">
                <Icon name="lock" size={18} />
                <input
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Enter your password"
                  autoComplete="current-password"
                  required
                  aria-invalid={Boolean(fieldErrors.password)}
                />
                <button className="password-toggle" type="button" aria-label={showPassword ? 'Hide password' : 'Show password'} onClick={() => setShowPassword((current) => !current)}>
                  <Icon name={showPassword ? 'eyeOff' : 'eye'} size={18} />
                </button>
              </div>
              {fieldErrors.password && <small className="field-error">{fieldErrors.password}</small>}
            </label>

            {error && (
              <div className="notice notice-danger" role="alert">
                <Icon name="warning" size={18} />
                <span>{error}</span>
              </div>
            )}

            <button className="btn btn-primary btn-block" type="submit" disabled={loading}>
              {loading ? 'Signing in…' : 'Sign in securely'}
              {!loading && <Icon name="arrowRight" size={18} />}
            </button>
          </form>

          <div className="auth-divider"><span>Or preview the experience</span></div>

          <div className="demo-panel">
            <div className="demo-panel-head">
              <div>
                <strong>Demo workspace</strong>
                <small>Preview the interface without patient data.</small>
              </div>
              <label className="demo-role-select">
                <span className="sr-only">Demo role</span>
                <select value={selectedRole} onChange={(event) => setSelectedRole(event.target.value as Role)}>
                  {roleNotes.map((note) => (
                    <option value={note.role} key={note.role}>{note.title}</option>
                  ))}
                </select>
              </label>
            </div>
            <p className="demo-note">
              {roleNotes.find((note) => note.role === selectedRole)?.note}
            </p>
            <button className="btn btn-outline btn-block" type="button" onClick={handleDemo}>
              <Icon name="spark" size={17} />
              Continue as {roleNotes.find((note) => note.role === selectedRole)?.title}
            </button>
          </div>

          <p className="auth-footer-note">
            Need access? Contact your hospital administrator or return to the <Link to="/">platform overview</Link>.
          </p>
        </div>
      </section>
    </div>
  );
}

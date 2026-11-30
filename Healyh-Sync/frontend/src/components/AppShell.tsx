import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { navigationItems, roleNotes } from '../config/navigation';
import { useAuth } from '../context/AuthContext';
import { Icon } from './Icon';

const sections = [
  { key: 'workspace', label: 'Workspace' },
  { key: 'operations', label: 'Operations' },
  { key: 'system', label: 'System' }
] as const;

export function AppShell() {
  const { user, canAccess, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  useEffect(() => {
    setSidebarOpen(false);
  }, [location.pathname]);

  const currentItem = navigationItems.find((item) => item.path === location.pathname);
  const roleTitle = roleNotes.find((note) => user?.roles.includes(note.role))?.title || 'Care Team';
  const initials = (user?.name || 'HS')
    .split(' ')
    .map((part) => part[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  async function handleLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app-shell">
      {sidebarOpen && <button className="sidebar-overlay" aria-label="Close navigation" onClick={() => setSidebarOpen(false)} />}
      <aside className={`sidebar ${sidebarOpen ? 'sidebar-open' : ''}`}>
        <div className="sidebar-brand">
          <span className="brand-mark"><Icon name="heartPulse" size={22} /></span>
          <span className="brand-copy">
            <strong>HealthSync</strong>
            <small>Enterprise Care</small>
          </span>
          <button className="icon-button sidebar-close" type="button" aria-label="Close navigation" onClick={() => setSidebarOpen(false)}>
            <Icon name="close" size={18} />
          </button>
        </div>

        <nav className="sidebar-nav" aria-label="Primary navigation">
          {sections.map((section) => {
            const items = navigationItems.filter(
              (item) => item.section === section.key && canAccess(item.roles)
            );
            if (items.length === 0) {
              return null;
            }

            return (
              <div className="nav-section" key={section.key}>
                <p className="nav-section-label">{section.label}</p>
                {items.map((item) => (
                  <NavLink
                    key={item.path}
                    to={item.path}
                    className={({ isActive }) => `nav-link ${isActive ? 'nav-link-active' : ''}`}
                  >
                    <Icon name={item.icon} size={19} />
                    <span>{item.label}</span>
                    <Icon name="chevronRight" size={15} className="nav-chevron" />
                  </NavLink>
                ))}
              </div>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div className="support-card">
            <span className="support-icon"><Icon name="shield" size={18} /></span>
            <div>
              <strong>Secure Session</strong>
              <small>HIPAA-ready workspace</small>
            </div>
          </div>
          <button className="sidebar-logout" type="button" onClick={() => void handleLogout()}>
            <Icon name="logout" size={18} />
            <span>Sign out</span>
          </button>
        </div>
      </aside>

      <div className="app-main">
        <header className="topbar">
          <div className="topbar-left">
            <button className="icon-button menu-button" type="button" aria-label="Open navigation" onClick={() => setSidebarOpen(true)}>
              <Icon name="menu" size={20} />
            </button>
            <div className="breadcrumb">
              <span>HealthSync</span>
              <Icon name="chevronRight" size={14} />
              <strong>{currentItem?.label || 'Workspace'}</strong>
            </div>
          </div>
          <div className="topbar-right">
            <button className="topbar-action" type="button" aria-label="Notifications">
              <Icon name="bell" size={19} />
              <span className="notification-dot" />
            </button>
            <div className="topbar-divider" />
            <div className="user-chip">
              <span className="avatar">{initials}</span>
              <span className="user-meta">
                <strong>{user?.name || 'Care Team'}</strong>
                <small>{roleTitle}</small>
              </span>
              <Icon name="chevronDown" size={15} className="user-chevron" />
            </div>
          </div>
        </header>
        <main className="content-area">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

import { Link } from 'react-router-dom';
import { Icon, type IconName } from '../components/Icon';
import { useAuth } from '../context/AuthContext';

const features: { icon: IconName; title: string; description: string }[] = [
  { icon: 'patients', title: 'Unified patient record', description: 'Bring demographics, visits, and documentation into a single operational timeline.' },
  { icon: 'calendar', title: 'Scheduling intelligence', description: 'Coordinate appointments and provider availability across every department.' },
  { icon: 'pill', title: 'Pharmacy visibility', description: 'Monitor stock, reorder thresholds, and expiry dates from one dashboard.' },
  { icon: 'flask', title: 'Laboratory tracking', description: 'Follow request priority and turnaround without losing sight of pending work.' },
  { icon: 'card', title: 'Revenue clarity', description: 'Connect invoices, policies, and claims with clear financial reporting.' },
  { icon: 'shield', title: 'Role-based access', description: 'Give every team member the right workspace with secure, managed permissions.' }
];

const workflow: { step: string; title: string; description: string }[] = [
  { step: '01', title: 'Register', description: 'Create a patient record once and keep every department aligned.' },
  { step: '02', title: 'Schedule', description: 'Match patients with available providers and clinical resources.' },
  { step: '03', title: 'Deliver care', description: 'Update records, pharmacy, laboratory, and bed status in real time.' },
  { step: '04', title: 'Reconcile', description: 'Close the loop with billing, insurance, and executive analytics.' }
];

export default function LandingPage() {
  const { isAuthenticated } = useAuth();
  const primaryHref = isAuthenticated ? '/dashboard' : '/login';

  return (
    <div className="landing">
      <header className="landing-header">
        <Link className="landing-brand" to="/">
          <span className="brand-mark"><Icon name="heartPulse" size={22} /></span>
          <span><strong>HealthSync</strong><small>Enterprise Care Platform</small></span>
        </Link>
        <nav className="landing-nav" aria-label="Landing navigation">
          <a href="#features">Platform</a>
          <a href="#workflow">Workflow</a>
          <a href="#contact">Contact</a>
        </nav>
        <div className="landing-header-actions">
          <Link className="btn btn-ghost" to="/login">Sign in</Link>
          <Link className="btn btn-primary" to={primaryHref}>
            {isAuthenticated ? 'Open workspace' : 'Explore platform'}
            <Icon name="arrowRight" size={17} />
          </Link>
        </div>
      </header>

      <main>
        <section className="hero">
          <div className="hero-copy">
            <span className="hero-badge"><Icon name="spark" size={15} /> Connected hospital operations</span>
            <h1>One intelligent platform for every department.</h1>
            <p>
              HealthSync brings patient flow, clinical documentation, pharmacy, laboratory, billing,
              insurance, and bed capacity into one calm, secure workspace.
            </p>
            <div className="hero-actions">
              <Link className="btn btn-primary btn-large" to={primaryHref}>
                {isAuthenticated ? 'Go to dashboard' : 'Enter the platform'}
                <Icon name="arrowRight" size={18} />
              </Link>
              <a className="btn btn-outline btn-large" href="#workflow">See how it works</a>
            </div>
            <div className="hero-proof">
              <div><strong>14</strong><span>Integrated modules</span></div>
              <div><strong>8</strong><span>Access roles</span></div>
              <div><strong>24/7</strong><span>Operational visibility</span></div>
            </div>
          </div>

          <div className="hero-visual" aria-label="HealthSync operations preview">
            <div className="hero-window">
              <div className="hero-window-bar">
                <span /><span /><span />
                <small>operations.healthsync / overview</small>
              </div>
              <div className="hero-window-body">
                <div className="hero-window-head">
                  <div>
                    <small>Today</small>
                    <strong>Hospital overview</strong>
                  </div>
                  <span className="live-pill"><span /> Live</span>
                </div>
                <div className="hero-mini-grid">
                  <div><span><Icon name="patients" size={16} /></span><strong>1,284</strong><small>Patients</small></div>
                  <div><span><Icon name="calendar" size={16} /></span><strong>96</strong><small>Appointments</small></div>
                  <div><span><Icon name="bed" size={16} /></span><strong>78.4%</strong><small>Occupancy</small></div>
                </div>
                <div className="hero-chart">
                  <div className="hero-chart-head"><strong>Daily activity</strong><small>Last 7 days</small></div>
                  <div className="hero-bars">
                    {[48, 68, 76, 62, 92, 54, 84].map((height, index) => (
                      <span key={index} style={{ height: `${height}%` }} />
                    ))}
                  </div>
                </div>
                <div className="hero-activity">
                  <span className="activity-icon"><Icon name="check" size={16} /></span>
                  <div><strong>Schedule synchronized</strong><small>All departments are up to date</small></div>
                </div>
              </div>
            </div>
            <div className="floating-card floating-card-one">
              <Icon name="bed" size={18} />
              <div><strong>Bed capacity</strong><small>Real-time ward status</small></div>
            </div>
            <div className="floating-card floating-card-two">
              <Icon name="activity" size={18} />
              <div><strong>Revenue trend</strong><small>Month-over-month clarity</small></div>
            </div>
          </div>
        </section>

        <section className="landing-section" id="features">
          <div className="section-heading">
            <p className="section-eyebrow">Built for modern hospitals</p>
            <h2>Every workflow, thoughtfully connected.</h2>
            <p>Purpose-built tools that reduce friction for clinical, operational, and administrative teams.</p>
          </div>
          <div className="feature-grid">
            {features.map((feature) => (
              <article className="feature-card" key={feature.title}>
                <span className="feature-icon"><Icon name={feature.icon} size={22} /></span>
                <h3>{feature.title}</h3>
                <p>{feature.description}</p>
                <span className="feature-link">Learn more <Icon name="arrowRight" size={15} /></span>
              </article>
            ))}
          </div>
        </section>

        <section className="workflow-section" id="workflow">
          <div className="section-heading">
            <p className="section-eyebrow">How HealthSync works</p>
            <h2>From arrival to reconciliation.</h2>
            <p>A clear path through the patient journey with shared data at every step.</p>
          </div>
          <div className="workflow-grid">
            {workflow.map((item, index) => (
              <article className="workflow-card" key={item.step}>
                <span className="workflow-step">{item.step}</span>
                <h3>{item.title}</h3>
                <p>{item.description}</p>
                {index < workflow.length - 1 && <span className="workflow-line"><Icon name="arrowRight" size={16} /></span>}
              </article>
            ))}
          </div>
        </section>

        <section className="cta-section" id="contact">
          <div className="cta-card">
            <div>
              <p className="section-eyebrow">Ready when your team is</p>
              <h2>Bring your hospital operations into focus.</h2>
              <p>Sign in to explore the complete HealthSync workspace and role-based experience.</p>
            </div>
            <Link className="btn btn-light btn-large" to={primaryHref}>
              {isAuthenticated ? 'Open dashboard' : 'Sign in to HealthSync'}
              <Icon name="arrowRight" size={18} />
            </Link>
          </div>
        </section>
      </main>

      <footer className="landing-footer">
        <div className="landing-brand">
          <span className="brand-mark"><Icon name="heartPulse" size={20} /></span>
          <span><strong>HealthSync</strong><small>Connected Hospital Care</small></span>
        </div>
        <p>Enterprise hospital operations, designed for clarity and scale.</p>
        <small>© 2026 HealthSync. All rights reserved.</small>
      </footer>
    </div>
  );
}

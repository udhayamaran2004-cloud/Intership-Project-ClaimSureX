import React, { useState } from 'react';
import { useHistory, Link } from 'react-router-dom';
import { ShieldCheck } from 'lucide-react';
import { register } from '../api/auth';

const ROLES = [
  { value: 'CUSTOMER',     label: 'Customer',      desc: 'File claims & view your policy' },
  { value: 'AGENT',        label: 'Agent',          desc: 'Manage policies & assist customers' },
  { value: 'ADJUSTER',     label: 'Adjuster',       desc: 'Assess & adjudicate claims' },
  { value: 'INVESTIGATOR', label: 'Investigator',   desc: 'Fraud checks & deep assessments' },
  { value: 'MANAGER',      label: 'Manager',        desc: 'Oversee all operations' },
  { value: 'ADMIN',        label: 'Administrator',  desc: 'Full system access' },
];

// Must match backend regex: ^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]{8,}$
const PASSWORD_REGEX = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]{8,}$/;
const ALLOWED_SPECIAL = '@$!%*#?&';

const RegisterPage: React.FC = () => {
  const history = useHistory();
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [showPwd, setShowPwd] = useState(false);
  const [role, setRole] = useState('CUSTOMER');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const pwdValid = PASSWORD_REGEX.test(password);
  const pwdClass = password ? (pwdValid ? 'is-valid' : 'is-error') : '';

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    if (!PASSWORD_REGEX.test(password)) {
      setError(`Password must be at least 8 characters and contain letters, numbers, and only these special characters: ${ALLOWED_SPECIAL}`);
      return;
    }

    setLoading(true);
    try {
      // Gateway expects ROLE_* prefixed enum names
      const res = await register({
        username,
        password,
        email,
        name: name || undefined,
        phone: phone || undefined,
        role: `ROLE_${role}`,
      });
      const displayRole = (res.role || role).replace(/^ROLE_/, '');
      setSuccess(`User "${res.username}" registered as ${displayRole}. Redirecting to login...`);
      setTimeout(() => history.push('/login'), 2000);
    } catch (err: any) {
      const status = err?.response?.status;
      const data = err?.response?.data;

      if (!err?.response) {
        // Network error — backend not reachable
        setError('Cannot connect to server. Please make sure the backend is running on port 9999.');
      } else if (status === 409) {
        setError('Username already exists. Please choose a different username.');
      } else if (status === 400) {
        // Spring validation errors — could be in errors[], message, or error field
        if (Array.isArray(data?.errors) && data.errors.length > 0) {
          setError(data.errors.map((e: any) => e.defaultMessage || e.message || e).join(' | '));
        } else if (data?.errors && typeof data.errors === 'object') {
          setError(Object.values(data.errors).join(' | '));
        } else if (data?.message) {
          setError(data.message);
        } else if (data?.error) {
          setError(data.error);
        } else if (typeof data === 'string' && data.length < 200) {
          setError(data);
        } else {
          setError('Invalid input. Check your username, password (min 8 chars, letters + numbers), and role.');
        }
      } else if (data?.error) {
        setError(data.error);
      } else if (data?.message) {
        setError(data.message);
      } else {
        setError(`Registration failed (HTTP ${status ?? 'unknown'}). Please try again.`);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-root">
      {/* Left branding panel */}
      <div className="auth-brand">
        <div className="auth-brand-logo" style={{ width: 52, height: 52, borderRadius: 14, background: 'rgba(255,255,255,.12)', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: 20 }}>
          <ShieldCheck size={28} color="#fff" strokeWidth={2} />
        </div>
        <div className="auth-brand-name">
          <span>Claim</span>SureX
        </div>
        <p className="auth-brand-tagline">
          Join the ClaimSureX platform. Select your role to access the features relevant to your responsibilities.
        </p>

        <div style={{ marginTop: 8 }}>
          <p style={{ fontSize: '0.75rem', fontWeight: 700, color: 'rgba(255,255,255,.4)', letterSpacing: '.8px', textTransform: 'uppercase', marginBottom: 14 }}>
            Available Roles
          </p>
          {ROLES.map((r) => (
            <div key={r.value} style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 12 }}>
              <div style={{
                width: 8, height: 8, borderRadius: '50%', flexShrink: 0,
                background: r.value === role ? '#f59e0b' : 'rgba(255,255,255,.25)',
              }} />
              <div>
                <div style={{ fontSize: '0.85rem', fontWeight: 600, color: r.value === role ? '#f59e0b' : 'rgba(255,255,255,.7)' }}>
                  {r.label}
                </div>
                <div style={{ fontSize: '0.72rem', color: 'rgba(255,255,255,.35)' }}>{r.desc}</div>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Right form panel */}
      <div className="auth-form-panel">
        <div className="auth-form-box fade-in-up">
          <p style={{ marginBottom: 4, fontSize: '0.82rem', color: '#64748b', textTransform: 'uppercase', letterSpacing: '.6px', fontWeight: 600 }}>
            Get started
          </p>
          <h1 className="auth-form-title">Create your account</h1>
          <p className="auth-form-subtitle">Fill in the details below to register on ClaimSureX.</p>

          {error && (
            <div className="csx-alert csx-alert-danger">
              {error}
            </div>
          )}
          {success && (
            <div className="csx-alert csx-alert-success">
              {success}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="csx-input-group">
              <label className="csx-label">Username</label>
              <input
                className="csx-input"
                type="text"
                placeholder="Choose a username (no spaces)"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                autoFocus
              />
            </div>

            <div className="csx-input-group">
              <label className="csx-label">Email <span style={{ color: '#ef4444' }}>*</span></label>
              <input
                className="csx-input"
                type="email"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div className="csx-input-group">
              <label className="csx-label">Full name <span style={{ color: '#94a3b8', fontWeight: 400 }}>(optional)</span></label>
              <input
                className="csx-input"
                type="text"
                placeholder="Jane Doe"
                value={name}
                onChange={(e) => setName(e.target.value)}
                maxLength={100}
              />
            </div>

            <div className="csx-input-group">
              <label className="csx-label">Phone <span style={{ color: '#94a3b8', fontWeight: 400 }}>(optional)</span></label>
              <input
                className="csx-input"
                type="tel"
                placeholder="+1 555 123 4567"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                maxLength={20}
              />
            </div>

            <div className="csx-input-group">
              <label className="csx-label">Password</label>
              <div style={{ position: 'relative' }}>
                <input
                  className={`csx-input ${pwdClass}`}
                  type={showPwd ? 'text' : 'password'}
                  placeholder="Choose a strong password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  style={{ paddingRight: 42 }}
                />
                <button
                  type="button"
                  onClick={() => setShowPwd(!showPwd)}
                  style={{
                    position: 'absolute', right: 12, top: '50%',
                    transform: 'translateY(-50%)',
                    background: 'none', border: 'none',
                    cursor: 'pointer', fontSize: '1rem', padding: 0,
                    color: '#64748b',
                  }}
                >
                  {showPwd ? '🙈' : '👁️'}
                </button>
              </div>
              <p className="csx-hint">
                Min 8 chars · letters + numbers required · allowed special: <code>{ALLOWED_SPECIAL}</code>
              </p>
            </div>

            <div className="csx-input-group">
              <label className="csx-label">Role</label>
              <select
                className="csx-input csx-select"
                value={role}
                onChange={(e) => setRole(e.target.value)}
              >
                {ROLES.map((r) => (
                  <option key={r.value} value={r.value}>
                    {r.label} — {r.desc}
                  </option>
                ))}
              </select>
            </div>

            <button className="csx-btn-primary" type="submit" disabled={loading} style={{ marginTop: 8 }}>
              {loading ? (
                <>
                  <span className="spinner-border spinner-border-sm" role="status" style={{ width: 14, height: 14, borderWidth: 2 }} />
                  &nbsp;Creating account...
                </>
              ) : (
                '→  Create Account'
              )}
            </button>
          </form>

          <div className="auth-link">
            Already have an account?{' '}
            <Link to="/login">Sign in</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default RegisterPage;

import React, { useState } from 'react';
import { useHistory, Link } from 'react-router-dom';
import { ShieldCheck, Shield, ShieldAlert, Scale, Banknote, Bell } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const LoginPage: React.FC = () => {
  const { doLogin } = useAuth();
  const history = useHistory();

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPwd, setShowPwd] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await doLogin({ username, password });
      history.push('/');
    } catch (err: any) {
      setError(
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        'Invalid username or password.'
      );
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
          Enterprise Insurance Claims Management — end-to-end lifecycle control from policy to settlement.
        </p>
        <ul className="auth-brand-features">
          <li><span className="feat-icon"><Shield size={18} /></span> Policy &amp; FNOL Management</li>
          <li><span className="feat-icon"><ShieldAlert size={18} /></span> AI-Assisted Fraud Detection</li>
          <li><span className="feat-icon"><Scale size={18} /></span> Claim Adjudication &amp; Assessment</li>
          <li><span className="feat-icon"><Banknote size={18} /></span> Automated Settlement Processing</li>
          <li><span className="feat-icon"><Bell size={18} /></span> Real-time Notifications</li>
        </ul>
      </div>

      {/* Right form panel */}
      <div className="auth-form-panel">
        <div className="auth-form-box fade-in-up">
          <p style={{ marginBottom: 4, fontSize: '0.82rem', color: '#64748b', textTransform: 'uppercase', letterSpacing: '.6px', fontWeight: 600 }}>
            Welcome back
          </p>
          <h1 className="auth-form-title">Sign in to your account</h1>
          <p className="auth-form-subtitle">Enter your credentials to access the dashboard.</p>

          {error && (
            <div className="csx-alert csx-alert-danger">
{error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="csx-input-group">
              <label className="csx-label">Username</label>
              <input
                className="csx-input"
                type="text"
                placeholder="Enter your username"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                autoFocus
              />
            </div>

            <div className="csx-input-group">
              <label className="csx-label">Password</label>
              <div style={{ position: 'relative' }}>
                <input
                  className="csx-input"
                  type={showPwd ? 'text' : 'password'}
                  placeholder="Enter your password"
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
                  title={showPwd ? 'Hide password' : 'Show password'}
                >
                  {showPwd ? '🙈' : '👁️'}
                </button>
              </div>
            </div>

            <button className="csx-btn-primary" type="submit" disabled={loading} style={{ marginTop: 8 }}>
              {loading ? (
                <>
                  <span className="spinner-border spinner-border-sm" role="status" style={{ width: 14, height: 14, borderWidth: 2 }} />
                  &nbsp;Signing in...
                </>
              ) : (
                '→  Sign In'
              )}
            </button>
          </form>

          <div className="auth-link">
            Don't have an account?{' '}
            <Link to="/register">Create one</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;

import { useEffect, useRef, useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate, useSearchParams } from 'react-router-dom';
import api from './api';
import Dashboard from './Dashboard.jsx';
import { EventStudio, PublicEvent, EventManagement, AdminPanel } from './EventStudio.jsx';

const API_ORIGIN = new URL(api.defaults.baseURL).origin;
const assetUrl = (path) => path ? (path.startsWith('http') ? path : `${API_ORIGIN}${path}`) : '';

function BrandPanel() {
  return <section className="brand-panel">
    <Link className="brand-home" to="/login"><span className="brand-mark">E</span><span>EVENTLY</span></Link>
    <div className="brand-content"><p className="eyebrow">EVENTLY ORGANIZER</p><h1>Bring your events<br />to life.</h1><p className="brand-copy">A single workspace to create experiences, connect with people and manage every detail.</p></div>
    <div className="brand-foot"><span className="brand-dot" /> Plan better. Connect more.</div>
  </section>;
}
function AuthShell({ children }) { return <main className="auth-layout"><BrandPanel /><section className="form-panel">{children}</section></main>; }
function FormMessage({ error, success }) { return <>{error && <p className="message error full" role="alert">{error}</p>}{success && <p className="message success full" role="status">{success}</p>}</>; }
function PageIntro({ eyebrow, title, subtitle }) { return <div className="page-intro"><p className="eyebrow dark">{eyebrow}</p><h2>{title}</h2>{subtitle && <p className="muted">{subtitle}</p>}</div>; }

function Register() {
  const nav = useNavigate();
  const [form, setForm] = useState({ organizationName: '', email: '', phone: '', password: '', description: '' });
  const [logo, setLogo] = useState(null), [error, setError] = useState(''), [loading, setLoading] = useState(false), [showPassword, setShowPassword] = useState(false);
  const update = e => setForm({ ...form, [e.target.name]: e.target.value });
  async function submit(e) {
    e.preventDefault(); setError(''); setLoading(true);
    try {
      const data = new FormData(); data.append('data', new Blob([JSON.stringify(form)], { type: 'application/json' })); if (logo) data.append('logo', logo);
      await api.post('/auth/register', data);
      nav('/login', { state: { notice: 'Your organization has been created. Check your inbox and verify your email before signing in.' } });
    } catch (err) { setError(err.response?.data?.message || 'Registration failed. Please review your details and try again.'); }
    finally { setLoading(false); }
  }
  return <AuthShell><div className="form-wrap wide">
    <PageIntro eyebrow="GET STARTED" title="Create your organization" subtitle="Set up your workspace in a few simple steps." />
    <form onSubmit={submit} className="form-grid">
      <label className="full">Organization name<input name="organizationName" value={form.organizationName} onChange={update} required maxLength="120" placeholder="e.g. Acme Events" /></label>
      <label>Email address<input type="email" name="email" value={form.email} onChange={update} required maxLength="190" placeholder="you@organization.com" autoComplete="email" /></label>
      <label>Phone number<input name="phone" value={form.phone} onChange={update} required maxLength="20" placeholder="+91 98765 43210" /></label>
      <label className="full">Password<div className="password-wrap"><input type={showPassword ? 'text' : 'password'} name="password" value={form.password} onChange={update} required minLength="12" maxLength="72" autoComplete="new-password" placeholder="At least 12 characters" /><button className="password-toggle" type="button" onClick={() => setShowPassword(v => !v)}>{showPassword ? 'Hide' : 'Show'}</button></div><span className="field-hint">Use 12+ characters with uppercase, lowercase, a number and a symbol.</span></label>
      <label className="full">Organization description <span className="optional">(optional)</span><textarea name="description" value={form.description} onChange={update} rows="3" maxLength="2000" placeholder="Tell us a little about your organization" /></label>
      <label className="full">Organization logo <span className="optional">(PNG, JPG or WEBP · max 5 MB)</span><input type="file" accept="image/png,image/jpeg,image/webp" onChange={e => setLogo(e.target.files?.[0] || null)} /></label>
      {logo && <p className="file-selected full">Selected: {logo.name}</p>}
      <FormMessage error={error} /><button className="primary full" disabled={loading}>{loading ? 'Creating workspace…' : 'Create organization'} <span aria-hidden="true">→</span></button>
    </form>
    <p className="switch">Already registered? <Link to="/login">Sign in</Link></p>
  </div></AuthShell>;
}

function Login() {
  const nav = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState(''), [notice, setNotice] = useState(''), [loading, setLoading] = useState(false), [showPassword, setShowPassword] = useState(false);
  useEffect(() => { if (window.history.state?.usr?.notice) setNotice(window.history.state.usr.notice); }, []);
  async function resendVerification() { setError(''); setNotice(''); try { const { data } = await api.post('/auth/resend-verification', { email: form.email }); setNotice(data.message || 'If verification is required, a new email has been sent.'); } catch (err) { setError(err.response?.data?.message || 'Unable to resend verification email.'); } }
  async function submit(e) {
    e.preventDefault(); setError(''); setNotice(''); setLoading(true);
    try { const { data } = await api.post('/auth/login', form); localStorage.setItem('accessToken', data.accessToken); localStorage.setItem('refreshToken', data.refreshToken); localStorage.setItem('organization', JSON.stringify(data.organization)); nav('/dashboard'); }
    catch (err) { setError(err.response?.data?.message || 'Unable to sign in. Check your email and password.'); }
    finally { setLoading(false); }
  }
  return <AuthShell><div className="form-wrap">
    <PageIntro eyebrow="WELCOME BACK" title="Sign in to Evently" subtitle="Access your organization workspace." />
    <form onSubmit={submit} className="form-grid">
      <label className="full">Email address<input type="email" required maxLength="190" autoComplete="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} placeholder="you@organization.com" /></label>
      <label className="full">Password<div className="password-wrap"><input type={showPassword ? 'text' : 'password'} required autoComplete="current-password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} placeholder="Enter your password" /><button className="password-toggle" type="button" onClick={() => setShowPassword(v => !v)}>{showPassword ? 'Hide' : 'Show'}</button></div></label>
      {new URLSearchParams(window.location.search).get('verified') === '1' && <p className="message success full">Email verified successfully. You can now sign in.</p>}
      <FormMessage error={error} success={notice} /><button className="primary full" disabled={loading}>{loading ? 'Signing in…' : 'Sign in'} <span aria-hidden="true">→</span></button>
    </form>
    <div className="form-links"><Link to="/forgot-password">Forgot password?</Link><button type="button" className="text-button" onClick={resendVerification} disabled={!form.email}>Resend verification email</button></div>
    <p className="switch">New to Evently? <Link to="/register">Create an account</Link></p>
  </div></AuthShell>;
}

function VerifyEmail() {
  const [params] = useSearchParams(), [message, setMessage] = useState('Verifying your email…'), [error, setError] = useState(''); const started = useRef(false);
  useEffect(() => { if (started.current) return; started.current = true; const token = params.get('token'); if (token) api.post('/auth/verify-email', { token }).then(r => setMessage(r.data.message || 'Email verified successfully.')).catch(e => { setError(e.response?.data?.message || 'Verification link is invalid or expired.'); setMessage(''); }); else { setError('Verification token is missing.'); setMessage(''); } }, [params]);
  return <AuthShell><div className="form-wrap"><PageIntro eyebrow="ACCOUNT SECURITY" title="Email verification" subtitle="Confirming your organization email address." />{message && <p className="message success">{message}</p>}{error && <p className="message error">{error}</p>}<p className="switch"><Link to="/login">Continue to sign in</Link></p></div></AuthShell>;
}
function ForgotPassword() {
  const [email, setEmail] = useState(''), [message, setMessage] = useState(''), [error, setError] = useState(''), [loading, setLoading] = useState(false);
  async function submit(e) { e.preventDefault(); setError(''); setMessage(''); setLoading(true); try { const r = await api.post('/auth/forgot-password', { email }); setMessage(r.data.message || 'If the account exists, reset instructions have been sent.'); } catch (err) { setError(err.response?.data?.message || 'Unable to process your request.'); } finally { setLoading(false); } }
  return <AuthShell><div className="form-wrap"><PageIntro eyebrow="ACCOUNT RECOVERY" title="Forgot password?" subtitle="Enter your organization email and we’ll send a secure reset link if the account is eligible." /><form onSubmit={submit} className="form-grid"><label className="full">Email address<input type="email" required value={email} onChange={e => setEmail(e.target.value)} autoComplete="email" placeholder="you@organization.com" /></label><FormMessage error={error} success={message} /><button className="primary full" disabled={loading}>{loading ? 'Sending…' : 'Send reset link'} <span aria-hidden="true">→</span></button></form><p className="switch"><Link to="/login">Back to sign in</Link></p></div></AuthShell>;
}
function ResetPassword() {
  const [params] = useSearchParams(), [password, setPassword] = useState(''), [confirm, setConfirm] = useState(''), [message, setMessage] = useState(''), [error, setError] = useState(''), [loading, setLoading] = useState(false), [showPassword, setShowPassword] = useState(false);
  async function submit(e) { e.preventDefault(); setError(''); setMessage(''); if (password !== confirm) { setError('Passwords do not match.'); return; } setLoading(true); try { const r = await api.post('/auth/reset-password', { token: params.get('token'), newPassword: password }); setMessage(r.data.message || 'Password updated. Please sign in again.'); setPassword(''); setConfirm(''); } catch (err) { setError(err.response?.data?.message || 'Reset link is invalid or expired.'); } finally { setLoading(false); } }
  return <AuthShell><div className="form-wrap"><PageIntro eyebrow="ACCOUNT RECOVERY" title="Create a new password" subtitle="Choose a strong password to secure your organization account." /><form onSubmit={submit} className="form-grid"><label className="full">New password<div className="password-wrap"><input type={showPassword ? 'text' : 'password'} minLength="12" maxLength="72" required value={password} onChange={e => setPassword(e.target.value)} autoComplete="new-password" placeholder="At least 12 characters" /><button className="password-toggle" type="button" onClick={() => setShowPassword(v => !v)}>{showPassword ? 'Hide' : 'Show'}</button></div></label><label className="full">Confirm new password<input type="password" minLength="12" maxLength="72" required value={confirm} onChange={e => setConfirm(e.target.value)} autoComplete="new-password" placeholder="Enter the same password again" /></label><span className="field-hint full">Use 12+ characters with uppercase, lowercase, a number and a symbol.</span><FormMessage error={error} success={message} /><button className="primary full" disabled={loading || !!message}>{loading ? 'Updating…' : 'Update password'} <span aria-hidden="true">→</span></button></form><p className="switch"><Link to="/login">Back to sign in</Link></p></div></AuthShell>;
}

function Account() {
  const nav = useNavigate();
  const [profile, setProfile] = useState(() => { try { return JSON.parse(localStorage.getItem('organization') || 'null'); } catch { return null; } });
  const [form, setForm] = useState({ organizationName: profile?.name || '', phone: profile?.phone || '', description: profile?.description || '' });
  const [editMode, setEditMode] = useState(false), [logo, setLogo] = useState(null), [error, setError] = useState(''), [success, setSuccess] = useState(''), [loading, setLoading] = useState(false), [logoutLoading, setLogoutLoading] = useState(false);
  const syncProfile = data => { setProfile(data); localStorage.setItem('organization', JSON.stringify(data)); setForm({ organizationName: data?.name || '', phone: data?.phone || '', description: data?.description || '' }); };
  async function load() { setError(''); setSuccess(''); setLoading(true); try { const r = await api.get('/organizations/me'); syncProfile(r.data); setSuccess('Your profile is up to date.'); } catch (err) { setError(err.response?.data?.message || 'Unable to load your profile. Please sign in again.'); } finally { setLoading(false); } }
  async function saveProfile(e) { e.preventDefault(); setError(''); setSuccess(''); setLoading(true); try { const r = await api.put('/organizations/me', form); syncProfile(r.data); setEditMode(false); setSuccess('Organization profile updated successfully.'); } catch (err) { setError(err.response?.data?.message || 'Unable to update profile. Please check your details.'); } finally { setLoading(false); } }
  async function saveLogo() { if (!logo) { setError('Choose a logo image first.'); return; } setError(''); setSuccess(''); setLoading(true); try { const data = new FormData(); data.append('logo', logo); const r = await api.post('/organizations/me/logo', data); syncProfile(r.data); setLogo(null); setSuccess('Organization logo updated successfully.'); } catch (err) { setError(err.response?.data?.message || 'Unable to upload logo. Use PNG, JPG or WEBP up to 5 MB.'); } finally { setLoading(false); } }
  async function logout() { setLogoutLoading(true); try { await api.post('/auth/logout', { refreshToken: localStorage.getItem('refreshToken') }); } catch { /* Local session is cleared even if the server is unavailable. */ } finally { localStorage.removeItem('accessToken'); localStorage.removeItem('refreshToken'); localStorage.removeItem('organization'); nav('/login', { replace: true }); } }
  return <div className="account-page">
    <header className="topbar"><Link to="/account" className="brand-inline"><span className="brand-mark small">E</span><span>EVENTLY</span><span className="workspace-label">ORGANIZER WORKSPACE</span></Link><div className="topbar-actions"><Link className="text-button" to="/dashboard">Dashboard</Link><span className="signed-in-label">Signed in</span><button className="secondary" onClick={logout} disabled={logoutLoading}>{logoutLoading ? 'Signing out…' : 'Sign out'}</button></div></header>
    <main className="dashboard-shell"><div className="dashboard-heading"><div><p className="eyebrow dark">YOUR WORKSPACE</p><h1>Account settings</h1><p className="muted">Manage your organization profile and account security.</p></div><span className="status-pill"><span /> Account active</span></div>
      <div className="dashboard-grid"><section className="panel profile-panel"><div className="panel-heading"><div><h2>Organization profile</h2><p>These details represent your organization on Evently.</p></div><button className="outline-button" onClick={load} disabled={loading}>↻ Refresh</button></div>
        <div className="identity-block"><div className="logo-frame">{profile?.logoUrl ? <img src={assetUrl(profile.logoUrl)} alt="Organization logo" /> : <span>{profile?.name?.charAt(0)?.toUpperCase() || 'O'}</span>}</div><div className="identity-copy"><h3>{profile?.name || 'Your organization'}</h3><p>{profile?.email || ''}</p><div className="identity-tags"><span className="role-tag">{profile?.role || 'ORGANIZER'}</span><span className={profile?.emailVerified ? 'verified-tag' : 'pending-tag'}>{profile?.emailVerified ? 'Email verified' : 'Verification pending'}</span></div></div></div>
        {error && <p className="message error" role="alert">{error}</p>}{success && <p className="message success" role="status">{success}</p>}
        {!editMode ? <div className="detail-grid"><div className="detail-item"><span>Organization name</span><strong>{profile?.name || '—'}</strong></div><div className="detail-item"><span>Email address</span><strong>{profile?.email || '—'}</strong><small>Email address cannot be changed here.</small></div><div className="detail-item"><span>Phone number</span><strong>{profile?.phone || '—'}</strong></div><div className="detail-item"><span>Account role</span><strong>{profile?.role || 'ORGANIZER'}</strong></div><div className="detail-item full-detail"><span>Organization description</span><strong className="description-value">{profile?.description || 'No description added yet.'}</strong></div></div> : <form className="edit-form" onSubmit={saveProfile}><label>Organization name<input required maxLength="120" value={form.organizationName} onChange={e => setForm({ ...form, organizationName: e.target.value })} /></label><label>Phone number<input required maxLength="20" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} placeholder="+91 98765 43210" /></label><label className="full">Organization description<textarea rows="4" maxLength="2000" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="Describe your organization" /></label><div className="form-actions full"><button type="button" className="secondary" onClick={() => { setEditMode(false); setForm({ organizationName: profile?.name || '', phone: profile?.phone || '', description: profile?.description || '' }); setError(''); }}>Cancel</button><button className="primary" disabled={loading}>{loading ? 'Saving…' : 'Save changes'}</button></div></form>}
        <div className="panel-footer"><button className="primary" onClick={() => { setEditMode(v => !v); setError(''); setSuccess(''); }} disabled={loading}>{editMode ? 'Close editor' : 'Edit profile'}</button></div>
      </section>
      <aside className="side-column"><section className="panel logo-panel"><div className="panel-heading"><div><h2>Organization logo</h2><p>Upload a recognizable brand image.</p></div></div><div className="logo-upload-preview">{logo ? <span>{logo.name}</span> : <span>{profile?.logoUrl ? 'Current logo is active' : 'No logo uploaded'}</span>}</div><label className="upload-control">Choose image<input type="file" accept="image/png,image/jpeg,image/webp" onChange={e => setLogo(e.target.files?.[0] || null)} /></label><p className="field-hint">PNG, JPG or WEBP. Maximum file size: 5 MB.</p><button className="primary full" onClick={saveLogo} disabled={!logo || loading}>{loading ? 'Uploading…' : 'Upload logo'}</button></section>
        <section className="panel security-panel"><div className="security-icon">♧</div><h2>Account security</h2><p>Your account uses verified email, secure sign-in and session token protection.</p><div className="security-links"><Link to="/forgot-password">Reset password</Link><span>•</span><button className="text-button" onClick={logout}>Sign out of this session</button></div></section>
      </aside></div>
      <footer className="dashboard-footer">Evently Organizer Portal <span>•</span> Module 1 · Organization account</footer>
    </main>
  </div>;
}

function Protected({ children }) { return localStorage.getItem('accessToken') ? children : <Navigate to="/login" replace />; }
export default function App() {
  return <Routes><Route path="/" element={<Navigate to="/register" replace />} /><Route path="/register" element={<Register />} /><Route path="/login" element={<Login />} /><Route path="/verify-email" element={<VerifyEmail />} /><Route path="/forgot-password" element={<ForgotPassword />} /><Route path="/reset-password" element={<ResetPassword />} /><Route path="/account" element={<Protected><Account /></Protected>} /><Route path="/dashboard" element={<Protected><Dashboard /></Protected>} /><Route path="/events/new" element={<Protected><EventStudio /></Protected>} /><Route path="/events/:id/edit" element={<Protected><EventStudio /></Protected>} /><Route path="/events/:id/manage" element={<Protected><EventManagement /></Protected>} /><Route path="/admin" element={<Protected><AdminPanel /></Protected>} /><Route path="/event/:slug" element={<PublicEvent />} /><Route path="*" element={<Navigate to="/" replace />} /></Routes>;
}

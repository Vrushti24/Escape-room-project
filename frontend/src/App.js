import React from 'react';
import { BrowserRouter, Routes, Route, Link, useLocation } from 'react-router-dom';
import AdminDashboard from './components/AdminDashboard';
import GMPanel from './components/GMPanel';
import PlayerInterface from './components/PlayerInterface';
import AnalyticsDashboard from './components/AnalyticsDashboard';
import './App.css';

function Nav() {
  const loc = useLocation();
  const links = [
    { to: '/', label: '🏰 Admin', desc: 'Manage Rooms' },
    { to: '/gm', label: '🎮 GM Panel', desc: 'Control Sessions' },
    { to: '/play', label: '🔐 Play', desc: 'Player View' },
    { to: '/analytics', label: '📊 Analytics', desc: 'Stats' },
  ];
  return (
    <nav style={S.nav}>
      <div style={S.navLogo}>
        <span style={S.logoIcon}>🎪</span>
        <div>
          <div style={S.logoTitle}>Escape Room Engine</div>
          <div style={S.logoSub}>Automation System</div>
        </div>
      </div>
      <div style={S.navLinks}>
        {links.map(l => (
          <Link key={l.to} to={l.to} style={{ textDecoration: 'none' }}>
            <div style={{ ...S.navItem, ...(loc.pathname === l.to ? S.navActive : {}) }}>
              <span style={S.navLabel}>{l.label}</span>
              <span style={S.navDesc}>{l.desc}</span>
            </div>
          </Link>
        ))}
      </div>
    </nav>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <Nav />
      <div style={S.body}>
        <Routes>
          <Route path="/"          element={<AdminDashboard />} />
          <Route path="/gm"        element={<GMPanel />} />
          <Route path="/play"      element={<PlayerInterface />} />
          <Route path="/analytics" element={<AnalyticsDashboard />} />
        </Routes>
      </div>
    </BrowserRouter>
  );
}

const S = {
  nav:       { background: '#080812', borderBottom: '1px solid #1e1e3a', padding: '0 28px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', height: 64 },
  navLogo:   { display: 'flex', alignItems: 'center', gap: 12 },
  logoIcon:  { fontSize: 28 },
  logoTitle: { fontSize: 16, fontWeight: 700, color: '#e8e0ff', lineHeight: 1.2 },
  logoSub:   { fontSize: 11, color: '#534AB7', letterSpacing: 1, textTransform: 'uppercase' },
  navLinks:  { display: 'flex', gap: 4 },
  navItem:   { padding: '8px 16px', borderRadius: 8, cursor: 'pointer', textAlign: 'center', transition: 'background 0.15s' },
  navActive: { background: '#1a1a3a', borderBottom: '2px solid #8b7cf8' },
  navLabel:  { display: 'block', fontSize: 14, color: '#c9b8ff', fontWeight: 500 },
  navDesc:   { display: 'block', fontSize: 10, color: '#534AB7', marginTop: 1 },
  body:      { padding: '28px 32px', minHeight: 'calc(100vh - 64px)' },
};
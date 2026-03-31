import React from 'react';
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import AdminDashboard from './components/AdminDashboard';
import GMPanel from './components/GMPanel';
import PlayerInterface from './components/PlayerInterface';
import './App.css';

export default function App() {
  return (
    <BrowserRouter>
      <nav style={styles.nav}>
        <span style={styles.logo}>🎪 Escape Room Engine</span>
        <div style={styles.links}>
          <Link style={styles.link} to="/">Admin</Link>
          <Link style={styles.link} to="/gm">GM Panel</Link>
          <Link style={styles.link} to="/play">Player</Link>
        </div>
      </nav>
      <div style={styles.body}>
        <Routes>
          <Route path="/"        element={<AdminDashboard />} />
          <Route path="/gm"      element={<GMPanel />} />
          <Route path="/play"    element={<PlayerInterface />} />
        </Routes>
      </div>
    </BrowserRouter>
  );
}

const styles = {
  nav: {
    background: '#1E3A5F', color: '#fff',
    display: 'flex', alignItems: 'center',
    justifyContent: 'space-between', padding: '14px 28px'
  },
  logo: { fontWeight: 'bold', fontSize: 20 },
  links: { display: 'flex', gap: 24 },
  link: { color: '#fff', textDecoration: 'none', fontSize: 15 },
  body: { padding: '32px', background: '#F4F6F9', minHeight: '100vh' }
};

import React, { useEffect, useState } from 'react';
import { getAnalyticsDashboard } from '../services/api';

export default function AnalyticsDashboard() {
  const [stats, setStats]     = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState('');

  useEffect(() => {
    getAnalyticsDashboard()
      .then(r => { setStats(r.data); setLoading(false); })
      .catch(() => { setError('No analytics yet. Complete a session first!'); setLoading(false); });
  }, []);

  if (loading) return <div style={{ padding: 40, textAlign: 'center', color: '#534AB7' }}>Loading analytics...</div>;

  if (error || !stats) return (
    <div>
      <h1>📊 Analytics Dashboard</h1>
      <div style={S.emptyCard}>
        <div style={{ fontSize: 48, marginBottom: 12 }}>📭</div>
        <div style={{ color: '#534AB7', fontSize: 16 }}>{error}</div>
        <div style={{ color: '#3d3d5e', fontSize: 13, marginTop: 8 }}>Complete a full session to see stats here.</div>
      </div>
    </div>
  );

  const avgMins = Math.floor(stats.avgEscapeTimeSeconds / 60);
  const avgSecs = stats.avgEscapeTimeSeconds % 60;

  return (
    <div>
      <h1>📊 Analytics Dashboard</h1>
      <div style={S.statGrid}>
        {[
          { val: stats.totalSessions,   label: 'Total Sessions',  color: '#8b7cf8' },
          { val: stats.escapeRate + '%', label: 'Escape Rate',     color: '#2ecc71' },
          { val: `${avgMins}m ${String(avgSecs).padStart(2,'0')}s`, label: 'Avg Escape Time', color: '#f39c12' },
          { val: stats.avgHintsUsed,    label: 'Avg Hints Used',  color: '#e74c3c' },
        ].map((s, i) => (
          <div key={i} style={S.statCard}>
            <div style={{ ...S.statVal, color: s.color }}>{s.val}</div>
            <div style={S.statLabel}>{s.label}</div>
          </div>
        ))}
      </div>

      <section style={S.card}>
        <h2>Overall Escape Rate</h2>
        <div style={S.barTrack}>
          <div style={{ ...S.barFill, width: stats.escapeRate + '%', background: stats.escapeRate >= 50 ? '#2ecc71' : '#e74c3c' }} />
        </div>
        <div style={S.barLabel}>{stats.totalEscaped} escaped out of {stats.totalSessions} sessions ({stats.escapeRate}%)</div>
      </section>

      {stats.roomStats?.length > 0 && (
        <section style={S.card}>
          <h2>Room Breakdown</h2>
          {stats.roomStats.map((room, i) => {
            const rate = room.total > 0 ? Math.round((room.escaped / room.total) * 100) : 0;
            return (
              <div key={i} style={S.roomRow}>
                <div style={S.roomName}>{room.theme}</div>
                <div style={S.roomBarTrack}><div style={{ ...S.roomBarFill, width: rate + '%', background: rate >= 50 ? '#2ecc71' : '#e74c3c' }} /></div>
                <div style={S.roomRate}>{room.escaped}/{room.total} ({rate}%)</div>
              </div>
            );
          })}
        </section>
      )}

      {stats.recentSessions?.length > 0 && (
        <section style={S.card}>
          <h2>Recent Sessions</h2>
          <div style={{ overflowX: 'auto' }}>
            <table style={S.table}>
              <thead>
                <tr>{['Room','Result','Time','Hints','Difficulty','Puzzles'].map(h => <th key={h} style={S.th}>{h}</th>)}</tr>
              </thead>
              <tbody>
                {stats.recentSessions.map((s, i) => {
                  const mins = Math.floor(s.totalTimeSeconds / 60);
                  const secs = s.totalTimeSeconds % 60;
                  return (
                    <tr key={i} style={{ background: i % 2 === 0 ? '#080812' : '#0f0f1e' }}>
                      <td style={S.td}>{s.roomTheme}</td>
                      <td style={S.td}>
                        <span style={{ ...S.badge, background: s.escaped ? '#0d2a1a' : '#2a0d0d', color: s.escaped ? '#2ecc71' : '#e74c3c', borderColor: s.escaped ? '#1a5a30' : '#5a1a1a' }}>
                          {s.escaped ? '🎉 Escaped' : '❌ Failed'}
                        </span>
                      </td>
                      <td style={S.td}>{mins}m {String(secs).padStart(2,'0')}s</td>
                      <td style={S.td}>{s.hintsUsed}</td>
                      <td style={S.td}>{s.difficulty}</td>
                      <td style={S.td}>{s.puzzlesSolved}/{s.totalPuzzles}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  );
}

const S = {
  emptyCard:    { background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 12, padding: '60px 20px', textAlign: 'center' },
  statGrid:     { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))', gap: 16, marginBottom: 24 },
  statCard:     { background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 12, padding: '20px 16px', textAlign: 'center' },
  statVal:      { fontSize: 34, fontWeight: 700, marginBottom: 4 },
  statLabel:    { fontSize: 12, color: '#534AB7', textTransform: 'uppercase', letterSpacing: 0.5 },
  card:         { background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 12, padding: 24, marginBottom: 24 },
  barTrack:     { background: '#1e1e3a', borderRadius: 6, height: 20, marginBottom: 8, overflow: 'hidden' },
  barFill:      { height: '100%', borderRadius: 6, transition: 'width 0.5s' },
  barLabel:     { fontSize: 13, color: '#7070a0' },
  roomRow:      { display: 'flex', alignItems: 'center', gap: 12, marginBottom: 14 },
  roomName:     { width: 160, fontSize: 14, fontWeight: 600, color: '#c9b8ff', flexShrink: 0 },
  roomBarTrack: { flex: 1, background: '#1e1e3a', borderRadius: 4, height: 14, overflow: 'hidden' },
  roomBarFill:  { height: '100%', borderRadius: 4, transition: 'width 0.5s' },
  roomRate:     { width: 100, fontSize: 13, color: '#7070a0', textAlign: 'right', flexShrink: 0 },
  table:        { width: '100%', borderCollapse: 'collapse', fontSize: 14, minWidth: 500 },
  th:           { padding: '10px 14px', textAlign: 'left', fontWeight: 600, color: '#534AB7', borderBottom: '1px solid #1e1e3a', fontSize: 12, textTransform: 'uppercase', letterSpacing: 0.5 },
  td:           { padding: '10px 14px', borderBottom: '1px solid #1e1e3a', color: '#c9b8ff' },
  badge:        { padding: '3px 10px', borderRadius: 12, fontSize: 12, fontWeight: 600, border: '1px solid' },
};
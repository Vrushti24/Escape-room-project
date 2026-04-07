import React, { useEffect, useState } from 'react';
import { getRooms, createRoom, deleteRoom, cloneRoom } from '../services/api';

export default function AdminDashboard() {
  const [rooms, setRooms]     = useState([]);
  const [form, setForm]       = useState({ theme: '', description: '', difficulty: 'MEDIUM', timeLimitMinutes: 60, maxHints: 3 });
  const [puzzles, setPuzzles] = useState([{ title: '', description: '', answer: '', type: 'LOGIC', hints: [''] }]);
  const [devices, setDevices] = useState([{ name: '', deviceType: 'LIGHT', metadata: '' }]);
  const [msg, setMsg]         = useState('');
  const [cloneTheme, setCloneTheme] = useState('');
  const [cloningId, setCloningId]   = useState(null);

  useEffect(() => { fetchRooms(); }, []);
  const fetchRooms = () => getRooms().then(r => setRooms(r.data)).catch(() => {});

  const handleCreate = async () => {
    try {
      await createRoom({ ...form, timeLimitMinutes: Number(form.timeLimitMinutes), maxHints: Number(form.maxHints), puzzles: puzzles.map(p => ({ ...p, hints: p.hints.filter(h => h.trim()) })), devices });
      setMsg('success:Room created successfully!');
      fetchRooms();
    } catch { setMsg('error:Failed to create room.'); }
  };

  const handleDelete = async (id) => { await deleteRoom(id); fetchRooms(); };

  const handleClone = async (id) => {
    try {
      await cloneRoom(id, cloneTheme.trim() || 'Cloned Room');
      setMsg('success:Room cloned!');
      setCloningId(null); setCloneTheme(''); fetchRooms();
    } catch { setMsg('error:Clone failed.'); }
  };

  const updatePuzzle = (i, f, v) => { const p = [...puzzles]; p[i][f] = v; setPuzzles(p); };
  const updateDevice = (i, f, v) => { const d = [...devices]; d[i][f] = v; setDevices(d); };
  const msgType = msg.startsWith('success') ? 'success' : 'error';
  const msgText = msg.split(':')[1];
  const diffColor = { EASY: '#2ecc71', MEDIUM: '#f39c12', HARD: '#e74c3c' };

  return (
    <div>
      <h1>🏰 Admin Dashboard</h1>
      {msg && <div style={{ ...S.alert, background: msgType === 'success' ? '#0d2a1a' : '#2a0d0d', borderColor: msgType === 'success' ? '#2ecc71' : '#e74c3c', color: msgType === 'success' ? '#2ecc71' : '#e74c3c' }}>{msgText}</div>}

      <section style={S.card}>
        <h2>All Rooms</h2>
        {rooms.length === 0
          ? <div style={S.empty}>No rooms yet — create one below.</div>
          : <div style={S.grid}>
              {rooms.map(room => (
                <div key={room.id} style={S.roomCard}>
                  <div style={S.roomHeader}>
                    <div style={S.roomTheme}>{room.theme}</div>
                    <span style={{ ...S.diffBadge, color: diffColor[room.difficulty], borderColor: diffColor[room.difficulty] }}>{room.difficulty}</span>
                  </div>
                  <div style={S.roomStats}>
                    <span style={S.stat}>⏱ {room.timeLimitMinutes}m</span>
                    <span style={S.stat}>🧩 {room.puzzles?.length || 0} puzzles</span>
                    <span style={S.stat}>💡 {room.maxHints} hints</span>
                  </div>
                  <div style={{ ...S.statePill, background: room.state === 'RUNNING' ? '#0d2a1a' : '#1a1a2e', color: room.state === 'RUNNING' ? '#2ecc71' : '#7070a0' }}>{room.state}</div>
                  <div style={S.btnRow}>
                    <button style={S.cloneBtn} onClick={() => { setCloningId(room.id); setCloneTheme(''); }}>Clone</button>
                    <button style={S.deleteBtn} onClick={() => handleDelete(room.id)}>Delete</button>
                  </div>
                  {cloningId === room.id && (
                    <div style={{ marginTop: 10 }}>
                      <input placeholder="New theme name..." value={cloneTheme} onChange={e => setCloneTheme(e.target.value)} style={{ marginBottom: 8 }} />
                      <button style={S.confirmBtn} onClick={() => handleClone(room.id)}>Confirm Clone</button>
                    </div>
                  )}
                </div>
              ))}
            </div>
        }
      </section>

      <section style={S.card}>
        <h2>Create New Room</h2>
        <div style={S.formGrid}>
          <div><label>Theme</label><input value={form.theme} onChange={e => setForm({ ...form, theme: e.target.value })} placeholder="e.g. Haunted Mansion" /></div>
          <div><label>Difficulty</label><select value={form.difficulty} onChange={e => setForm({ ...form, difficulty: e.target.value })}><option>EASY</option><option>MEDIUM</option><option>HARD</option></select></div>
          <div><label>Time Limit (min)</label><input type="number" value={form.timeLimitMinutes} onChange={e => setForm({ ...form, timeLimitMinutes: e.target.value })} /></div>
          <div><label>Max Hints</label><input type="number" value={form.maxHints} onChange={e => setForm({ ...form, maxHints: e.target.value })} /></div>
        </div>
        <div style={{ marginBottom: 16 }}><label>Description</label><input value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="Describe the room..." /></div>

        <h3>🧩 Puzzles</h3>
        {puzzles.map((p, i) => (
          <div key={i} style={S.subCard}>
            <div style={S.formGrid}>
              <div><label>Title</label><input value={p.title} onChange={e => updatePuzzle(i, 'title', e.target.value)} placeholder="Puzzle title" /></div>
              <div><label>Type</label><select value={p.type} onChange={e => updatePuzzle(i, 'type', e.target.value)}><option>LOGIC</option><option>CIPHER</option><option>MORSE</option></select></div>
              <div><label>Answer</label><input value={p.answer} onChange={e => updatePuzzle(i, 'answer', e.target.value)} placeholder="Correct answer" /></div>
            </div>
            <div style={{ marginBottom: 8 }}><label>Description / Clue</label><input value={p.description} onChange={e => updatePuzzle(i, 'description', e.target.value)} placeholder="What the player sees" /></div>
            <div><label>Hint 1</label><input value={p.hints[0]} onChange={e => { const h = [...p.hints]; h[0] = e.target.value; updatePuzzle(i, 'hints', h); }} placeholder="Optional hint" /></div>
          </div>
        ))}
        <button style={S.addBtn} onClick={() => setPuzzles([...puzzles, { title: '', description: '', answer: '', type: 'LOGIC', hints: [''] }])}>+ Add Puzzle</button>

        <h3 style={{ marginTop: 20 }}>💡 Devices</h3>
        {devices.map((d, i) => (
          <div key={i} style={S.subCard}>
            <div style={S.formGrid}>
              <div><label>Name</label><input value={d.name} onChange={e => updateDevice(i, 'name', e.target.value)} placeholder="e.g. Fog Machine" /></div>
              <div><label>Type</label><select value={d.deviceType} onChange={e => updateDevice(i, 'deviceType', e.target.value)}><option>LIGHT</option><option>LOCK</option><option>SOUND</option><option>FOG</option></select></div>
              <div><label>Metadata</label><input value={d.metadata} onChange={e => updateDevice(i, 'metadata', e.target.value)} placeholder="e.g. red" /></div>
            </div>
          </div>
        ))}
        <button style={S.addBtn} onClick={() => setDevices([...devices, { name: '', deviceType: 'LIGHT', metadata: '' }])}>+ Add Device</button>
        <div style={{ marginTop: 24 }}><button style={S.primaryBtn} onClick={handleCreate}>Create Room</button></div>
      </section>
    </div>
  );
}

const S = {
  card:       { background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 12, padding: 24, marginBottom: 24 },
  alert:      { border: '1px solid', borderRadius: 8, padding: '12px 16px', marginBottom: 16, fontSize: 14 },
  empty:      { color: '#534AB7', fontSize: 14, padding: '20px 0' },
  grid:       { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: 16 },
  roomCard:   { background: '#13132a', border: '1px solid #2d2d4e', borderRadius: 10, padding: 16 },
  roomHeader: { display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 10 },
  roomTheme:  { fontWeight: 700, fontSize: 15, color: '#e8e0ff' },
  diffBadge:  { fontSize: 10, border: '1px solid', borderRadius: 4, padding: '2px 8px', fontWeight: 600 },
  roomStats:  { display: 'flex', gap: 10, marginBottom: 10, flexWrap: 'wrap' },
  stat:       { fontSize: 12, color: '#7070a0' },
  statePill:  { display: 'inline-block', fontSize: 11, fontWeight: 600, padding: '3px 10px', borderRadius: 12, marginBottom: 12, letterSpacing: 0.5 },
  btnRow:     { display: 'flex', gap: 8 },
  cloneBtn:   { flex: 1, background: '#1a1a4e', color: '#8b7cf8', border: '1px solid #3d3d8e', borderRadius: 6, padding: '7px 0', fontSize: 13 },
  deleteBtn:  { flex: 1, background: '#2a0d0d', color: '#e74c3c', border: '1px solid #5a1a1a', borderRadius: 6, padding: '7px 0', fontSize: 13 },
  confirmBtn: { width: '100%', background: '#0d2a1a', color: '#2ecc71', border: '1px solid #1a5a30', borderRadius: 6, padding: '8px 0', fontSize: 13 },
  formGrid:   { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))', gap: 12, marginBottom: 12 },
  subCard:    { background: '#13132a', border: '1px solid #2d2d4e', borderRadius: 8, padding: 14, marginBottom: 10 },
  addBtn:     { background: '#1a1a3a', color: '#8b7cf8', border: '1px solid #3d3d6e', borderRadius: 6, padding: '7px 16px', fontSize: 13 },
  primaryBtn: { background: '#8b7cf8', color: '#fff', borderRadius: 8, padding: '11px 32px', fontSize: 15, fontWeight: 600 },
};
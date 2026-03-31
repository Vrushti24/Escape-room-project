import React, { useEffect, useState } from 'react';
import { getRooms, createRoom, deleteRoom } from '../services/api';

export default function AdminDashboard() {
  const [rooms, setRooms]     = useState([]);
  const [form, setForm]       = useState({ theme: '', description: '', difficulty: 'MEDIUM', timeLimitMinutes: 60, maxHints: 3 });
  const [puzzles, setPuzzles] = useState([{ title: '', description: '', answer: '', type: 'LOGIC', hints: [''] }]);
  const [devices, setDevices] = useState([{ name: '', deviceType: 'LIGHT', metadata: '' }]);
  const [msg, setMsg]         = useState('');

  useEffect(() => { fetchRooms(); }, []);

  const fetchRooms = () => getRooms().then(r => setRooms(r.data)).catch(() => {});

  const handleCreateRoom = async () => {
    try {
      const payload = {
        ...form,
        timeLimitMinutes: Number(form.timeLimitMinutes),
        maxHints: Number(form.maxHints),
        puzzles: puzzles.map(p => ({ ...p, hints: p.hints.filter(h => h.trim()) })),
        devices
      };
      await createRoom(payload);
      setMsg('✅ Room created!');
      fetchRooms();
    } catch (e) {
      setMsg('❌ Failed to create room.');
    }
  };

  const handleDelete = async (id) => {
    await deleteRoom(id);
    fetchRooms();
  };

  const updatePuzzle = (i, field, val) => {
    const p = [...puzzles]; p[i][field] = val; setPuzzles(p);
  };

  const updateDevice = (i, field, val) => {
    const d = [...devices]; d[i][field] = val; setDevices(d);
  };

  return (
    <div>
      <h1>🏢 Admin Dashboard</h1>

      {/* ── Room List ── */}
      <section style={styles.card}>
        <h2>All Rooms</h2>
        {rooms.length === 0 && <p style={{ color: '#888' }}>No rooms yet. Create one below.</p>}
        <div style={styles.grid}>
          {rooms.map(room => (
            <div key={room.id} style={styles.roomCard}>
              <div style={styles.roomTheme}>{room.theme}</div>
              <div style={styles.roomMeta}>Difficulty: {room.difficulty}</div>
              <div style={styles.roomMeta}>Time: {room.timeLimitMinutes} min</div>
              <div style={styles.roomMeta}>Puzzles: {room.puzzles?.length || 0}</div>
              <div style={styles.roomMeta}>State: <span style={stateColor(room.state)}>{room.state}</span></div>
              <button style={styles.deleteBtn} onClick={() => handleDelete(room.id)}>Delete</button>
            </div>
          ))}
        </div>
      </section>

      {/* ── Create Room ── */}
      <section style={styles.card}>
        <h2>Create New Room</h2>
        {msg && <p style={{ marginBottom: 12, color: msg.startsWith('✅') ? 'green' : 'red' }}>{msg}</p>}

        <div style={styles.row}>
          <div style={styles.field}><label>Theme</label><input value={form.theme} onChange={e => setForm({ ...form, theme: e.target.value })} placeholder="e.g. Haunted Mansion" /></div>
          <div style={styles.field}><label>Difficulty</label>
            <select value={form.difficulty} onChange={e => setForm({ ...form, difficulty: e.target.value })}>
              <option>EASY</option><option>MEDIUM</option><option>HARD</option>
            </select>
          </div>
          <div style={styles.field}><label>Time Limit (min)</label><input type="number" value={form.timeLimitMinutes} onChange={e => setForm({ ...form, timeLimitMinutes: e.target.value })} /></div>
          <div style={styles.field}><label>Max Hints</label><input type="number" value={form.maxHints} onChange={e => setForm({ ...form, maxHints: e.target.value })} /></div>
        </div>
        <div style={styles.field}>
          <label>Description</label>
          <input value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="Describe the room..." />
        </div>

        {/* Puzzles */}
        <h3 style={{ marginTop: 20 }}>Puzzles</h3>
        {puzzles.map((p, i) => (
          <div key={i} style={styles.subCard}>
            <div style={styles.row}>
              <div style={styles.field}><label>Title</label><input value={p.title} onChange={e => updatePuzzle(i, 'title', e.target.value)} placeholder="Puzzle title" /></div>
              <div style={styles.field}><label>Type</label>
                <select value={p.type} onChange={e => updatePuzzle(i, 'type', e.target.value)}>
                  <option>LOGIC</option><option>CIPHER</option><option>MORSE</option>
                </select>
              </div>
              <div style={styles.field}><label>Answer</label><input value={p.answer} onChange={e => updatePuzzle(i, 'answer', e.target.value)} placeholder="Correct answer" /></div>
            </div>
            <div style={styles.field}><label>Description / Clue</label><input value={p.description} onChange={e => updatePuzzle(i, 'description', e.target.value)} placeholder="What the player sees" /></div>
            <div style={styles.field}><label>Hint 1</label><input value={p.hints[0]} onChange={e => { const h = [...p.hints]; h[0] = e.target.value; updatePuzzle(i, 'hints', h); }} placeholder="Optional hint" /></div>
          </div>
        ))}
        <button style={styles.addBtn} onClick={() => setPuzzles([...puzzles, { title: '', description: '', answer: '', type: 'LOGIC', hints: [''] }])}>+ Add Puzzle</button>

        {/* Devices */}
        <h3 style={{ marginTop: 20 }}>Devices</h3>
        {devices.map((d, i) => (
          <div key={i} style={styles.subCard}>
            <div style={styles.row}>
              <div style={styles.field}><label>Name</label><input value={d.name} onChange={e => updateDevice(i, 'name', e.target.value)} placeholder="e.g. Entrance Light" /></div>
              <div style={styles.field}><label>Type</label>
                <select value={d.deviceType} onChange={e => updateDevice(i, 'deviceType', e.target.value)}>
                  <option>LIGHT</option><option>LOCK</option><option>SOUND</option><option>FOG</option>
                </select>
              </div>
              <div style={styles.field}><label>Metadata</label><input value={d.metadata} onChange={e => updateDevice(i, 'metadata', e.target.value)} placeholder="e.g. red, creaking.mp3" /></div>
            </div>
          </div>
        ))}
        <button style={styles.addBtn} onClick={() => setDevices([...devices, { name: '', deviceType: 'LIGHT', metadata: '' }])}>+ Add Device</button>

        <br /><br />
        <button style={styles.createBtn} onClick={handleCreateRoom}>Create Room</button>
      </section>
    </div>
  );
}

const stateColor = (s) => ({ color: s === 'RUNNING' ? '#27ae60' : s === 'COMPLETED' ? '#2980b9' : '#888' });

const styles = {
  card:      { background: '#fff', borderRadius: 10, padding: 24, marginBottom: 24, boxShadow: '0 2px 8px rgba(0,0,0,0.07)' },
  grid:      { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 16 },
  roomCard:  { background: '#F8FAFC', border: '1px solid #E0E6ED', borderRadius: 8, padding: 16 },
  roomTheme: { fontWeight: 'bold', fontSize: 16, color: '#1E3A5F', marginBottom: 6 },
  roomMeta:  { fontSize: 13, color: '#555', marginBottom: 3 },
  deleteBtn: { marginTop: 10, background: '#e74c3c', color: '#fff', width: '100%' },
  row:       { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: 12, marginBottom: 10 },
  field:     { display: 'flex', flexDirection: 'column', gap: 4 },
  subCard:   { background: '#F8FAFC', border: '1px solid #E0E6ED', borderRadius: 8, padding: 14, marginBottom: 10 },
  addBtn:    { background: '#ECF0F1', color: '#2C3E50', marginTop: 6, padding: '6px 14px' },
  createBtn: { background: '#1E3A5F', color: '#fff', padding: '10px 28px', fontSize: 15 },
};

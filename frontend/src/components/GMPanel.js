import React, { useEffect, useState, useRef } from 'react';
import { getRooms, startSession, getSession, pauseSession, resumeSession, changeDifficulty, sendHint, getGMEvents, getDevicesByRoom, turnOnDevice, turnOffDevice, lockDevice, unlockDevice, undoDevice } from '../services/api';

export default function GMPanel() {
  const [rooms, setRooms]               = useState([]);
  const [selectedRoom, setSelectedRoom] = useState(null);
  const [difficulty, setDifficulty]     = useState('MEDIUM');
  const [session, setSession]           = useState(null);
  const [devices, setDevices]           = useState([]);
  const [events, setEvents]             = useState([]);
  const [hint, setHint]                 = useState('');
  const [msg, setMsg]                   = useState('');
  const pollRef                         = useRef(null);

  useEffect(() => { getRooms().then(r => setRooms(r.data)); return () => clearInterval(pollRef.current); }, []);

  useEffect(() => {
    if (session) {
      pollRef.current = setInterval(async () => {
        const s = await getSession(session.id); setSession(s.data);
        const e = await getGMEvents(); setEvents(e.data);
      }, 3000);
    }
    return () => clearInterval(pollRef.current);
  }, [session?.id]);

  const handleStart = async () => {
    if (!selectedRoom) return setMsg('Select a room first.');
    try {
      const res = await startSession(selectedRoom.id, difficulty);
      setSession(res.data);
      const devRes = await getDevicesByRoom(selectedRoom.id);
      setDevices(devRes.data); setMsg('');
    } catch { setMsg('Failed to start session.'); }
  };

  const handleDevice = async (id, action) => {
    const actions = { on: turnOnDevice, off: turnOffDevice, lock: lockDevice, unlock: unlockDevice };
    await actions[action](id);
    const devRes = await getDevicesByRoom(selectedRoom.id);
    setDevices(devRes.data);
  };

  const handleHint = async () => {
    if (!hint.trim()) return;
    await sendHint(session.id, hint);
    setHint(''); setMsg('Hint sent!');
    setTimeout(() => setMsg(''), 2000);
  };

  const puzzles    = session?.room?.puzzles || [];
  const stateColor = { RUNNING: '#2ecc71', PAUSED: '#f39c12', COMPLETED: '#8b7cf8', FAILED: '#e74c3c' };
  const deviceIcon = { LIGHT: '💡', LOCK: '🔒', SOUND: '🔊', FOG: '🌫️' };
  const puzzleIcon = { LOCKED: '🔒', ACTIVE: '🔓', ATTEMPTING: '⏳', SOLVED: '✅' };

  return (
    <div>
      <h1>🎮 Game Master Panel</h1>
      {!session ? (
        <section style={S.card}>
          <h2>Start a Session</h2>
          {msg && <div style={S.errorMsg}>{msg}</div>}
          <div style={S.formGrid}>
            <div><label>Select Room</label>
              <select onChange={e => setSelectedRoom(rooms.find(r => r.id === Number(e.target.value)))}>
                <option value="">-- choose a room --</option>
                {rooms.map(r => <option key={r.id} value={r.id}>{r.theme}</option>)}
              </select>
            </div>
            <div><label>Difficulty</label>
              <select value={difficulty} onChange={e => setDifficulty(e.target.value)}>
                <option>EASY</option><option>MEDIUM</option><option>HARD</option>
              </select>
            </div>
          </div>
          <button style={S.primaryBtn} onClick={handleStart}>Start Session</button>
        </section>
      ) : (
        <div style={S.twoCol}>
          <div>
            <section style={S.card}>
              <div style={S.sessionTop}>
                <div>
                  <div style={S.sessionTitle}>{session.room?.theme}</div>
                  <span style={{ ...S.stateBadge, background: (stateColor[session.state] || '#8b7cf8') + '22', color: stateColor[session.state] || '#8b7cf8', borderColor: stateColor[session.state] || '#8b7cf8' }}>{session.state}</span>
                </div>
                <div style={{ display: 'flex', gap: 8 }}>
                  {session.state === 'RUNNING'
                    ? <button style={S.warnBtn} onClick={() => pauseSession(session.id).then(r => setSession(r.data))}>⏸ Pause</button>
                    : <button style={S.successBtn} onClick={() => resumeSession(session.id).then(r => setSession(r.data))}>▶ Resume</button>}
                </div>
              </div>
              <div style={S.metaRow}>
                <span style={S.metaItem}>🧩 Puzzle {session.currentPuzzleIndex + 1}/{puzzles.length}</span>
                <span style={S.metaItem}>💡 {session.hintsUsed} hints used</span>
              </div>
            </section>

            <section style={S.card}>
              <h2>Puzzle Progress</h2>
              {puzzles.map(p => (
                <div key={p.id} style={S.puzzleRow}>
                  <span style={{ fontSize: 18 }}>{puzzleIcon[p.state] || '?'}</span>
                  <div>
                    <div style={{ color: p.state === 'ACTIVE' ? '#e8e0ff' : '#7070a0', fontWeight: p.state === 'ACTIVE' ? 600 : 400, fontSize: 14 }}>{p.title}</div>
                    <div style={{ fontSize: 11, color: '#534AB7' }}>{p.type} — {p.state}</div>
                  </div>
                </div>
              ))}
            </section>

            <section style={S.card}>
              <h2>Send Hint</h2>
              {msg && <div style={{ color: '#2ecc71', fontSize: 13, marginBottom: 8 }}>{msg}</div>}
              <div style={{ display: 'flex', gap: 8 }}>
                <input value={hint} onChange={e => setHint(e.target.value)} onKeyDown={e => e.key === 'Enter' && handleHint()} placeholder="Type a hint for players..." />
                <button style={S.primaryBtn} onClick={handleHint}>Send</button>
              </div>
            </section>

            <section style={S.card}>
              <h2>Difficulty</h2>
              <div style={{ display: 'flex', gap: 8 }}>
                {['EASY', 'MEDIUM', 'HARD'].map(d => (
                  <button key={d} style={d === difficulty ? S.diffActive : S.diffInactive}
                    onClick={() => { setDifficulty(d); changeDifficulty(session.id, d); }}>{d}</button>
                ))}
              </div>
            </section>
          </div>

          <div>
            <section style={S.card}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
                <h2 style={{ margin: 0 }}>Devices</h2>
                <button style={S.undoBtn} onClick={undoDevice}>↩ Undo</button>
              </div>
              {devices.length === 0
                ? <div style={{ color: '#534AB7', fontSize: 14 }}>No devices in this room.</div>
                : devices.map(d => (
                  <div key={d.id} style={S.deviceRow}>
                    <div>
                      <span style={{ fontWeight: 600, color: '#c9b8ff' }}>{deviceIcon[d.deviceType] || '📦'} {d.name}</span>
                      <span style={{ marginLeft: 8, fontSize: 11, color: '#534AB7' }}>{d.state}</span>
                    </div>
                    <div style={{ display: 'flex', gap: 6 }}>
                      {d.deviceType === 'LOCK'
                        ? <><button style={S.devBtn} onClick={() => handleDevice(d.id, 'lock')}>Lock</button><button style={S.devBtn} onClick={() => handleDevice(d.id, 'unlock')}>Unlock</button></>
                        : <><button style={S.devBtn} onClick={() => handleDevice(d.id, 'on')}>ON</button><button style={S.devBtn} onClick={() => handleDevice(d.id, 'off')}>OFF</button></>}
                    </div>
                  </div>
                ))}
            </section>

            <section style={S.card}>
              <h2>Event Log</h2>
              <div style={S.eventLog}>
                {events.length === 0
                  ? <div style={{ color: '#534AB7', fontSize: 13 }}>No events yet.</div>
                  : [...events].reverse().map((e, i) => <div key={i} style={S.eventItem}>{e}</div>)}
              </div>
            </section>
          </div>
        </div>
      )}
    </div>
  );
}

const S = {
  card:         { background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 12, padding: 20, marginBottom: 16 },
  twoCol:       { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 },
  formGrid:     { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, marginBottom: 16 },
  primaryBtn:   { background: '#8b7cf8', color: '#fff', padding: '10px 22px', fontWeight: 600 },
  warnBtn:      { background: '#2a1800', color: '#f39c12', border: '1px solid #5a3a00', borderRadius: 6, padding: '7px 16px' },
  successBtn:   { background: '#0d2a1a', color: '#2ecc71', border: '1px solid #1a5a30', borderRadius: 6, padding: '7px 16px' },
  errorMsg:     { color: '#e74c3c', fontSize: 13, marginBottom: 10 },
  sessionTop:   { display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 12 },
  sessionTitle: { fontSize: 18, fontWeight: 700, color: '#e8e0ff', marginBottom: 6 },
  stateBadge:   { fontSize: 11, fontWeight: 700, border: '1px solid', borderRadius: 12, padding: '3px 12px', letterSpacing: 0.5 },
  metaRow:      { display: 'flex', gap: 16 },
  metaItem:     { fontSize: 13, color: '#7070a0' },
  puzzleRow:    { display: 'flex', gap: 12, alignItems: 'center', padding: '10px 0', borderBottom: '1px solid #1e1e3a' },
  deviceRow:    { display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '10px 0', borderBottom: '1px solid #1e1e3a' },
  devBtn:       { background: '#1a1a3a', color: '#c9b8ff', border: '1px solid #2d2d4e', borderRadius: 6, padding: '5px 14px', fontSize: 13 },
  undoBtn:      { background: '#1a1a3a', color: '#7070a0', border: '1px solid #2d2d4e', borderRadius: 6, padding: '5px 14px', fontSize: 13 },
  diffActive:   { background: '#8b7cf8', color: '#fff', padding: '7px 20px', fontWeight: 600 },
  diffInactive: { background: '#1a1a3a', color: '#7070a0', border: '1px solid #2d2d4e', padding: '7px 20px' },
  eventLog:     { background: '#080812', borderRadius: 8, padding: 12, maxHeight: 260, overflowY: 'auto' },
  eventItem:    { fontSize: 12, color: '#7070a0', padding: '4px 0', borderBottom: '1px solid #1e1e3a' },
};
import React, { useEffect, useState, useRef } from 'react';
import {
  getRooms, startSession, getSession, pauseSession, resumeSession,
  changeDifficulty, sendHint, getGMEvents,
  getDevicesByRoom, turnOnDevice, turnOffDevice, lockDevice, unlockDevice, undoDevice
} from '../services/api';

export default function GMPanel() {
  const [rooms, setRooms]           = useState([]);
  const [selectedRoom, setSelectedRoom] = useState(null);
  const [difficulty, setDifficulty] = useState('MEDIUM');
  const [session, setSession]       = useState(null);
  const [devices, setDevices]       = useState([]);
  const [events, setEvents]         = useState([]);
  const [hint, setHint]             = useState('');
  const [msg, setMsg]               = useState('');
  const pollRef                     = useRef(null);

  useEffect(() => {
    getRooms().then(r => setRooms(r.data));
    return () => clearInterval(pollRef.current);
  }, []);

  // Poll session + events every 3 seconds once active
  useEffect(() => {
    if (session) {
      pollRef.current = setInterval(async () => {
        const s = await getSession(session.id);
        setSession(s.data);
        const e = await getGMEvents();
        setEvents(e.data);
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
      setDevices(devRes.data);
      setMsg('');
    } catch (e) { setMsg('Failed to start session.'); }
  };

  const handlePause  = () => pauseSession(session.id).then(r => setSession(r.data));
  const handleResume = () => resumeSession(session.id).then(r => setSession(r.data));

  const handleDifficulty = async (d) => {
    setDifficulty(d);
    if (session) await changeDifficulty(session.id, d);
  };

  const handleHint = async () => {
    if (!hint.trim()) return;
    await sendHint(session.id, hint);
    setHint('');
    setMsg('Hint sent!');
  };

  const handleDevice = async (deviceId, action) => {
    const actions = { on: turnOnDevice, off: turnOffDevice, lock: lockDevice, unlock: unlockDevice };
    await actions[action](deviceId);
    const devRes = await getDevicesByRoom(selectedRoom.id);
    setDevices(devRes.data);
  };

  const handleUndo = async () => {
    await undoDevice();
    const devRes = await getDevicesByRoom(selectedRoom.id);
    setDevices(devRes.data);
  };

  const puzzles = session?.room?.puzzles || [];

  return (
    <div>
      <h1>🎮 Game Master Panel</h1>

      {!session ? (
        <section style={styles.card}>
          <h2>Start a Session</h2>
          {msg && <p style={{ color: 'red', marginBottom: 10 }}>{msg}</p>}
          <div style={styles.row}>
            <div style={styles.field}>
              <label>Select Room</label>
              <select onChange={e => setSelectedRoom(rooms.find(r => r.id === Number(e.target.value)))}>
                <option value="">-- pick a room --</option>
                {rooms.map(r => <option key={r.id} value={r.id}>{r.theme}</option>)}
              </select>
            </div>
            <div style={styles.field}>
              <label>Difficulty</label>
              <select value={difficulty} onChange={e => setDifficulty(e.target.value)}>
                <option>EASY</option><option>MEDIUM</option><option>HARD</option>
              </select>
            </div>
          </div>
          <button style={styles.primaryBtn} onClick={handleStart}>Start Session</button>
        </section>
      ) : (
        <div style={styles.twoCol}>

          {/* ── LEFT: Session + Puzzles ── */}
          <div>
            <section style={styles.card}>
              <div style={styles.sessionHeader}>
                <div>
                  <h2>{session.room?.theme}</h2>
                  <span style={stateChip(session.state)}>{session.state}</span>
                </div>
                <div style={{ display: 'flex', gap: 8 }}>
                  {session.state === 'RUNNING'
                    ? <button style={styles.warnBtn} onClick={handlePause}>⏸ Pause</button>
                    : <button style={styles.successBtn} onClick={handleResume}>▶ Resume</button>}
                </div>
              </div>
              <div style={styles.metaRow}>
                <span>Hints used: {session.hintsUsed}</span>
                <span>Puzzle: {session.currentPuzzleIndex + 1} / {puzzles.length}</span>
              </div>
            </section>

            {/* Puzzle Progress */}
            <section style={styles.card}>
              <h2>Puzzle Progress</h2>
              {puzzles.map((p, i) => (
                <div key={p.id} style={styles.puzzleRow}>
                  <span style={puzzleIcon(p.state)}>{puzzleEmoji(p.state)}</span>
                  <div>
                    <div style={{ fontWeight: 'bold' }}>{p.title}</div>
                    <div style={{ fontSize: 12, color: '#888' }}>{p.type} — {p.state}</div>
                  </div>
                </div>
              ))}
            </section>

            {/* Hints */}
            <section style={styles.card}>
              <h2>Send Hint</h2>
              {msg && <p style={{ color: 'green', marginBottom: 8 }}>{msg}</p>}
              <div style={{ display: 'flex', gap: 8 }}>
                <input value={hint} onChange={e => setHint(e.target.value)} placeholder="Type a hint for players..." />
                <button style={styles.primaryBtn} onClick={handleHint}>Send</button>
              </div>
            </section>

            {/* Difficulty */}
            <section style={styles.card}>
              <h2>Difficulty</h2>
              <div style={{ display: 'flex', gap: 8 }}>
                {['EASY', 'MEDIUM', 'HARD'].map(d => (
                  <button key={d}
                    style={d === difficulty ? styles.activeDiff : styles.inactiveDiff}
                    onClick={() => handleDifficulty(d)}>{d}</button>
                ))}
              </div>
            </section>
          </div>

          {/* ── RIGHT: Devices + Events ── */}
          <div>
            <section style={styles.card}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
                <h2 style={{ margin: 0 }}>Devices</h2>
                <button style={styles.undoBtn} onClick={handleUndo}>↩ Undo</button>
              </div>
              {devices.length === 0 && <p style={{ color: '#888' }}>No devices in this room.</p>}
              {devices.map(d => (
                <div key={d.id} style={styles.deviceRow}>
                  <div>
                    <span style={{ fontWeight: 'bold' }}>{deviceEmoji(d.deviceType)} {d.name}</span>
                    <span style={{ marginLeft: 8, fontSize: 12, color: '#888' }}>{d.state}</span>
                  </div>
                  <div style={{ display: 'flex', gap: 6 }}>
                    {d.deviceType === 'LOCK'
                      ? <>
                          <button style={styles.deviceBtn} onClick={() => handleDevice(d.id, 'lock')}>Lock</button>
                          <button style={styles.deviceBtn} onClick={() => handleDevice(d.id, 'unlock')}>Unlock</button>
                        </>
                      : <>
                          <button style={styles.deviceBtn} onClick={() => handleDevice(d.id, 'on')}>ON</button>
                          <button style={styles.deviceBtn} onClick={() => handleDevice(d.id, 'off')}>OFF</button>
                        </>
                    }
                  </div>
                </div>
              ))}
            </section>

            {/* Event Log */}
            <section style={styles.card}>
              <h2>Event Log</h2>
              <div style={styles.eventLog}>
                {events.length === 0 && <p style={{ color: '#888' }}>No events yet.</p>}
                {[...events].reverse().map((e, i) => (
                  <div key={i} style={styles.eventItem}>{e}</div>
                ))}
              </div>
            </section>
          </div>
        </div>
      )}
    </div>
  );
}

const puzzleEmoji = (s) => ({ LOCKED: '🔒', ACTIVE: '🔓', ATTEMPTING: '⏳', SOLVED: '✅' }[s] || '?');
const deviceEmoji = (t) => ({ LIGHT: '💡', LOCK: '🔒', SOUND: '🔊', FOG: '🌫️' }[t] || '📦');
const stateChip = (s) => ({
  display: 'inline-block', padding: '3px 10px', borderRadius: 12, fontSize: 12, fontWeight: 'bold',
  background: s === 'RUNNING' ? '#d5f5e3' : s === 'PAUSED' ? '#fef9e7' : '#eaf0fb',
  color: s === 'RUNNING' ? '#1e8449' : s === 'PAUSED' ? '#b7950b' : '#1a5276'
});
const puzzleIcon = () => ({ marginRight: 12, fontSize: 20 });

const styles = {
  card:          { background: '#fff', borderRadius: 10, padding: 20, marginBottom: 16, boxShadow: '0 2px 8px rgba(0,0,0,0.07)' },
  twoCol:        { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 },
  row:           { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, marginBottom: 14 },
  field:         { display: 'flex', flexDirection: 'column', gap: 4 },
  sessionHeader: { display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 10 },
  metaRow:       { display: 'flex', gap: 20, fontSize: 13, color: '#666' },
  puzzleRow:     { display: 'flex', alignItems: 'center', gap: 12, padding: '10px 0', borderBottom: '1px solid #f0f0f0' },
  deviceRow:     { display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '10px 0', borderBottom: '1px solid #f0f0f0' },
  deviceBtn:     { background: '#ECF0F1', color: '#2C3E50', padding: '5px 12px', fontSize: 13 },
  primaryBtn:    { background: '#1E3A5F', color: '#fff', padding: '9px 20px' },
  successBtn:    { background: '#27ae60', color: '#fff', padding: '7px 16px' },
  warnBtn:       { background: '#e67e22', color: '#fff', padding: '7px 16px' },
  undoBtn:       { background: '#ECF0F1', color: '#555', padding: '6px 14px', fontSize: 13 },
  activeDiff:    { background: '#1E3A5F', color: '#fff', padding: '7px 18px' },
  inactiveDiff:  { background: '#ECF0F1', color: '#555', padding: '7px 18px' },
  eventLog:      { maxHeight: 240, overflowY: 'auto', background: '#F8FAFC', borderRadius: 6, padding: 10 },
  eventItem:     { fontSize: 12, color: '#444', padding: '4px 0', borderBottom: '1px solid #eee' },
};

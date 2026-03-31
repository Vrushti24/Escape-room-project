import React, { useEffect, useState, useRef } from 'react';
import { getRooms, startSession, getSession, submitAnswer, getPlayerNotifications } from '../services/api';

export default function PlayerInterface() {
  const [rooms, setRooms]           = useState([]);
  const [selectedRoomId, setSelectedRoomId] = useState('');
  const [difficulty, setDifficulty] = useState('MEDIUM');
  const [session, setSession]       = useState(null);
  const [answer, setAnswer]         = useState('');
  const [feedback, setFeedback]     = useState('');
  const [notifications, setNotifications] = useState([]);
  const [timeLeft, setTimeLeft]     = useState(null);
  const timerRef                    = useRef(null);
  const pollRef                     = useRef(null);

  useEffect(() => {
    getRooms().then(r => setRooms(r.data));
    return () => { clearInterval(timerRef.current); clearInterval(pollRef.current); };
  }, []);

  // Countdown timer
  useEffect(() => {
    if (session && session.state === 'RUNNING' && session.room) {
      const limit = session.room.timeLimitMinutes * 60;
      const elapsed = Math.floor((Date.now() - new Date(session.startTime).getTime()) / 1000);
      setTimeLeft(Math.max(0, limit - elapsed));
      timerRef.current = setInterval(() => setTimeLeft(t => Math.max(0, t - 1)), 1000);
    }
    return () => clearInterval(timerRef.current);
  }, [session?.id]);

  // Poll for notifications and session updates every 3 seconds
  useEffect(() => {
    if (session) {
      pollRef.current = setInterval(async () => {
        const s = await getSession(session.id);
        setSession(s.data);
        const n = await getPlayerNotifications(session.id);
        setNotifications(n.data);
      }, 3000);
    }
    return () => clearInterval(pollRef.current);
  }, [session?.id]);

  const handleJoin = async () => {
    if (!selectedRoomId) return setFeedback('Pick a room first.');
    try {
      const res = await startSession(Number(selectedRoomId), difficulty);
      setSession(res.data);
      setFeedback('');
    } catch { setFeedback('Could not start session.'); }
  };

  const handleSubmit = async () => {
    if (!answer.trim()) return;
    const currentPuzzle = getCurrentPuzzle();
    if (!currentPuzzle) return;
    try {
      const res = await submitAnswer(session.id, currentPuzzle.id, answer);
      setFeedback(res.data.message);
      setAnswer('');
      const updated = await getSession(session.id);
      setSession(updated.data);
    } catch { setFeedback('Error submitting answer.'); }
  };

  const getCurrentPuzzle = () => {
    const puzzles = session?.room?.puzzles || [];
    return puzzles.find(p => p.state === 'ACTIVE' || p.state === 'ATTEMPTING');
  };

  const formatTime = (secs) => {
    if (secs == null) return '--:--';
    const m = String(Math.floor(secs / 60)).padStart(2, '0');
    const s = String(secs % 60).padStart(2, '0');
    return `${m}:${s}`;
  };

  const puzzles = session?.room?.puzzles || [];
  const currentPuzzle = getCurrentPuzzle();
  const completed = session?.state === 'COMPLETED';
  const paused    = session?.state === 'PAUSED';

  return (
    <div style={{ maxWidth: 640, margin: '0 auto' }}>
      <h1>🧩 Player Interface</h1>

      {!session ? (
        <section style={styles.card}>
          <h2>Join a Room</h2>
          {feedback && <p style={{ color: 'red', marginBottom: 10 }}>{feedback}</p>}
          <div style={styles.field}>
            <label>Select Room</label>
            <select value={selectedRoomId} onChange={e => setSelectedRoomId(e.target.value)}>
              <option value="">-- choose a room --</option>
              {rooms.map(r => <option key={r.id} value={r.id}>{r.theme}</option>)}
            </select>
          </div>
          <div style={styles.field}>
            <label>Difficulty</label>
            <select value={difficulty} onChange={e => setDifficulty(e.target.value)}>
              <option>EASY</option><option>MEDIUM</option><option>HARD</option>
            </select>
          </div>
          <button style={styles.primaryBtn} onClick={handleJoin}>Enter Room</button>
        </section>
      ) : (
        <>
          {/* ── Timer + Status Bar ── */}
          <div style={styles.timerBar}>
            <span style={styles.roomName}>{session.room?.theme}</span>
            <span style={{ ...styles.timer, color: timeLeft < 60 ? '#e74c3c' : '#fff' }}>
              ⏱ {formatTime(timeLeft)}
            </span>
          </div>

          {paused && (
            <div style={styles.pauseBanner}>⏸ Session paused by Game Master</div>
          )}

          {completed && (
            <div style={styles.successBanner}>🎉 You escaped! Congratulations!</div>
          )}

          {/* ── Notifications from GM ── */}
          {notifications.length > 0 && (
            <section style={styles.hintCard}>
              <strong>📩 Messages:</strong>
              {notifications.map((n, i) => <div key={i} style={styles.notifItem}>{n}</div>)}
            </section>
          )}

          {/* ── Current Puzzle ── */}
          {currentPuzzle && !completed && !paused && (
            <section style={styles.card}>
              <div style={styles.puzzleType}>{currentPuzzle.type} PUZZLE</div>
              <h2>{currentPuzzle.title}</h2>
              <p style={styles.puzzleDesc}>{currentPuzzle.description}</p>

              {feedback && (
                <div style={{ ...styles.feedbackBox, background: feedback.includes('Correct') ? '#d5f5e3' : '#fde8e8', color: feedback.includes('Correct') ? '#1e8449' : '#c0392b' }}>
                  {feedback}
                </div>
              )}

              <div style={styles.answerRow}>
                <input
                  value={answer}
                  onChange={e => setAnswer(e.target.value)}
                  onKeyDown={e => e.key === 'Enter' && handleSubmit()}
                  placeholder="Your answer..."
                />
                <button style={styles.primaryBtn} onClick={handleSubmit}>Submit</button>
              </div>
            </section>
          )}

          {/* ── Puzzle Progress ── */}
          <section style={styles.card}>
            <h3>Progress</h3>
            {puzzles.map((p, i) => (
              <div key={p.id} style={styles.progressRow}>
                <span style={{ fontSize: 18 }}>{puzzleEmoji(p.state)}</span>
                <div>
                  <div style={{ fontWeight: p.state === 'ACTIVE' ? 'bold' : 'normal' }}>{p.title}</div>
                  <div style={{ fontSize: 12, color: '#888' }}>{p.state}</div>
                </div>
              </div>
            ))}
          </section>
        </>
      )}
    </div>
  );
}

const puzzleEmoji = (s) => ({ LOCKED: '🔒', ACTIVE: '🔓', ATTEMPTING: '⏳', SOLVED: '✅' }[s] || '?');

const styles = {
  card:          { background: '#fff', borderRadius: 10, padding: 20, marginBottom: 16, boxShadow: '0 2px 8px rgba(0,0,0,0.07)' },
  hintCard:      { background: '#FEF9E7', border: '1px solid #F9CA24', borderRadius: 10, padding: 16, marginBottom: 16 },
  field:         { display: 'flex', flexDirection: 'column', gap: 4, marginBottom: 12 },
  primaryBtn:    { background: '#1E3A5F', color: '#fff', padding: '9px 20px', fontSize: 15 },
  timerBar:      { background: '#1E3A5F', color: '#fff', borderRadius: 10, padding: '14px 20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 },
  roomName:      { fontWeight: 'bold', fontSize: 18 },
  timer:         { fontSize: 22, fontWeight: 'bold', fontFamily: 'monospace' },
  pauseBanner:   { background: '#FEF9E7', border: '1px solid #F9CA24', borderRadius: 8, padding: '12px 16px', marginBottom: 14, textAlign: 'center', fontWeight: 'bold', color: '#9A7D0A' },
  successBanner: { background: '#D5F5E3', border: '1px solid #27AE60', borderRadius: 8, padding: '12px 16px', marginBottom: 14, textAlign: 'center', fontWeight: 'bold', color: '#1E8449', fontSize: 18 },
  puzzleType:    { fontSize: 11, fontWeight: 'bold', color: '#2980B9', letterSpacing: 1, marginBottom: 4 },
  puzzleDesc:    { color: '#555', margin: '10px 0 16px', lineHeight: 1.6 },
  feedbackBox:   { padding: '10px 14px', borderRadius: 6, marginBottom: 12, fontWeight: 'bold' },
  answerRow:     { display: 'flex', gap: 10 },
  progressRow:   { display: 'flex', gap: 12, alignItems: 'center', padding: '8px 0', borderBottom: '1px solid #f0f0f0' },
  notifItem:     { marginTop: 6, fontSize: 14, color: '#7D6608' },
};

import React, { useEffect, useState, useRef } from 'react';
import { getRooms, startSession, getSession, submitAnswer, getPlayerNotifications } from '../services/api';

export default function PlayerInterface() {
  const [rooms, setRooms]                   = useState([]);
  const [selectedRoomId, setSelectedRoomId] = useState('');
  const [difficulty, setDifficulty]         = useState('MEDIUM');
  const [session, setSession]               = useState(null);
  const [answer, setAnswer]                 = useState('');
  const [feedback, setFeedback]             = useState(null);
  const [notifications, setNotifications]   = useState([]);
  const [timeLeft, setTimeLeft]             = useState(null);
  const [charPos, setCharPos]               = useState(80);
  const [doorUnlocked, setDoorUnlocked]     = useState(false);
  const [shakeInput, setShakeInput]         = useState(false);
  const [showEscape, setShowEscape]         = useState(false);  // ← MOVED HERE
  const timerRef = useRef(null);
  const pollRef  = useRef(null);

  useEffect(() => {
    getRooms().then(r => setRooms(r.data));
    return () => { clearInterval(timerRef.current); clearInterval(pollRef.current); };
  }, []);

  useEffect(() => {
    if (session?.state === 'RUNNING' && session.room) {
      const limit = session.room.timeLimitMinutes * 60;
      const elapsed = Math.floor((Date.now() - new Date(session.startTime).getTime()) / 1000);
      setTimeLeft(Math.max(0, limit - elapsed));
      clearInterval(timerRef.current);
      timerRef.current = setInterval(() => setTimeLeft(t => Math.max(0, t - 1)), 1000);
    }
    return () => clearInterval(timerRef.current);
  }, [session?.id]);

  useEffect(() => {
    if (session) {
      pollRef.current = setInterval(async () => {
        const s = await getSession(session.id);
        setSession(s.data);
        const n = await getPlayerNotifications(session.id);
        if (n.data?.length > 0) setNotifications(prev => [...new Set([...prev, ...n.data])]);
      }, 3000);
    }
    return () => clearInterval(pollRef.current);
  }, [session?.id]);

  const handleJoin = async () => {
    if (!selectedRoomId) return;
    try {
      const res = await startSession(Number(selectedRoomId), difficulty);
      setSession(res.data);
      setCharPos(80);
      setDoorUnlocked(false);
    } catch { setFeedback({ type: 'error', msg: 'Could not start session.' }); }
  };

  const handleSubmit = async () => {
    if (!answer.trim()) return;
    const current = getCurrentPuzzle();
    if (!current) return;
    try {
      const res = await submitAnswer(session.id, current.id, answer);
      const correct = res.data.correct;
      setFeedback({ type: correct ? 'success' : 'error', msg: res.data.message });
      setAnswer('');
      if (correct) {
        const updated = await getSession(session.id);
        setSession(updated.data);
        const allPuzzles = updated.data?.room?.puzzles || [];
        const solvedCount = allPuzzles.filter(p => p.state === 'SOLVED').length;
        const total = allPuzzles.length;
        setCharPos(80 + solvedCount * 85);
        if (solvedCount >= total - 1) setDoorUnlocked(true);
        if (updated.data?.state === 'COMPLETED') {
          setCharPos(480);
          setTimeout(() => setShowEscape(true), 900);
        } else {
          setTimeout(() => setFeedback(null), 1500);
        }
      } else {
        setShakeInput(true);
        setTimeout(() => setShakeInput(false), 500);
      }
    } catch { setFeedback({ type: 'error', msg: 'Error submitting.' }); }
  };

  const getCurrentPuzzle = () =>
    (session?.room?.puzzles || []).find(p => p.state === 'ACTIVE' || p.state === 'ATTEMPTING');

  const formatTime = (s) => {
    if (s == null) return '--:--';
    return `${String(Math.floor(s / 60)).padStart(2,'0')}:${String(s % 60).padStart(2,'0')}`;
  };

  const puzzles     = session?.room?.puzzles || [];
  const current     = getCurrentPuzzle();
  const paused      = session?.state === 'PAUSED';
  const solvedCount = puzzles.filter(p => p.state === 'SOLVED').length;
  const typeLabel   = { LOGIC: 'Logic', CIPHER: 'Cipher', MORSE: 'Morse Code' };

  if (!session) return <JoinScreen rooms={rooms} selectedRoomId={selectedRoomId} setSelectedRoomId={setSelectedRoomId} difficulty={difficulty} setDifficulty={setDifficulty} onJoin={handleJoin} feedback={feedback} />;
  if (showEscape)   return <EscapeScreen session={session} timeLeft={timeLeft} puzzles={puzzles} onReplay={() => { setSession(null); setNotifications([]); setFeedback(null); setShowEscape(false); setCharPos(80); setDoorUnlocked(false); }} />;

  return (
    <div style={S.wrap}>
      <div style={S.topBar}>
        <div>
          <div style={S.roomTitle}>{session.room?.theme}</div>
          <div style={S.diffLabel}>{session.difficulty} MODE</div>
        </div>
        <div style={{ ...S.timer, color: timeLeft != null && timeLeft < 120 ? '#e74c3c' : '#2ecc71', animation: timeLeft != null && timeLeft < 30 ? 'pulse 1s infinite' : 'none' }}>
          ⏱ {formatTime(timeLeft)}
        </div>
      </div>

      <RoomScene charPos={charPos} doorUnlocked={doorUnlocked} puzzleCount={puzzles.length} solvedCount={solvedCount} />

      <div style={S.progTrack}>
        {puzzles.map((p, i) => (
          <div key={i} style={{ ...S.progSeg, background: p.state === 'SOLVED' ? '#2ecc71' : p.state === 'ACTIVE' ? '#8b7cf8' : '#1a1a2e' }} />
        ))}
      </div>

      {paused && <div style={S.pauseBanner}>⏸ Game Master paused the session</div>}

      {notifications.length > 0 && (
        <div style={S.hintBox}>
          <div style={S.hintLabel}>📩 MESSAGE FROM GM</div>
          {notifications.slice(-2).map((n, i) => <div key={i} style={S.hintText}>{n}</div>)}
        </div>
      )}

      {current && !paused && (
        <div style={S.puzzleCard}>
          <div style={S.puzzleTag}>{typeLabel[current.type] || 'Puzzle'} · {solvedCount + 1} of {puzzles.length}</div>
          <div style={S.puzzleTitle}>{current.title}</div>
          <div style={S.puzzleDesc}>{current.description}</div>
          {feedback && (
            <div style={{ ...S.feedback, background: feedback.type === 'success' ? '#0d2a1a' : '#2a0d0d', color: feedback.type === 'success' ? '#2ecc71' : '#e74c3c', borderColor: feedback.type === 'success' ? '#1a5a30' : '#5a1a1a' }}>
              {feedback.type === 'success' ? '✓' : '✗'} {feedback.msg}
            </div>
          )}
          <div style={{ display: 'flex', gap: 10 }}>
            <input
              value={answer}
              onChange={e => setAnswer(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && handleSubmit()}
              placeholder="Your answer..."
              style={{ ...S.input, borderColor: shakeInput ? '#e74c3c' : '#2d2d4e', animation: shakeInput ? 'shake 0.4s' : 'none' }}
            />
            <button style={S.submitBtn} onClick={handleSubmit}>Submit</button>
          </div>
        </div>
      )}

      <div style={S.bottomBar}>
        <div style={S.progressList}>
          {puzzles.map((p, i) => (
            <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
              <span style={{ fontSize: 14 }}>{p.state === 'SOLVED' ? '✅' : p.state === 'ACTIVE' ? '🔓' : '🔒'}</span>
              <span style={{ fontSize: 12, color: p.state === 'SOLVED' ? '#2ecc71' : p.state === 'ACTIVE' ? '#c9b8ff' : '#3d3d5e' }}>{p.title}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function RoomScene({ charPos, doorUnlocked, puzzleCount, solvedCount }) {
  return (
    <div style={SC.scene}>
      <div style={SC.wallL} />
      <div style={SC.wallR} />
      <div style={{ ...SC.torch, left: 68 }}><div style={SC.flame} /><div style={SC.torchGlow} /></div>
      <div style={{ ...SC.torch, right: 68 }}><div style={SC.flame} /><div style={SC.torchGlow} /></div>
      <div style={SC.clock}>
        <div style={SC.clockFace}>
          <div style={{ ...SC.hand, height: 10, transform: 'translateX(-50%) rotate(150deg)', background: '#8b7cf8' }} />
          <div style={{ ...SC.hand, height: 13, transform: 'translateX(-50%) rotate(270deg)', background: '#c9b8ff' }} />
          <div style={SC.clockDot} />
        </div>
        <div style={SC.clockLabel}>XII</div>
      </div>
      {Array.from({ length: puzzleCount }).map((_, i) => (
        <div key={i} style={{ ...SC.puzzleOrb, left: 160 + i * 70, background: i < solvedCount ? '#2ecc71' : i === solvedCount ? '#8b7cf8' : '#1a1a2e', boxShadow: i === solvedCount ? '0 0 12px #8b7cf8' : 'none' }} />
      ))}
      <div style={SC.door}>
        <div style={{ ...SC.doorKnob, background: doorUnlocked ? '#2ecc71' : '#534AB7', boxShadow: doorUnlocked ? '0 0 8px #2ecc71' : 'none' }} />
        {doorUnlocked && <div style={SC.doorGlow} />}
      </div>
      <div style={{ ...SC.char, left: charPos, transition: 'left 0.7s cubic-bezier(0.4,0,0.2,1)' }}>
        <div style={SC.charHead} />
        <div style={SC.charBody} />
        <div style={{ display: 'flex', gap: 2, justifyContent: 'center' }}>
          <div style={SC.charLeg} /><div style={SC.charLeg} />
        </div>
        <div style={SC.charShadow} />
      </div>
      <div style={SC.floor} />
    </div>
  );
}

function JoinScreen({ rooms, selectedRoomId, setSelectedRoomId, difficulty, setDifficulty, onJoin, feedback }) {
  return (
    <div style={S.wrap}>
      <div style={{ textAlign: 'center', padding: '20px 0 28px' }}>
        <div style={{ fontSize: 48, marginBottom: 10 }}>🎪</div>
        <div style={{ fontSize: 22, fontWeight: 700, color: '#e8e0ff', marginBottom: 4 }}>Enter the Escape Room</div>
        <div style={{ fontSize: 13, color: '#534AB7' }}>Select your room and prepare to escape</div>
      </div>
      <div style={S.joinCard}>
        {feedback && <div style={{ ...S.feedback, background: '#2a0d0d', color: '#e74c3c', borderColor: '#5a1a1a', marginBottom: 14 }}>{feedback.msg}</div>}
        <div style={{ marginBottom: 14 }}>
          <label style={S.label}>Choose Room</label>
          <select value={selectedRoomId} onChange={e => setSelectedRoomId(e.target.value)} style={S.select}>
            <option value="">-- select a room --</option>
            {rooms.map(r => <option key={r.id} value={r.id}>{r.theme}</option>)}
          </select>
        </div>
        <div style={{ marginBottom: 20 }}>
          <label style={S.label}>Difficulty</label>
          <div style={{ display: 'flex', gap: 8 }}>
            {['EASY','MEDIUM','HARD'].map(d => (
              <button key={d} onClick={() => setDifficulty(d)}
                style={{ flex: 1, padding: '9px 0', borderRadius: 6, fontWeight: 600, fontSize: 13, border: '1px solid', cursor: 'pointer',
                  background: difficulty === d ? (d==='EASY' ? '#0d2a1a' : d==='HARD' ? '#2a0d0d' : '#1a1a3a') : '#0d0d1a',
                  color: difficulty === d ? (d==='EASY' ? '#2ecc71' : d==='HARD' ? '#e74c3c' : '#8b7cf8') : '#3d3d5e',
                  borderColor: difficulty === d ? (d==='EASY' ? '#2ecc71' : d==='HARD' ? '#e74c3c' : '#8b7cf8') : '#2d2d4e' }}>
                {d}
              </button>
            ))}
          </div>
        </div>
        <button style={{ ...S.submitBtn, width: '100%', padding: '13px 0', fontSize: 16 }} onClick={onJoin}>Enter Room →</button>
      </div>
    </div>
  );
}

function EscapeScreen({ session, timeLeft, puzzles, onReplay }) {
  const mins = timeLeft != null ? Math.floor(timeLeft / 60) : 0;
  const secs = timeLeft != null ? timeLeft % 60 : 0;
  return (
    <div style={{ ...S.wrap, textAlign: 'center', padding: '40px 20px' }}>
      <div style={{ fontSize: 56, marginBottom: 16 }}>🗝️</div>
      <div style={{ fontSize: 28, fontWeight: 700, color: '#2ecc71', marginBottom: 6 }}>You Escaped!</div>
      <div style={{ fontSize: 14, color: '#534AB7', marginBottom: 28 }}>{session.room?.theme} — Mission Complete</div>
      <div style={{ display: 'flex', gap: 12, justifyContent: 'center', marginBottom: 28, flexWrap: 'wrap' }}>
        {[
          { val: `${mins}m ${String(secs).padStart(2,'0')}s`, label: 'Time Remaining', color: '#2ecc71' },
          { val: session.hintsUsed || 0,                      label: 'Hints Used',     color: '#f39c12' },
          { val: `${puzzles.filter(p=>p.state==='SOLVED').length}/${puzzles.length}`, label: 'Puzzles Solved', color: '#8b7cf8' },
        ].map((s, i) => (
          <div key={i} style={{ background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 10, padding: '14px 24px', minWidth: 100 }}>
            <div style={{ fontSize: 24, fontWeight: 700, color: s.color }}>{s.val}</div>
            <div style={{ fontSize: 11, color: '#534AB7', marginTop: 3, textTransform: 'uppercase', letterSpacing: 0.5 }}>{s.label}</div>
          </div>
        ))}
      </div>
      <button style={{ ...S.submitBtn, padding: '12px 32px', fontSize: 15 }} onClick={onReplay}>Play Again</button>
    </div>
  );
}

const S = {
  wrap:        { maxWidth: 640, margin: '0 auto' },
  topBar:      { background: '#060609', border: '1px solid #1a1a30', borderRadius: '12px 12px 0 0', padding: '12px 20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' },
  roomTitle:   { fontSize: 16, fontWeight: 700, color: '#e8e0ff' },
  diffLabel:   { fontSize: 10, color: '#534AB7', marginTop: 2, letterSpacing: 1, textTransform: 'uppercase' },
  timer:       { fontSize: 24, fontWeight: 700, fontFamily: 'monospace', transition: 'color 0.3s' },
  progTrack:   { display: 'flex', gap: 3, padding: '8px 20px', background: '#060609', borderTop: '1px solid #1a1a30' },
  progSeg:     { flex: 1, height: 3, borderRadius: 2, transition: 'background 0.4s' },
  pauseBanner: { background: '#1a1200', border: '1px solid #3d2e00', padding: '10px 20px', textAlign: 'center', color: '#f39c12', fontWeight: 600, fontSize: 13 },
  hintBox:     { background: '#120f00', border: '1px solid #3d2e00', padding: '10px 20px' },
  hintLabel:   { fontSize: 9, color: '#f39c12', fontWeight: 700, letterSpacing: 2, textTransform: 'uppercase', marginBottom: 4 },
  hintText:    { fontSize: 13, color: '#f5c842' },
  puzzleCard:  { background: '#0f0f1e', border: '1px solid #1e1e3a', borderTop: 'none', padding: '18px 20px' },
  puzzleTag:   { fontSize: 9, fontWeight: 700, color: '#534AB7', letterSpacing: 3, textTransform: 'uppercase', marginBottom: 6 },
  puzzleTitle: { fontSize: 18, fontWeight: 700, color: '#e8e0ff', marginBottom: 8, lineHeight: 1.3 },
  puzzleDesc:  { fontSize: 13, color: '#7070a0', lineHeight: 1.7, marginBottom: 14 },
  feedback:    { border: '1px solid', borderRadius: 6, padding: '9px 14px', marginBottom: 12, fontSize: 13, fontWeight: 600 },
  input:       { flex: 1, background: '#080810', border: '1px solid', borderRadius: 6, padding: '10px 14px', fontSize: 14, color: '#c9b8ff', outline: 'none', transition: 'border-color 0.2s' },
  submitBtn:   { background: '#8b7cf8', color: '#fff', border: 'none', borderRadius: 6, padding: '10px 22px', fontSize: 14, fontWeight: 700, cursor: 'pointer', whiteSpace: 'nowrap' },
  bottomBar:   { background: '#060609', border: '1px solid #1a1a30', borderTop: 'none', borderRadius: '0 0 12px 12px', padding: '12px 20px' },
  progressList:{ display: 'flex', flexDirection: 'column', gap: 6 },
  joinCard:    { background: '#0f0f1e', border: '1px solid #1e1e3a', borderRadius: 12, padding: 24 },
  label:       { fontSize: 10, color: '#534AB7', fontWeight: 700, letterSpacing: 1, textTransform: 'uppercase', marginBottom: 6, display: 'block' },
  select:      { background: '#080810', border: '1px solid #2d2d4e', borderRadius: 6, padding: '10px 13px', fontSize: 14, color: '#c9b8ff', width: '100%', outline: 'none' },
};

const SC = {
  scene:     { height: 200, background: '#040408', position: 'relative', overflow: 'hidden', borderLeft: '1px solid #1a1a30', borderRight: '1px solid #1a1a30' },
  wallL:     { position: 'absolute', left: 0, top: 0, width: 50, height: '100%', background: '#080810', borderRight: '1px solid #1a1a2e' },
  wallR:     { position: 'absolute', right: 0, top: 0, width: 50, height: '100%', background: '#080810', borderLeft: '1px solid #1a1a2e' },
  torch:     { position: 'absolute', top: 30, width: 6, height: 18, background: '#8b3a00', borderRadius: 2 },
  flame:     { position: 'absolute', top: -10, left: -5, width: 16, height: 16, background: '#ff6600', borderRadius: '50% 50% 30% 30%', animation: 'flicker 0.7s infinite alternate' },
  torchGlow: { position: 'absolute', top: -18, left: -12, width: 30, height: 30, background: 'rgba(255,100,0,0.1)', borderRadius: '50%', animation: 'flicker 0.7s infinite alternate' },
  clock:     { position: 'absolute', top: 16, left: '50%', transform: 'translateX(-50%)', width: 52, height: 52, background: '#0a0a12', border: '3px solid #2d2d4e', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', flexDirection: 'column' },
  clockFace: { width: 24, height: 24, position: 'relative' },
  hand:      { position: 'absolute', bottom: '50%', left: '50%', width: 2, borderRadius: 1, transformOrigin: 'bottom center' },
  clockDot:  { width: 4, height: 4, background: '#8b7cf8', borderRadius: '50%', position: 'absolute', top: '50%', left: '50%', transform: 'translate(-50%,-50%)' },
  clockLabel:{ fontSize: 7, color: '#534AB7', marginTop: 2 },
  puzzleOrb: { position: 'absolute', bottom: 72, width: 12, height: 12, borderRadius: '50%', transition: 'background 0.4s, box-shadow 0.4s' },
  door:      { position: 'absolute', bottom: 48, right: 72, width: 42, height: 68, background: '#0e0818', border: '2px solid #2d1f3e', borderRadius: '4px 4px 0 0' },
  doorKnob:  { position: 'absolute', top: '50%', right: 6, transform: 'translateY(-50%)', width: 8, height: 8, borderRadius: '50%', transition: 'background 0.5s, box-shadow 0.5s' },
  doorGlow:  { position: 'absolute', inset: -4, border: '2px solid #2ecc71', borderRadius: 6, opacity: 0.4 },
  floor:     { position: 'absolute', bottom: 0, width: '100%', height: 48, background: '#0c0c18', borderTop: '2px solid #1a1a2e' },
  char:      { position: 'absolute', bottom: 48 },
  charHead:  { width: 18, height: 18, background: '#f0c080', borderRadius: '50%', margin: '0 auto 1px', border: '1px solid #c89050' },
  charBody:  { width: 18, height: 22, background: '#534AB7', borderRadius: '3px 3px 0 0', margin: '0 auto' },
  charLeg:   { width: 7, height: 10, background: '#2d2060', borderRadius: '0 0 3px 3px' },
  charShadow:{ width: 28, height: 5, background: 'rgba(139,124,248,0.12)', borderRadius: '50%', margin: '2px auto 0' },
};
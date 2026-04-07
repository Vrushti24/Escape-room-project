import axios from 'axios';

const API = axios.create({ baseURL: '/api' });

// ── Rooms ──────────────────────────────────────────────────────────
export const getRooms       = ()               => API.get('/rooms');
export const getRoom        = (id)             => API.get(`/rooms/${id}`);
export const createRoom     = (data)           => API.post('/rooms', data);
export const deleteRoom     = (id)             => API.delete(`/rooms/${id}`);
export const cloneRoom      = (id, newTheme)   => API.post(`/rooms/${id}/clone`, { newTheme });

// ── Sessions ───────────────────────────────────────────────────────
export const startSession           = (roomId, difficulty) => API.post('/sessions/start', { roomId, difficulty });
export const getSession             = (id)                 => API.get(`/sessions/${id}`);
export const submitAnswer           = (id, puzzleId, answer) => API.post(`/sessions/${id}/answer`, { puzzleId, answer });
export const sendHint               = (id, hint)           => API.post(`/sessions/${id}/hint`, { hint });
export const pauseSession           = (id)                 => API.post(`/sessions/${id}/pause`);
export const resumeSession          = (id)                 => API.post(`/sessions/${id}/resume`);
export const changeDifficulty       = (id, difficulty)     => API.post(`/sessions/${id}/difficulty`, { difficulty });
export const getGMEvents            = ()                   => API.get('/sessions/gm/events');
export const getPlayerNotifications = (id)                 => API.get(`/sessions/${id}/notifications`);

// ── Devices ────────────────────────────────────────────────────────
export const getDevicesByRoom = (roomId) => API.get(`/devices/room/${roomId}`);
export const turnOnDevice     = (id)     => API.post(`/devices/${id}/on`);
export const turnOffDevice    = (id)     => API.post(`/devices/${id}/off`);
export const lockDevice       = (id)     => API.post(`/devices/${id}/lock`);
export const unlockDevice     = (id)     => API.post(`/devices/${id}/unlock`);
export const undoDevice       = ()       => API.post('/devices/undo');

// ── Analytics ──────────────────────────────────────────────────────
export const getAnalyticsDashboard = ()         => API.get('/analytics/dashboard');
export const recordAnalytics       = (sessionId) => API.post(`/analytics/record/${sessionId}`);

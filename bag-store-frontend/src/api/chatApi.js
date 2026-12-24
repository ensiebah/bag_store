import axiosClient from './axiosClient';

export function fetchChatSessions() {
  return axiosClient.get('/chat/sessions');
}

export function createChatSession(title) {
  return axiosClient.post('/chat/sessions', { title });
}

// Returns a ChatSessionResponse, which already includes its
// messages array - no separate call needed just to render a session.
export function fetchChatSession(sessionId) {
  return axiosClient.get(`/chat/sessions/${sessionId}`);
}

// Response is the AI's reply only (a single ChatMessageResponse).
// The backend saves the user's own message as a side effect but
// does not echo it back - the caller must append it locally.
export function sendChatMessage(sessionId, content) {
  return axiosClient.post(`/chat/sessions/${sessionId}/messages`, { content });
}

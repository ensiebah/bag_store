import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo.jsx';
import {
  fetchChatSessions,
  createChatSession,
  fetchChatSession,
  sendChatMessage,
} from '../api/chatApi';

export default function Chat() {
  const [sessions, setSessions] = useState([]);
  const [activeSessionId, setActiveSessionId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [loadingSessions, setLoadingSessions] = useState(true);
  const [loadingMessages, setLoadingMessages] = useState(false);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');

  const bottomRef = useRef(null);

  useEffect(() => {
    loadSessions();
  }, []);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  async function loadSessions() {
    setLoadingSessions(true);
    try {
      const res = await fetchChatSessions();
      let list = res.data;

      // No sessions yet? Start one automatically so the user lands
      // straight on an empty chat instead of an empty sidebar.
      if (list.length === 0) {
        const created = await createChatSession('گفتگوی جدید');
        list = [created.data];
      }

      setSessions(list);
      selectSession(list[0].id, list[0]);
    } catch {
      setError('اتصال به دستیار هوش مصنوعی با خطا مواجه شد.');
    } finally {
      setLoadingSessions(false);
    }
  }

  async function selectSession(sessionId, preloaded) {
    setActiveSessionId(sessionId);
    if (preloaded?.messages) {
      setMessages(preloaded.messages);
      return;
    }
    setLoadingMessages(true);
    try {
      const res = await fetchChatSession(sessionId);
      setMessages(res.data.messages);
    } catch {
      setError('دریافت گفتگو با خطا مواجه شد.');
    } finally {
      setLoadingMessages(false);
    }
  }

  async function handleNewSession() {
    try {
      const res = await createChatSession('گفتگوی جدید');
      setSessions((prev) => [res.data, ...prev]);
      setActiveSessionId(res.data.id);
      setMessages([]);
    } catch {
      setError('ساخت گفتگوی جدید با خطا مواجه شد.');
    }
  }

  async function handleSend(e) {
    e.preventDefault();
    const content = input.trim();
    if (!content || !activeSessionId) return;

    setError('');
    setInput('');

    // Show the user's message immediately - the backend only echoes
    // back the AI's reply, not the message we just sent.
    const optimisticUserMessage = {
      id: `local-${Date.now()}`,
      senderType: 'USER',
      content,
    };
    setMessages((prev) => [...prev, optimisticUserMessage]);

    setSending(true);
    try {
      const res = await sendChatMessage(activeSessionId, content);
      setMessages((prev) => [...prev, res.data]);
    } catch (err) {
      setError(
        err.response?.data?.message || 'ارسال پیام با خطا مواجه شد. دوباره تلاش کنید.'
      );
    } finally {
      setSending(false);
    }
  }

  return (
    <div className="mx-auto flex h-[calc(100vh-64px)] max-w-6xl">
      <Seo title="دستیار هوشمند" path="/chat" noindex />
      {/* لیست گفتگوها */}
      <aside className="w-56 shrink-0 border-l bg-white p-3">
        <button
          onClick={handleNewSession}
          className="mb-3 w-full rounded bg-gray-900 py-2 text-sm text-white"
        >
          + گفتگوی جدید
        </button>

        {loadingSessions ? (
          <p className="text-xs text-gray-500">در حال بارگذاری...</p>
        ) : (
          <div className="space-y-1">
            {sessions.map((s) => (
              <button
                key={s.id}
                onClick={() => selectSession(s.id)}
                className={`w-full truncate rounded px-2 py-1.5 text-right text-sm ${
                  activeSessionId === s.id
                    ? 'bg-gray-100 font-medium'
                    : 'text-gray-600 hover:bg-gray-50'
                }`}
              >
                {s.title}
              </button>
            ))}
          </div>
        )}
      </aside>

      {/* پنجره گفتگو */}
      <div className="flex flex-1 flex-col p-4">
        <p className="mb-2 text-xs text-gray-400">
          دستیار خرید کیف — می‌تواند محصولات را جستجو کند، بر اساس نیاز شما پیشنهاد بدهد و
          وضعیت سفارش‌هایتان را بررسی کند.
        </p>

        {error && (
          <p className="mb-2 rounded bg-red-50 p-2 text-sm text-red-700">{error}</p>
        )}

        <div className="flex-1 space-y-3 overflow-y-auto rounded border bg-white p-4">
          {loadingMessages ? (
            <p className="text-sm text-gray-500">در حال بارگذاری گفتگو...</p>
          ) : messages.length === 0 ? (
            <p className="text-sm text-gray-500">
              سلام! می‌پرسید دنبال چه نوع کیفی هستید تا کمکتون کنم.
            </p>
          ) : (
            messages.map((m) => (
              <div
                key={m.id}
                className={`flex ${m.senderType === 'USER' ? 'justify-start' : 'justify-end'}`}
              >
                <div
                  className={`max-w-[75%] whitespace-pre-line rounded-lg px-3 py-2 text-sm ${
                    m.senderType === 'USER'
                      ? 'bg-gray-100 text-gray-900'
                      : 'bg-gray-900 text-white'
                  }`}
                >
                  {m.content}
                </div>
              </div>
            ))
          )}
          {sending && (
            <div className="flex justify-end">
              <div className="rounded-lg bg-gray-900 px-3 py-2 text-sm text-white opacity-60">
                در حال تایپ...
              </div>
            </div>
          )}
          <div ref={bottomRef} />
        </div>

        <form onSubmit={handleSend} className="mt-3 flex gap-2">
          <input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="پیام خود را بنویسید..."
            disabled={sending || !activeSessionId}
            className="flex-1 rounded border px-3 py-2 text-sm"
          />
          <button
            type="submit"
            disabled={sending || !activeSessionId || !input.trim()}
            className="rounded bg-gray-900 px-4 py-2 text-sm text-white disabled:opacity-50"
          >
            ارسال
          </button>
        </form>

        <p className="mt-2 text-center text-xs text-gray-400">
          پیشنهادهای دستیار بر اساس محصولات واقعی فروشگاه است — برای مشاهده و خرید به{' '}
          <Link to="/" className="underline">
            صفحه محصولات
          </Link>{' '}
          بروید.
        </p>
      </div>
    </div>
  );
}

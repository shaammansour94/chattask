import React, { useMemo, useRef, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { AlertCircle, Bot, Loader2, Send, User } from 'lucide-react';
import './styles.css';

const initialMessages = [
  {
    role: 'assistant',
    content: 'Ask me something and I will send it to the configured chat model.'
  }
];

function App() {
  const [messages, setMessages] = useState(initialMessages);
  const [prompt, setPrompt] = useState('');
  const [isSending, setIsSending] = useState(false);
  const [error, setError] = useState('');
  const formRef = useRef(null);

  const history = useMemo(
    () => messages.filter((message) => message.role === 'user' || message.role === 'assistant'),
    [messages]
  );

  async function sendMessage(event) {
    event.preventDefault();
    const text = prompt.trim();
    if (!text || isSending) {
      return;
    }

    const userMessage = { role: 'user', content: text };
    setMessages((current) => [...current, userMessage]);
    setPrompt('');
    setError('');
    setIsSending(true);

    try {
      const response = await fetch('/api/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ prompt: text, history })
      });
      const body = await response.json().catch(() => ({}));
      if (!response.ok) {
        throw new Error(body.message || 'The chat request failed.');
      }
      setMessages((current) => [...current, { role: 'assistant', content: body.message }]);
    } catch (requestError) {
      const message = requestError instanceof TypeError
        ? 'The backend is not running. Start Spring Boot on port 8080, or run the Docker container.'
        : requestError.message;
      setError(message);
      setMessages((current) => [
        ...current,
        {
          role: 'assistant',
          content: message
        }
      ]);
    } finally {
      setIsSending(false);
      requestAnimationFrame(() => formRef.current?.querySelector('textarea')?.focus());
    }
  }

  return (
    <main className="app-shell">
      <section className="chat-panel" aria-label="AI chat">
        <header className="chat-header">
          <div>
            <p className="eyebrow">OpenAI-compatible chat</p>
            <h1>AI Chat</h1>
          </div>
        </header>

        <div className="message-list" aria-live="polite">
          {messages.map((message, index) => (
            <article className={`message ${message.role}`} key={`${message.role}-${index}`}>
              <div className="avatar" aria-hidden="true">
                {message.role === 'user' ? <User size={18} /> : <Bot size={18} />}
              </div>
              <p>{message.content}</p>
            </article>
          ))}
          {isSending && (
            <article className="message assistant loading">
              <div className="avatar" aria-hidden="true">
                <Loader2 size={18} />
              </div>
              <p>Thinking...</p>
            </article>
          )}
        </div>

        {error && (
          <div className="error" role="alert">
            <AlertCircle size={18} />
            <span>{error}</span>
          </div>
        )}

        <form className="composer" onSubmit={sendMessage} ref={formRef}>
          <textarea
            value={prompt}
            onChange={(event) => setPrompt(event.target.value)}
            onKeyDown={(event) => {
              if (event.key === 'Enter' && !event.shiftKey) {
                sendMessage(event);
              }
            }}
            placeholder="Type a message"
            rows={2}
            aria-label="Message"
          />
          <button type="submit" disabled={isSending || !prompt.trim()} aria-label="Send message" title="Send message">
            {isSending ? <Loader2 size={20} /> : <Send size={20} />}
          </button>
        </form>
      </section>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);

import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Bot, Copy, History, Plus, RefreshCw, Send, Trash2 } from 'lucide-react';
import { aiService } from '../api';
import { Button, Card, ErrorAlert, Input, LoadingSpinner, useToast } from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import type { AiConversationSummaryDto, AiMessageDto } from '../types';

const SUGGESTED_QUESTIONS = [
  'What are the 8 blood groups?',
  'What is the Rh factor?',
  'Who is eligible to donate blood?',
  'What should I eat before donating blood?',
  'How often can I donate blood?',
];

export function AiBloodGuidePage() {
  const { showToast } = useToast();

  const [sessions, setSessions] = useState<AiConversationSummaryDto[]>([]);
  const [conversationId, setConversationId] = useState<string | null>(null);
  const [messages, setMessages] = useState<AiMessageDto[]>([]);
  const [input, setInput] = useState('');

  const [isLoadingHistory, setIsLoadingHistory] = useState(true);
  const [isSending, setIsSending] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadConversations = useCallback(async () => {
    setIsLoadingHistory(true);
    try {
      const list = await aiService.listConversations();
      setSessions(Array.isArray(list) ? list : []);
    } catch {
      // Non-fatal if AI service history isn't reachable yet
    } finally {
      setIsLoadingHistory(false);
    }
  }, []);

  useEffect(() => {
    void loadConversations();
  }, [loadConversations]);

  const openConversation = async (id: string) => {
    setError(null);
    try {
      const detail = await aiService.getConversation(id);
      setConversationId(detail.id);
      setMessages(detail.messages || []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load conversation.');
    }
  };

  const startNewChat = () => {
    setConversationId(null);
    setMessages([]);
    setError(null);
  };

  const handleDeleteConversation = async (id: string) => {
    try {
      await aiService.deleteConversation(id);
      if (conversationId === id) startNewChat();
      await loadConversations();
      showToast('Conversation deleted.', 'info');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to delete conversation.', 'error');
    }
  };

  const sendMessage = async (text: string) => {
    const trimmed = text.trim();
    if (!trimmed || isSending) return;

    const tempUserMsg: AiMessageDto = {
      id: `user-${Date.now()}`,
      role: 'user',
      content: trimmed,
    };
    setMessages((prev) => [...prev, tempUserMsg]);
    setInput('');
    setIsSending(true);
    setError(null);

    try {
      const history = messages.slice(-6).map((m) => ({
        role: (m.role === 'user' ? 'user' : 'model') as 'user' | 'model',
        content: m.content,
      }));
      const res = await aiService.chat({
        message: trimmed,
        history,
        conversation_id: conversationId,
      });

      if (res.conversation_id) {
        setConversationId(res.conversation_id);
      }
      const botMsg: AiMessageDto = {
        id: `bot-${Date.now()}`,
        role: 'model',
        content: res.reply,
        disclaimer: res.disclaimer,
        is_emergency: res.is_emergency,
        sources: res.sources,
        suggested_followups: res.suggested_followups,
      };
      setMessages((prev) => [...prev, botMsg]);
      void loadConversations();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'AI Blood Guide request failed.');
    } finally {
      setIsSending(false);
    }
  };

  const handleRegenerate = async () => {
    if (!conversationId || isSending) return;
    setIsSending(true);
    setError(null);
    try {
      const res = await aiService.regenerate(conversationId);
      const botMsg: AiMessageDto = {
        id: `bot-regen-${Date.now()}`,
        role: 'model',
        content: res.reply,
        disclaimer: res.disclaimer,
        is_emergency: res.is_emergency,
        sources: res.sources,
        suggested_followups: res.suggested_followups,
      };
      setMessages((prev) => [...prev.slice(0, -1), botMsg]);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to regenerate response.');
    } finally {
      setIsSending(false);
    }
  };

  const handleCopy = async (content: string) => {
    try {
      await navigator.clipboard.writeText(content);
      showToast('Copied to clipboard.', 'success');
    } catch {
      showToast('Unable to copy text.', 'error');
    }
  };

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    void sendMessage(input);
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="AI Blood Guide"
        description="WHO & NBTC educational blood system assistant powered by Gemini RAG."
        breadcrumbs={[{ label: 'Dashboard', to: '/' }, { label: 'AI Blood Guide' }]}
        actions={
          <Button variant="outline" size="sm" leftIcon={<Plus className="w-4 h-4" />} onClick={startNewChat}>
            New Chat
          </Button>
        }
      />

      <div className="rounded-2xl border border-rose-200 bg-[#FFF8F9] px-4 py-3 text-xs text-rose-900">
        Educational Guide Only: AI cannot diagnose diseases, determine personal donor eligibility,
        or replace doctors. In acute medical emergencies, dial <strong>112 / 108</strong>.
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        {/* Conversation History */}
        <Card className="lg:col-span-1 space-y-3 h-fit">
          <div className="flex items-center gap-2 text-sm font-bold text-slate-900">
            <History className="w-4 h-4 text-[#D32F2F]" />
            <span>Conversations</span>
          </div>
          {isLoadingHistory ? (
            <LoadingSpinner label="Loading history..." />
          ) : sessions.length === 0 ? (
            <p className="text-xs text-slate-500">No saved conversations yet.</p>
          ) : (
            <div className="space-y-1.5 max-h-48 lg:max-h-80 overflow-y-auto">
              {sessions.map((s) => (
                <div
                  key={s.id}
                  className={`flex items-center justify-between gap-2 rounded-xl px-3 py-2 text-xs cursor-pointer ${
                    conversationId === s.id
                      ? 'bg-[#FFEBEE] text-[#D32F2F] font-semibold'
                      : 'hover:bg-slate-100 text-slate-700'
                  }`}
                >
                  <button
                    type="button"
                    onClick={() => void openConversation(s.id)}
                    className="flex-1 text-left truncate cursor-pointer"
                  >
                    {s.title || 'Blood Guide Chat'}
                  </button>
                  <button
                    type="button"
                    onClick={() => void handleDeleteConversation(s.id)}
                    aria-label="Delete conversation"
                    className="p-1 text-slate-400 hover:text-[#D32F2F] cursor-pointer"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                </div>
              ))}
            </div>
          )}
        </Card>

        {/* Chat Area */}
        <Card className="lg:col-span-3 flex flex-col min-h-[360px] sm:min-h-[440px] lg:min-h-[480px] space-y-4">
          {messages.length === 0 && (
            <div className="space-y-3">
              <div className="flex items-center gap-2 text-sm font-bold text-slate-900">
                <Bot className="w-5 h-5 text-[#D32F2F]" />
                <span>Suggested Questions</span>
              </div>
              <div className="flex flex-wrap gap-2">
                {SUGGESTED_QUESTIONS.map((q) => (
                  <Button
                    key={q}
                    variant="outline"
                    size="sm"
                    onClick={() => void sendMessage(q)}
                  >
                    {q}
                  </Button>
                ))}
              </div>
            </div>
          )}

          <div className="flex-1 space-y-3 overflow-y-auto max-h-[420px] pr-1">
            {messages.map((msg) => {
              const isUser = msg.role === 'user';
              return (
                <div
                  key={msg.id}
                  className={`flex flex-col ${isUser ? 'items-end' : 'items-start'}`}
                >
                  <div
                    className={`max-w-[92%] sm:max-w-[85%] rounded-2xl px-4 py-3 text-sm whitespace-pre-wrap ${
                      isUser
                        ? 'bg-[#D32F2F] text-white'
                        : 'bg-slate-50 border border-slate-200 text-slate-800'
                    }`}
                  >
                    {msg.content}
                    {!isUser && msg.sources && msg.sources.length > 0 && (
                      <p className="mt-2 pt-2 border-t border-slate-200 text-[11px] text-slate-500">
                        Sources: {msg.sources.join(' · ')}
                      </p>
                    )}
                  </div>

                  {!isUser && (
                    <div className="mt-1 flex flex-wrap items-center gap-2">
                      <button
                        type="button"
                        onClick={() => void handleCopy(msg.content)}
                        className="inline-flex items-center gap-1 text-[11px] text-slate-500 hover:text-slate-800 cursor-pointer"
                      >
                        <Copy className="w-3 h-3" />
                        <span>Copy</span>
                      </button>
                      {conversationId && (
                        <button
                          type="button"
                          onClick={() => void handleRegenerate()}
                          className="inline-flex items-center gap-1 text-[11px] text-[#2563EB] hover:underline cursor-pointer"
                        >
                          <RefreshCw className="w-3 h-3" />
                          <span>Regenerate</span>
                        </button>
                      )}
                    </div>
                  )}

                  {!isUser && msg.suggested_followups && msg.suggested_followups.length > 0 && (
                    <div className="mt-2 flex flex-wrap gap-1.5">
                      {msg.suggested_followups.map((f) => (
                        <button
                          key={f}
                          type="button"
                          onClick={() => void sendMessage(f)}
                          className="px-2.5 py-1 rounded-full text-xs bg-[#EFF6FF] text-[#2563EB] hover:bg-blue-100 cursor-pointer"
                        >
                          {f}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              );
            })}
            {isSending && <LoadingSpinner label="AI Blood Guide is thinking..." />}
          </div>

          {error && <ErrorAlert title="AI Blood Guide Error" message={error} />}

          <form onSubmit={handleSubmit} className="flex gap-2 pt-2 border-t border-slate-100">
            <Input
              placeholder="Ask any question about blood groups, Rh factor, or donation..."
              value={input}
              onChange={(e) => setInput(e.target.value)}
              disabled={isSending}
            />
            <Button
              type="submit"
              variant="primary"
              isLoading={isSending}
              leftIcon={<Send className="w-4 h-4" />}
            >
              Send
            </Button>
          </form>
        </Card>
      </div>
    </div>
  );
}

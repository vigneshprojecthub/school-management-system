import { useState, useRef, useEffect } from 'react'
import { useMutation } from '@tanstack/react-query'
import { aiApi } from '../services/api'
import { Sparkles, Send, User, Bot, Loader2, Lightbulb } from 'lucide-react'
import clsx from 'clsx'

const QUICK_QUESTIONS = [
  'How many students are absent today?',
  'What is the fee collection rate this month?',
  'Which class has the most fee defaulters?',
  'How many new admissions this month?',
  'Show me attendance overview for this week',
  'Which teachers are on leave today?',
]

export default function AiAssistantPage() {
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      content: "Hello! I'm your School AI Assistant. I can answer questions about attendance, fees, admissions, staff, and more. Ask me anything!",
    }
  ])
  const [input,   setInput]   = useState('')
  const bottomRef = useRef(null)

  const mutation = useMutation({
    mutationFn: question => aiApi.chat({ question }),
    onSuccess: res => {
      const answer = res.data.data?.answer || 'I could not generate a response.'
      setMessages(prev => [...prev, { role: 'assistant', content: answer }])
    },
    onError: () => {
      setMessages(prev => [...prev, {
        role: 'assistant',
        content: 'Sorry, I encountered an error. Please check your Gemini API key configuration.',
        error: true,
      }])
    },
  })

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const send = (text) => {
    const question = text || input.trim()
    if (!question) return
    setMessages(prev => [...prev, { role: 'user', content: question }])
    setInput('')
    mutation.mutate(question)
  }

  return (
    <div className="flex flex-col h-[calc(100vh-8rem)] animate-slide-up max-w-3xl mx-auto">
      {/* Header */}
      <div className="card p-4 mb-4 flex items-center gap-3">
        <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center flex-shrink-0">
          <Sparkles className="w-5 h-5 text-white" />
        </div>
        <div>
          <h2 className="font-display font-600 text-slate-900 text-base">AI Assistant</h2>
          <p className="text-xs text-slate-400">Powered by Google Gemini · Ask anything about your school</p>
        </div>
        <div className="ml-auto flex items-center gap-1.5">
          <div className="w-2 h-2 rounded-full bg-green-400 animate-pulse-slow" />
          <span className="text-xs text-slate-400">Online</span>
        </div>
      </div>

      {/* Messages */}
      <div className="flex-1 overflow-y-auto space-y-4 pb-4">
        {messages.map((msg, i) => (
          <div key={i} className={clsx('flex gap-3', msg.role === 'user' ? 'flex-row-reverse' : '')}>
            {/* Avatar */}
            <div className={clsx('w-8 h-8 rounded-xl flex items-center justify-center flex-shrink-0 mt-0.5',
              msg.role === 'user'
                ? 'bg-primary-100 text-primary-700'
                : msg.error ? 'bg-red-100 text-red-600' : 'bg-gradient-to-br from-primary-500 to-primary-700 text-white'
            )}>
              {msg.role === 'user' ? <User className="w-4 h-4" /> : <Bot className="w-4 h-4" />}
            </div>

            {/* Bubble */}
            <div className={clsx('max-w-[80%] rounded-2xl px-4 py-3 text-sm leading-relaxed',
              msg.role === 'user'
                ? 'bg-primary-600 text-white rounded-tr-sm'
                : msg.error
                  ? 'bg-red-50 text-red-700 border border-red-100 rounded-tl-sm'
                  : 'bg-white border border-slate-100 text-slate-700 rounded-tl-sm shadow-card'
            )}>
              {msg.content}
            </div>
          </div>
        ))}

        {/* Typing indicator */}
        {mutation.isPending && (
          <div className="flex gap-3">
            <div className="w-8 h-8 rounded-xl bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center flex-shrink-0">
              <Bot className="w-4 h-4 text-white" />
            </div>
            <div className="bg-white border border-slate-100 rounded-2xl rounded-tl-sm px-4 py-3 shadow-card flex items-center gap-2">
              <Loader2 className="w-4 h-4 animate-spin text-primary-500" />
              <span className="text-sm text-slate-400">Thinking...</span>
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {/* Quick questions */}
      {messages.length <= 1 && (
        <div className="mb-4">
          <p className="text-xs text-slate-400 mb-2 flex items-center gap-1.5">
            <Lightbulb className="w-3.5 h-3.5" /> Suggested questions
          </p>
          <div className="flex flex-wrap gap-2">
            {QUICK_QUESTIONS.map(q => (
              <button key={q} onClick={() => send(q)}
                className="text-xs px-3 py-1.5 bg-white border border-slate-200 rounded-xl text-slate-600
                           hover:border-primary-300 hover:text-primary-700 hover:bg-primary-50 transition-all">
                {q}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Input */}
      <div className="flex gap-3">
        <input
          className="input flex-1"
          value={input}
          onChange={e => setInput(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && !e.shiftKey && send()}
          placeholder="Ask anything about your school..."
          disabled={mutation.isPending}
        />
        <button onClick={() => send()} disabled={!input.trim() || mutation.isPending}
          className="btn-primary px-4 disabled:opacity-50">
          <Send className="w-4 h-4" />
        </button>
      </div>
    </div>
  )
}

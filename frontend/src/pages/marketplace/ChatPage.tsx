import { useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link, useParams } from 'react-router'
import { errorMessage } from '../../api/client'
import { getMessages, getMyConversations, sendMessage, type ChatMessage } from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { useAuth } from '../../auth/auth-context'
import { Alert } from '../../components/Alert'
import { UserName } from '../../components/UserName'
import { formatDateTime } from '../../format'

const REFRESH_MS = 5000

export function ChatPage() {
  const { id = '' } = useParams()
  // The key starts with a clean page when switching to another chat.
  return <Chat key={id} id={id} />
}

function Chat({ id }: { id: string }) {
  const { session } = useAuth()
  const { data: chats } = useLoad(getMyConversations)
  const chat = chats?.find((item) => String(item.id) === id)

  const [messages, setMessages] = useState<ChatMessage[]>()
  const [loadError, setLoadError] = useState('')
  const [sendError, setSendError] = useState('')
  const [busy, setBusy] = useState(false)
  const bottom = useRef<HTMLDivElement>(null)

  // Ask for new messages every few seconds while the chat is open.
  useEffect(() => {
    let open = true
    let timer: number
    let lastId = 0
    async function refresh() {
      try {
        const newer = await getMessages(id, lastId)
        if (!open) return
        lastId = newer.at(-1)?.id ?? lastId
        setMessages((old) => mergeMessages(old, newer))
        setLoadError('')
      } catch (err) {
        if (open) setLoadError(errorMessage(err))
      }
      if (open) timer = window.setTimeout(refresh, REFRESH_MS)
    }
    void refresh()
    return () => {
      open = false
      window.clearTimeout(timer)
    }
  }, [id])

  // Keep the newest message in view. The braces matter: an effect must not return scrollIntoView's result.
  const newestId = messages?.at(-1)?.id
  useEffect(() => {
    bottom.current?.scrollIntoView({ block: 'nearest' })
  }, [newestId])

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    // Keep the form element: event.currentTarget is empty after an await.
    const form = event.currentTarget
    const text = String(new FormData(form).get('message')).trim()
    if (!text) return
    setSendError('')
    setBusy(true)
    try {
      const sent = await sendMessage(id, text)
      setMessages((old) => mergeMessages(old, [sent]))
      form.reset()
    } catch (err) {
      setSendError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="max-w-2xl">
      <h1 className="text-xl font-semibold break-words">
        {chat?.listingTitle ? (
          <Link to={`/marketplace/${chat.listingId}`} className="hover:underline">
            {chat.listingTitle}
          </Link>
        ) : (
          'Conversation'
        )}
      </h1>
      {chat && (
        <p className="text-sm text-slate-500">
          Chat with <UserName id={chat.buyerId === session?.userId ? chat.sellerId : chat.buyerId} />
        </p>
      )}

      {loadError && (
        <div className="mt-3">
          <Alert kind="error">{loadError}</Alert>
        </div>
      )}
      {!messages && !loadError && <p className="mt-3 text-slate-600">Loading…</p>}
      {messages && (
        <section className="card mt-3">
          {/* role="log" makes screen readers announce new messages. */}
          <div role="log" aria-label="Messages" tabIndex={0} className="h-96 space-y-3 overflow-y-auto pr-1">
            {messages.length === 0 && <p className="text-slate-600">No messages yet. Say hello!</p>}
            {messages.map((message) => {
              const mine = message.senderId === session?.userId
              return (
                <div key={message.id} className={`flex ${mine ? 'justify-end' : 'justify-start'}`}>
                  <div className={`max-w-[80%] rounded-2xl px-4 py-2 ${mine ? 'bg-emerald-700 text-white' : 'bg-slate-100'}`}>
                    <p className="break-words whitespace-pre-line">{message.message}</p>
                    <p className={`mt-1 text-xs ${mine ? 'text-emerald-100' : 'text-slate-500'}`}>
                      <span className="sr-only">{mine ? 'You, ' : 'Them, '}</span>
                      {formatDateTime(message.sentAt)}
                    </p>
                  </div>
                </div>
              )
            })}
            <div ref={bottom} />
          </div>
          <form onSubmit={handleSubmit} className="mt-4 space-y-3">
            {sendError && <Alert kind="error">{sendError}</Alert>}
            <div className="flex gap-2">
              <input name="message" className="input" aria-label="Your message" maxLength={1000} autoComplete="off" required />
              <button className="btn-primary" disabled={busy}>
                Send
              </button>
            </div>
          </form>
        </section>
      )}
    </div>
  )
}

// Adds new messages in order and skips ones already shown (a sent message is also returned by the refresh).
function mergeMessages(old: ChatMessage[] = [], added: ChatMessage[]) {
  const known = new Set(old.map((message) => message.id))
  const fresh = added.filter((message) => !known.has(message.id))
  return fresh.length ? [...old, ...fresh].sort((a, b) => a.id - b.id) : old
}

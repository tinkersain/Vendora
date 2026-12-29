import { Link } from 'react-router'
import { getMyConversations } from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { useAuth } from '../../auth/auth-context'
import { Alert } from '../../components/Alert'
import { UserName } from '../../components/UserName'
import { formatDateTime } from '../../format'

export function ChatsPage() {
  const { session } = useAuth()
  const { data, error } = useLoad(getMyConversations)
  return (
    <>
      <h1 className="text-2xl font-semibold">Messages</h1>
      <div className="mt-4 max-w-2xl space-y-3">
        {error && <Alert kind="error">{error}</Alert>}
        {!data && !error && <p className="text-slate-600">Loading…</p>}
        {data?.length === 0 && (
          <p className="text-slate-600">No conversations yet. Open an item and choose “Message the seller”.</p>
        )}
        <ul className="space-y-3">
          {data?.map((chat) => (
            <li key={chat.id}>
              <Link
                to={`/marketplace/chats/${chat.id}`}
                className="block rounded-xl border border-slate-200 bg-white p-4 hover:border-emerald-600"
              >
                <p className="font-medium break-words">{chat.listingTitle ?? 'Deleted listing'}</p>
                <p className="mt-1 text-sm text-slate-500">
                  {chat.buyerId === session?.userId ? 'Seller: ' : 'Buyer: '}
                  <UserName id={chat.buyerId === session?.userId ? chat.sellerId : chat.buyerId} /> ·{' '}
                  {formatDateTime(chat.lastMessageAt)}
                </p>
              </Link>
            </li>
          ))}
        </ul>
      </div>
    </>
  )
}

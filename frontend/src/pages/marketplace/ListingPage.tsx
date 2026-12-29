import { useCallback, useState, type SubmitEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { errorMessage } from '../../api/client'
import {
  answerRequest,
  getListing,
  getRequestsForListing,
  sendRequest,
  startConversation,
  type Listing,
  type PurchaseRequest,
} from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { useAuth } from '../../auth/auth-context'
import { enumLabel } from '../../auth/roles'
import { Alert } from '../../components/Alert'
import { Field } from '../../components/Field'
import { StatusBadge } from '../../components/StatusBadge'
import { UserName } from '../../components/UserName'
import { formatDateTime, formatPrice } from '../../format'
import { ListingImage } from './ListingImage'

export function ListingPage() {
  const { id = '' } = useParams()
  const { session } = useAuth()
  const load = useCallback(() => getListing(id), [id])
  const { data: listing, setData: setListing, error } = useLoad(load)

  if (error) return <Alert kind="error">{error}</Alert>
  if (!listing) return <p className="text-slate-600">Loading…</p>
  const isMine = listing.sellerId === session?.userId

  return (
    <div className="grid max-w-5xl items-start gap-6 lg:grid-cols-2">
      <section className="card">
        <ListingImage url={listing.imageUrl} className="mb-4 h-64 w-full rounded-lg" />
        <div className="flex items-start justify-between gap-3">
          <h1 className="min-w-0 text-2xl font-semibold break-words">{listing.title}</h1>
          <StatusBadge status={listing.status} />
        </div>
        <p className="mt-2 text-xl font-semibold">{formatPrice(listing.price)}</p>
        <p className="mt-1 text-sm text-slate-500">
          {enumLabel(listing.category)} · {enumLabel(listing.condition)} · {listing.quantity} left
        </p>
        {listing.description && <p className="mt-4 break-words whitespace-pre-line">{listing.description}</p>}
        <p className="mt-4 text-sm text-slate-500">
          Sold by {isMine ? 'you' : <UserName id={listing.sellerId} />} · Posted {formatDateTime(listing.createdAt)}
        </p>
        {isMine && listing.status === 'AVAILABLE' && (
          <Link to={`/marketplace/${listing.id}/edit`} className="btn-secondary mt-4 inline-block">
            Edit listing
          </Link>
        )}
      </section>

      {isMine ? (
        <ReceivedRequests listingId={listing.id} onAccepted={async () => setListing(await getListing(id))} />
      ) : (
        <BuyerActions listing={listing} />
      )}
    </div>
  )
}

function BuyerActions({ listing }: { listing: Listing }) {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [sent, setSent] = useState(false)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setError('')
    setBusy(true)
    try {
      await sendRequest(listing.id, Number(form.get('quantity')), String(form.get('message')).trim())
      setSent(true)
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  async function openChat() {
    setError('')
    setBusy(true)
    try {
      const conversation = await startConversation(listing.id)
      await navigate(`/marketplace/chats/${conversation.id}`)
    } catch (err) {
      setError(errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <section className="card space-y-4">
      <h2 className="text-lg font-semibold">Interested in this item?</h2>
      {error && <Alert kind="error">{error}</Alert>}
      {sent && (
        <>
          <Alert kind="success">Your request is sent. The seller will accept or reject it.</Alert>
          <Link to="/marketplace/requests" className="link inline-block">
            See my requests
          </Link>
        </>
      )}
      {!sent && listing.status !== 'AVAILABLE' && <p className="text-slate-600">This item is no longer available.</p>}
      {!sent && listing.status === 'AVAILABLE' && (
        <form onSubmit={handleSubmit} className="space-y-4">
          <Field label="Quantity" name="quantity" type="number" min={1} max={listing.quantity} defaultValue={1} required />
          <label className="block text-sm font-medium">
            Message to the seller (optional)
            <textarea name="message" className="input mt-1 font-normal" rows={3} maxLength={1000} />
          </label>
          <button className="btn-primary w-full" disabled={busy}>
            Send purchase request
          </button>
        </form>
      )}
      <button type="button" className="btn-secondary w-full" disabled={busy} onClick={openChat}>
        Message the seller
      </button>
    </section>
  )
}

function ReceivedRequests({ listingId, onAccepted }: { listingId: number; onAccepted: () => Promise<void> }) {
  const load = useCallback(() => getRequestsForListing(listingId), [listingId])
  const { data: requests, setData: setRequests, error } = useLoad(load)
  const [saveError, setSaveError] = useState('')
  const [busy, setBusy] = useState(false)

  async function answer(request: PurchaseRequest, status: 'ACCEPTED' | 'REJECTED') {
    if (!window.confirm(`${status === 'ACCEPTED' ? 'Accept' : 'Reject'} this request?`)) return
    setSaveError('')
    setBusy(true)
    try {
      const updated = await answerRequest(request.id, status)
      setRequests((old) => old?.map((item) => (item.id === updated.id ? updated : item)))
      // Accepting lowers the quantity, so the listing must be loaded again.
      if (status === 'ACCEPTED') await onAccepted()
    } catch (err) {
      setSaveError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="card space-y-4">
      <h2 className="text-lg font-semibold">Purchase requests</h2>
      {(error || saveError) && <Alert kind="error">{error || saveError}</Alert>}
      {!requests && !error && <p className="text-slate-600">Loading…</p>}
      {requests?.length === 0 && <p className="text-slate-600">No requests yet.</p>}
      <ul className="divide-y divide-slate-100">
        {requests?.map((request) => (
          <li key={request.id} className="space-y-2 py-4 first:pt-0 last:pb-0">
            <div className="flex items-start justify-between gap-3">
              <p className="min-w-0 font-medium break-words">
                <UserName id={request.buyerId} /> wants {request.requestedQuantity}
              </p>
              <StatusBadge status={request.status} />
            </div>
            <p className="text-sm text-slate-500">{formatDateTime(request.createdAt)}</p>
            {request.message && <p className="break-words whitespace-pre-line">{request.message}</p>}
            {request.status === 'PENDING' && (
              <div className="flex gap-3">
                <button type="button" className="btn-primary" disabled={busy} onClick={() => answer(request, 'ACCEPTED')}>
                  Accept
                </button>
                <button type="button" className="btn-secondary" disabled={busy} onClick={() => answer(request, 'REJECTED')}>
                  Reject
                </button>
              </div>
            )}
          </li>
        ))}
      </ul>
    </section>
  )
}

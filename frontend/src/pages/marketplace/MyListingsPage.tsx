import { CircleCheck, Eye, Pencil, Plus, Tag, Trash2 } from 'lucide-react'
import { useCallback, useState } from 'react'
import { Link } from 'react-router'
import { errorMessage } from '../../api/client'
import { getListingsBySeller, setListingStatus, type Listing } from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { useAuth } from '../../auth/auth-context'
import { Alert } from '../../components/Alert'
import { EmptyState } from '../../components/EmptyState'
import { Loading } from '../../components/Loading'
import { StatusBadge } from '../../components/StatusBadge'
import { formatPrice } from '../../format'
import { ListingImage } from './ListingImage'

export function MyListingsPage() {
  const { session } = useAuth()
  const userId = session!.userId // this page is only reachable when logged in
  const load = useCallback(() => getListingsBySeller(userId), [userId])
  const { data, setData, error } = useLoad(load)
  const [saveError, setSaveError] = useState('')
  const [busy, setBusy] = useState(false)

  async function changeStatus(listing: Listing, status: 'SOLD' | 'REMOVED') {
    const question = status === 'SOLD' ? 'Mark this item as sold?' : 'Remove this listing?'
    if (!window.confirm(`${question} "${listing.title}" will leave the marketplace, and this cannot be undone.`)) return
    setSaveError('')
    setBusy(true)
    try {
      const updated = await setListingStatus(listing.id, status)
      setData((old) => old?.map((item) => (item.id === updated.id ? updated : item)))
    } catch (err) {
      setSaveError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <div className="flex max-w-3xl flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold">My listings</h1>
        <Link to="/marketplace/new" className="btn-primary">
          <Plus aria-hidden />
          Sell an item
        </Link>
      </div>
      <div className="mt-4 max-w-3xl space-y-4">
        {(error || saveError) && <Alert kind="error">{error || saveError}</Alert>}
        {!data && !error && <Loading />}
        {data?.length === 0 && <EmptyState icon={Tag}>You have not listed anything yet.</EmptyState>}
        <ul className="space-y-4">
          {/* The backend sends oldest first; show the newest on top. */}
          {data?.toReversed().map((listing) => (
            <li key={listing.id} className="card space-y-3">
              <div className="flex items-start justify-between gap-3">
                <ListingImage listing={listing} className="size-20 shrink-0 rounded-xl" />
                <div className="min-w-0 flex-1">
                  <h2 className="font-semibold break-words">{listing.title}</h2>
                  <p className="text-sm text-slate-500">
                    {formatPrice(listing.price)} · {listing.quantity} left
                  </p>
                </div>
                <StatusBadge status={listing.status} />
              </div>
              <div className="flex flex-wrap gap-3">
                <Link to={`/marketplace/${listing.id}`} className="btn-secondary">
                  <Eye aria-hidden />
                  View and requests
                </Link>
                {listing.status === 'AVAILABLE' && (
                  <>
                    <Link to={`/marketplace/${listing.id}/edit`} className="btn-secondary">
                      <Pencil aria-hidden />
                      Edit
                    </Link>
                    <button type="button" className="btn-secondary" disabled={busy} onClick={() => changeStatus(listing, 'SOLD')}>
                      <CircleCheck aria-hidden />
                      Mark as sold
                    </button>
                    <button
                      type="button"
                      className="btn-secondary"
                      disabled={busy}
                      onClick={() => changeStatus(listing, 'REMOVED')}
                    >
                      <Trash2 aria-hidden />
                      Remove
                    </button>
                  </>
                )}
              </div>
            </li>
          ))}
        </ul>
      </div>
    </>
  )
}

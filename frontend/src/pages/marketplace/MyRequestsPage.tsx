import { ShoppingBag, X } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router'
import { errorMessage } from '../../api/client'
import { cancelRequest, getMyRequests, type PurchaseRequest } from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { Alert } from '../../components/Alert'
import { EmptyState } from '../../components/EmptyState'
import { Loading } from '../../components/Loading'
import { StatusBadge } from '../../components/StatusBadge'
import { formatDateTime, formatPrice } from '../../format'

export function MyRequestsPage() {
  const { data, setData, error } = useLoad(getMyRequests)
  const [saveError, setSaveError] = useState('')
  const [busy, setBusy] = useState(false)

  async function cancel(request: PurchaseRequest) {
    if (!window.confirm('Cancel this request?')) return
    setSaveError('')
    setBusy(true)
    try {
      const updated = await cancelRequest(request.id)
      setData((old) => old?.map((item) => (item.id === updated.id ? updated : item)))
    } catch (err) {
      setSaveError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <h1 className="text-2xl font-bold">My requests</h1>
      <div className="mt-4 max-w-3xl space-y-4">
        {(error || saveError) && <Alert kind="error">{error || saveError}</Alert>}
        {!data && !error && <Loading />}
        {data?.length === 0 && <EmptyState icon={ShoppingBag}>You have not requested anything yet.</EmptyState>}
        <ul className="space-y-4">
          {/* The backend sends oldest first; show the newest on top. */}
          {data?.toReversed().map((request) => (
            <li key={request.id} className="card space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <h2 className="font-semibold break-words">
                    {request.listingTitle ? (
                      <Link to={`/marketplace/${request.listingId}`} className="hover:underline">
                        {request.listingTitle}
                      </Link>
                    ) : (
                      'Deleted listing'
                    )}
                  </h2>
                  <p className="text-sm text-slate-500">
                    Quantity {request.requestedQuantity}
                    {request.listingPrice !== null && ` · ${formatPrice(request.listingPrice)} each`} ·{' '}
                    {formatDateTime(request.createdAt)}
                  </p>
                </div>
                <StatusBadge status={request.status} />
              </div>
              {request.message && <p className="break-words whitespace-pre-line">{request.message}</p>}
              {request.status === 'PENDING' && (
                <button type="button" className="btn-secondary" disabled={busy} onClick={() => cancel(request)}>
                  <X aria-hidden />
                  Cancel request
                </button>
              )}
            </li>
          ))}
        </ul>
      </div>
    </>
  )
}

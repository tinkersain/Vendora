import { Check, Inbox, X } from 'lucide-react'
import { useState } from 'react'
import { errorMessage } from '../api/client'
import { useLoad } from '../api/useLoad'
import { listApplications, reviewApplication, type Application } from '../api/users'
import { Alert } from '../components/Alert'
import { EmptyState } from '../components/EmptyState'
import { Loading } from '../components/Loading'
import { FilterSelect } from '../components/FilterSelect'
import { StatusBadge } from '../components/StatusBadge'

const STATUSES = ['PENDING', 'APPROVED', 'REJECTED'] as const

export function AdminRepresentativesPage() {
  const { data, setData, error } = useLoad(listApplications)
  const [filter, setFilter] = useState<Application['approvalStatus'] | ''>('PENDING')
  const [saveError, setSaveError] = useState('')
  const [busy, setBusy] = useState(false)

  const shown = data?.filter((item) => !filter || item.approvalStatus === filter)

  async function review(application: Application, status: 'APPROVED' | 'REJECTED') {
    const action = status === 'APPROVED' ? 'Approve' : 'Reject'
    if (!window.confirm(`${action} the application from ${application.userName ?? 'this user'}?`)) return
    setSaveError('')
    setBusy(true)
    try {
      const updated = await reviewApplication(application.id, status)
      setData((old) => old?.map((item) => (item.id === updated.id ? updated : item)))
    } catch (err) {
      setSaveError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <h1 className="text-2xl font-bold">Review applications</h1>
      <p className="mt-1 text-slate-600">Approving an application makes the user a campus representative.</p>
      <div className="mt-4 max-w-48">
        <FilterSelect label="Filter by status" value={filter} options={STATUSES} onChange={setFilter} />
      </div>
      <div className="mt-4 max-w-3xl space-y-4">
        {(error || saveError) && <Alert kind="error">{error || saveError}</Alert>}
        {!data && !error && <Loading />}
        {shown?.length === 0 && <EmptyState icon={Inbox}>No applications to show.</EmptyState>}
        <ul className="space-y-4">
          {shown?.map((item) => (
            <li key={item.id} className="card space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <h2 className="font-semibold break-words">{item.userName ?? 'Deleted user'}</h2>
                  <p className="text-sm break-words text-slate-500">
                    {item.userEmail && `${item.userEmail} · `}
                    {new Date(item.createdAt).toLocaleDateString()}
                  </p>
                </div>
                <StatusBadge status={item.approvalStatus} />
              </div>
              <p className="break-words whitespace-pre-line">{item.reason ?? 'No reason given.'}</p>
              {/* A rejected application can still be approved later. */}
              {item.approvalStatus !== 'APPROVED' && (
                <div className="flex gap-3">
                  <button type="button" className="btn-primary" disabled={busy} onClick={() => review(item, 'APPROVED')}>
                    <Check aria-hidden />
                    Approve
                  </button>
                  {item.approvalStatus === 'PENDING' && (
                    <button type="button" className="btn-secondary" disabled={busy} onClick={() => review(item, 'REJECTED')}>
                      <X aria-hidden />
                      Reject
                    </button>
                  )}
                </div>
              )}
            </li>
          ))}
        </ul>
      </div>
    </>
  )
}

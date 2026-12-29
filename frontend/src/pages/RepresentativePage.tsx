import { useState, type SubmitEvent } from 'react'
import { errorMessage } from '../api/client'
import { useLoad } from '../api/useLoad'
import { applyAsRepresentative, getMyApplication, type Application } from '../api/users'
import { useAuth } from '../auth/auth-context'
import { Alert } from '../components/Alert'
import { Loading } from '../components/Loading'
import { StatusBadge } from '../components/StatusBadge'

export function RepresentativePage() {
  const { session } = useAuth()
  const isRepresentative = session?.role === 'APP_REPRESENTATIVE'
  // undefined = still loading, null = has not applied yet
  const { data: application, setData: setApplication, error } = useLoad(getMyApplication)

  return (
    <>
      <h1 className="text-2xl font-bold">Representative</h1>
      <div className="mt-4 max-w-xl space-y-6">
        {error && <Alert kind="error">{error}</Alert>}
        {application === undefined && !error && <Loading />}
        {isRepresentative && <p className="card">You are a campus representative.</p>}
        {application && <ApplicationStatus application={application} isRepresentative={isRepresentative} />}
        {application === null && !isRepresentative && <ApplyForm onApplied={setApplication} />}
      </div>
    </>
  )
}

function ApplicationStatus({ application, isRepresentative }: { application: Application; isRepresentative: boolean }) {
  const { approvalStatus, approvedAt, createdAt, reason } = application
  return (
    <section className="card space-y-3">
      <div className="flex items-center justify-between gap-3">
        <h2 className="text-lg font-semibold">Your application</h2>
        <StatusBadge status={approvalStatus} />
      </div>
      <p className="text-sm text-slate-500">
        Sent on {new Date(createdAt).toLocaleDateString()}
        {approvedAt && `, reviewed on ${new Date(approvedAt).toLocaleDateString()}`}
      </p>
      {reason && <p className="break-words whitespace-pre-line">{reason}</p>}
      {approvalStatus === 'PENDING' && <p>An administrator will review your application.</p>}
      {approvalStatus === 'REJECTED' && <p>Your application was not approved. Contact an administrator with questions.</p>}
      {/* The role is stored in the login token, so a new login is needed to pick it up. */}
      {approvalStatus === 'APPROVED' && !isRepresentative && <p>Log out and log in again to use your new role.</p>}
    </section>
  )
}

function ApplyForm({ onApplied }: { onApplied: (application: Application) => void }) {
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const reason = String(new FormData(event.currentTarget).get('reason')).trim()
    if (!reason) return setError('Please tell us why you want to apply.')
    setError('')
    setBusy(true)
    try {
      onApplied(await applyAsRepresentative(reason))
    } catch (err) {
      setError(errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card space-y-4">
      <h2 className="text-lg font-semibold">Apply to be a representative</h2>
      <p className="text-slate-600">Representatives help with scrap pickups and support users on campus.</p>
      <label className="block text-sm font-medium">
        Why do you want to be a representative? (up to 500 characters)
        <textarea name="reason" className="input mt-1 font-normal" rows={5} maxLength={500} required />
      </label>
      {error && <Alert kind="error">{error}</Alert>}
      <button className="btn-primary" disabled={busy}>
        {busy ? 'Sending…' : 'Send application'}
      </button>
    </form>
  )
}

import { useState, type SubmitEvent } from 'react'
import { errorMessage } from '../api/client'
import { useLoad } from '../api/useLoad'
import { changePassword, getProfile, updateProfile, type User } from '../api/users'
import { checkNewPassword, PASSWORD_HINT } from '../auth/password'
import { enumLabel } from '../auth/roles'
import { Alert } from '../components/Alert'
import { Loading } from '../components/Loading'
import { Field } from '../components/Field'

export function ProfilePage() {
  const { data: user, setData: setUser, error } = useLoad(getProfile)
  return (
    <>
      <h1 className="text-2xl font-bold">My profile</h1>
      <div className="mt-4 max-w-xl space-y-6">
        {error && <Alert kind="error">{error}</Alert>}
        {!user && !error && <Loading />}
        {user && (
          <>
            <AccountDetails user={user} />
            <EditProfileForm user={user} onSaved={setUser} />
            <ChangePasswordForm email={user.email} />
          </>
        )}
      </div>
    </>
  )
}

// These values cannot be edited by the user, so they are plain text.
function AccountDetails({ user }: { user: User }) {
  const rows = [
    ['Email', user.email],
    ['Registration number', user.registrationNumber ?? 'Not provided'],
    ['Role', enumLabel(user.role)],
    ['Account status', enumLabel(user.accountStatus)],
    ['Member since', new Date(user.createdAt).toLocaleDateString()],
  ]
  return (
    <dl className="card grid gap-4 sm:grid-cols-2">
      {rows.map(([label, value]) => (
        <div key={label} className="min-w-0">
          <dt className="text-sm text-slate-500">{label}</dt>
          <dd className="font-medium break-words">{value}</dd>
        </div>
      ))}
    </dl>
  )
}

function EditProfileForm({ user, onSaved }: { user: User; onSaved: (user: User) => void }) {
  const [error, setError] = useState('')
  const [saved, setSaved] = useState(false)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setError('')
    setSaved(false)
    setBusy(true)
    try {
      onSaved(await updateProfile({ fullName: String(form.get('fullName')), phone: String(form.get('phone')) }))
      setSaved(true)
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card space-y-4">
      <h2 className="text-lg font-semibold">Edit details</h2>
      <Field label="Full name" name="fullName" autoComplete="name" maxLength={150} defaultValue={user.fullName} required />
      <Field
        label="Phone number"
        name="phone"
        type="tel"
        autoComplete="tel-national"
        pattern="[0-9]{10}"
        title="Enter a 10-digit mobile number"
        hint="10 digits, without the country code"
        defaultValue={user.phone ?? ''}
        required
      />
      {error && <Alert kind="error">{error}</Alert>}
      {saved && <Alert kind="success">Your details are saved.</Alert>}
      <button className="btn-primary" disabled={busy}>
        {busy ? 'Saving…' : 'Save details'}
      </button>
    </form>
  )
}

function ChangePasswordForm({ email }: { email: string }) {
  const [error, setError] = useState('')
  const [saved, setSaved] = useState(false)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    // Keep the form element: event.currentTarget is empty after an await.
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    const newPassword = String(form.get('newPassword'))
    const problem = checkNewPassword(newPassword, String(form.get('confirmPassword')))
    setSaved(false)
    setError(problem)
    if (problem) return

    setBusy(true)
    try {
      await changePassword(String(form.get('currentPassword')), newPassword)
      formElement.reset()
      setSaved(true)
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card space-y-4">
      <h2 className="text-lg font-semibold">Change password</h2>
      {/* Hidden email so password managers know which account to update. */}
      <input type="email" autoComplete="username" value={email} readOnly hidden />
      <Field label="Current password" name="currentPassword" type="password" autoComplete="current-password" required />
      <Field label="New password" name="newPassword" type="password" autoComplete="new-password" hint={PASSWORD_HINT} required />
      <Field label="Confirm new password" name="confirmPassword" type="password" autoComplete="new-password" required />
      {error && <Alert kind="error">{error}</Alert>}
      {saved && <Alert kind="success">Your password is changed.</Alert>}
      <button className="btn-primary" disabled={busy}>
        {busy ? 'Changing…' : 'Change password'}
      </button>
    </form>
  )
}

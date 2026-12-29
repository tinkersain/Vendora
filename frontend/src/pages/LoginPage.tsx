import { useState, type SubmitEvent } from 'react'
import { Link, useLocation } from 'react-router'
import { errorMessage } from '../api/client'
import { useAuth } from '../auth/auth-context'
import { Alert } from '../components/Alert'
import { Field } from '../components/Field'

export function LoginPage() {
  const { login } = useAuth()
  // The registration page sends the new email here so it can be pre-filled.
  const registeredEmail = (useLocation().state as { registeredEmail?: string } | null)?.registeredEmail
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setError('')
    setBusy(true)
    try {
      // After a successful login, the GuestOnly guard redirects the user.
      await login(String(form.get('email')), String(form.get('password')))
    } catch (err) {
      setError(errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h1 className="text-xl font-semibold">Log in</h1>
      {registeredEmail && !error && <Alert kind="success">Account created. You can log in now.</Alert>}
      {error && <Alert kind="error">{error}</Alert>}
      <Field label="Email" name="email" type="email" autoComplete="email" defaultValue={registeredEmail} required />
      <Field label="Password" name="password" type="password" autoComplete="current-password" required />
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Logging in…' : 'Log in'}
      </button>
      <p className="text-center text-sm">
        New to Vendora?{' '}
        <Link to="/register" className="link">
          Create an account
        </Link>
      </p>
    </form>
  )
}

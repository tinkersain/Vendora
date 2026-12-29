import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { register } from '../api/auth'
import { errorMessage } from '../api/client'
import { Alert } from '../components/Alert'
import { Field } from '../components/Field'

// Same password rule as the backend, so mistakes show up before sending.
const PASSWORD_RULE = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,50}$/
const PASSWORD_HINT = '8 to 50 characters with an uppercase letter, a lowercase letter, a number and one of @#$%^&+=!'

export function RegisterPage() {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const value = (name: string) => String(form.get(name))

    if (!PASSWORD_RULE.test(value('password'))) return setError(`Password must have ${PASSWORD_HINT}.`)
    if (value('password') !== value('confirmPassword')) return setError('The two passwords do not match.')

    setError('')
    setBusy(true)
    try {
      await register({
        fullName: value('fullName'),
        email: value('email'),
        phone: value('phone'),
        registrationNumber: value('registrationNumber'),
        password: value('password'),
      })
      navigate('/login', { state: { registeredEmail: value('email') } })
    } catch (err) {
      setError(errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h1 className="text-xl font-semibold">Create an account</h1>
      <Field label="Full name" name="fullName" autoComplete="name" required />
      <Field label="Email" name="email" type="email" autoComplete="email" required />
      <Field
        label="Phone number"
        name="phone"
        type="tel"
        autoComplete="tel-national"
        pattern="[0-9]{10}"
        title="Enter a 10-digit mobile number"
        hint="10 digits, without the country code"
        required
      />
      <Field label="Registration number (optional)" name="registrationNumber" />
      <Field label="Password" name="password" type="password" autoComplete="new-password" hint={PASSWORD_HINT} required />
      <Field label="Confirm password" name="confirmPassword" type="password" autoComplete="new-password" required />
      {error && <Alert kind="error">{error}</Alert>}
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Creating account…' : 'Create account'}
      </button>
      <p className="text-center text-sm">
        Already have an account?{' '}
        <Link to="/login" className="link">
          Log in
        </Link>
      </p>
    </form>
  )
}

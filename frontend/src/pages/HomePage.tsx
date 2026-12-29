import { Link } from 'react-router'
import { useAuth } from '../auth/auth-context'
import { navItemsFor } from '../navigation'

export function HomePage() {
  const { session } = useAuth()
  if (!session) return null
  return (
    <>
      <h1 className="text-2xl font-semibold">Welcome to Vendora</h1>
      <p className="mt-1 text-slate-600">Choose where you want to go.</p>
      <ul className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        {navItemsFor(session.role).map((item) => (
          <li key={item.path}>
            <Link
              to={item.path}
              className="block rounded-xl border border-slate-200 bg-white p-4 font-medium hover:border-emerald-600"
            >
              {item.label}
            </Link>
          </li>
        ))}
      </ul>
    </>
  )
}

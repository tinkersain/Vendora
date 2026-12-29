import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/auth-context'
import { enumLabel } from '../auth/roles'
import { navItemsFor } from '../navigation'

const linkClass = ({ isActive }: { isActive: boolean }) =>
  `block rounded-lg px-3 py-2 text-sm font-medium ${
    isActive ? 'bg-emerald-50 text-emerald-800' : 'text-slate-600 hover:bg-slate-100'
  }`

// Navbar on top, sidebar on the left, and the current page in <Outlet />.
export function AppLayout() {
  const { session, logout } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  if (!session) return null

  const closeMenu = () => setMenuOpen(false)

  return (
    <div className="flex min-h-screen flex-col">
      <header className="flex items-center gap-3 border-b border-slate-200 bg-white px-4 py-3">
        <button
          type="button"
          className="cursor-pointer rounded-lg border border-slate-300 px-3 py-1.5 text-sm md:hidden"
          aria-expanded={menuOpen}
          aria-controls="sidebar"
          onClick={() => setMenuOpen(!menuOpen)}
        >
          Menu
        </button>
        <Link to="/" className="text-xl font-bold text-emerald-700">
          Vendora
        </Link>
        <div className="ml-auto flex min-w-0 items-center gap-3">
          <div className="min-w-0 text-right text-sm leading-tight">
            <p className="truncate font-medium">{session.email}</p>
            <p className="text-slate-500">{enumLabel(session.role)}</p>
          </div>
          <button
            type="button"
            className="shrink-0 cursor-pointer rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-100"
            onClick={logout}
          >
            Log out
          </button>
        </div>
      </header>

      <div className="flex flex-1 flex-col md:flex-row">
        {/* On phones the sidebar stays hidden until Menu is pressed. */}
        <nav
          id="sidebar"
          aria-label="Main"
          className={`${menuOpen ? 'block' : 'hidden'} shrink-0 space-y-1 border-b border-slate-200 bg-white p-3 md:block md:w-60 md:border-r md:border-b-0`}
        >
          <NavLink to="/" end className={linkClass} onClick={closeMenu}>
            Home
          </NavLink>
          {navItemsFor(session.role).map((item) => (
            <NavLink key={item.path} to={item.path} className={linkClass} onClick={closeMenu}>
              {item.label}
            </NavLink>
          ))}
        </nav>
        <main className="min-w-0 flex-1 p-4 sm:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}

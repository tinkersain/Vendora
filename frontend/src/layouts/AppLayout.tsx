import { House, LogOut, Menu } from 'lucide-react'
import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/auth-context'
import { enumLabel } from '../auth/roles'
import { Logo } from '../components/Logo'
import { navItemsFor } from '../navigation'

const linkClass = ({ isActive }: { isActive: boolean }) =>
  `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-semibold ${
    isActive ? 'bg-brand-100 text-brand-700' : 'text-slate-600 hover:bg-brand-50 hover:text-brand-700'
  }`

// Navbar on top, sidebar on the left, and the current page in <Outlet />.
export function AppLayout() {
  const { session, logout } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  if (!session) return null

  const closeMenu = () => setMenuOpen(false)

  return (
    <div className="flex min-h-screen flex-col">
      <header className="sticky top-0 z-10 flex items-center gap-3 border-b border-brand-100 bg-white px-4 py-3 shadow-sm">
        <button
          type="button"
          className="cursor-pointer rounded-lg p-1.5 hover:bg-brand-50 md:hidden"
          aria-label="Menu"
          aria-expanded={menuOpen}
          aria-controls="sidebar"
          onClick={() => setMenuOpen(!menuOpen)}
        >
          <Menu aria-hidden className="size-6" />
        </button>
        <Link to="/" aria-label="Vendora home" className="shrink-0">
          <Logo />
        </Link>
        <div className="ml-auto flex min-w-0 items-center gap-3">
          <div className="hidden min-w-0 text-right text-sm leading-tight sm:block">
            <p className="truncate font-medium">{session.email}</p>
            <p className="text-slate-500">{enumLabel(session.role)}</p>
          </div>
          <span
            aria-hidden
            className="grid size-9 shrink-0 place-items-center rounded-full bg-brand-600 font-bold text-white uppercase"
          >
            {session.email[0]}
          </span>
          <button type="button" className="btn-secondary shrink-0 text-sm" onClick={logout}>
            <LogOut aria-hidden />
            Log out
          </button>
        </div>
      </header>

      <div className="flex flex-1 flex-col md:flex-row">
        {/* On phones the sidebar stays hidden until Menu is pressed. */}
        <nav
          id="sidebar"
          aria-label="Main"
          className={`${menuOpen ? 'block' : 'hidden'} shrink-0 space-y-1 border-b border-brand-100 bg-white p-3 md:block md:w-60 md:border-r md:border-b-0`}
        >
          <NavLink to="/" end className={linkClass} onClick={closeMenu}>
            <House aria-hidden className="size-5" />
            Home
          </NavLink>
          {navItemsFor(session.role).map((item) => (
            <NavLink key={item.path} to={item.path} className={linkClass} onClick={closeMenu}>
              <item.icon aria-hidden className="size-5" />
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

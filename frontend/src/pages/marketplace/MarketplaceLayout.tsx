import { NavLink, Outlet } from 'react-router'

const TABS = [
  { to: '/marketplace', label: 'Browse', end: true },
  { to: '/marketplace/mine', label: 'My listings' },
  { to: '/marketplace/requests', label: 'My requests' },
  { to: '/marketplace/chats', label: 'Messages' },
]

// Tabs shared by all marketplace pages; the current page appears in <Outlet />.
export function MarketplaceLayout() {
  return (
    <>
      <nav aria-label="Marketplace" className="mb-5 flex flex-wrap gap-x-5 gap-y-1 border-b border-slate-200">
        {TABS.map(({ label, ...link }) => (
          <NavLink
            key={link.to}
            {...link}
            className={({ isActive }) =>
              `-mb-px border-b-2 py-2 text-sm font-medium ${
                isActive ? 'border-emerald-700 text-emerald-800' : 'border-transparent text-slate-600 hover:text-slate-900'
              }`
            }
          >
            {label}
          </NavLink>
        ))}
      </nav>
      <Outlet />
    </>
  )
}

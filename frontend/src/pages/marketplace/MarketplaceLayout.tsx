import { ShoppingBag, Store, Tag } from 'lucide-react'
import { NavLink, Outlet } from 'react-router'

const TABS = [
  { to: '/marketplace', label: 'Browse', icon: Store, end: true },
  { to: '/marketplace/mine', label: 'My listings', icon: Tag },
  { to: '/marketplace/requests', label: 'My requests', icon: ShoppingBag },
]

// Tabs shared by all marketplace pages; the current page appears in <Outlet />.
export function MarketplaceLayout() {
  return (
    <>
      <nav aria-label="Marketplace" className="mb-5 flex flex-wrap gap-x-5 gap-y-1 border-b border-slate-200">
        {TABS.map(({ label, icon: Icon, ...link }) => (
          <NavLink
            key={link.to}
            {...link}
            className={({ isActive }) =>
              `-mb-px flex items-center gap-1.5 border-b-2 py-2 text-sm font-semibold ${
                isActive ? 'border-brand-500 text-brand-600' : 'border-transparent text-slate-600 hover:text-slate-900'
              }`
            }
          >
            <Icon aria-hidden className="size-4" />
            {label}
          </NavLink>
        ))}
      </nav>
      <Outlet />
    </>
  )
}

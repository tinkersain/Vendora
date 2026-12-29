import { STUDENT_ROLES, type Role } from './auth/roles'

export interface NavItem {
  path: string
  label: string
  // Leave roles out when every logged-in user may open the page.
  roles?: Role[]
}

// One list drives both the sidebar links and the route guards.
export const NAV_ITEMS: NavItem[] = [
  { path: '/marketplace', label: 'Marketplace' },
  { path: '/scrap', label: 'Scrap pickup' },
  { path: '/helpdesk', label: 'Helpdesk' },
  { path: '/payments', label: 'Payments' },
  { path: '/profile', label: 'My profile' },
  { path: '/representative', label: 'Representative', roles: [...STUDENT_ROLES, 'APP_REPRESENTATIVE'] },
  { path: '/staff/pickups', label: 'Assigned pickups', roles: ['COLLECTION_STAFF', 'ADMIN'] },
  { path: '/staff/tickets', label: 'Ticket queue', roles: ['MAINTENANCE_STAFF', 'ADMIN'] },
  { path: '/admin/users', label: 'Manage users', roles: ['ADMIN'] },
  { path: '/admin/representatives', label: 'Review applications', roles: ['ADMIN'] },
]

export function navItemsFor(role: Role) {
  return NAV_ITEMS.filter((item) => !item.roles || item.roles.includes(role))
}

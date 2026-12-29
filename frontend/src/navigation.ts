import {
  BadgeCheck,
  CircleUser,
  ClipboardList,
  CreditCard,
  LifeBuoy,
  Megaphone,
  Recycle,
  ShoppingBag,
  Truck,
  Users,
  type LucideIcon,
} from 'lucide-react'
import { STUDENT_ROLES, type Role } from './auth/roles'

export interface NavItem {
  path: string
  label: string
  description: string
  icon: LucideIcon
  // Colours of the icon tile
  color: string
  // Leave roles out when every logged-in user may open the page.
  roles?: Role[]
}

// One list drives the sidebar links, the home page cards and the route guards.
export const NAV_ITEMS: NavItem[] = [
  {
    path: '/marketplace',
    label: 'Marketplace',
    description: 'Buy and sell things on campus',
    icon: ShoppingBag,
    color: 'bg-orange-100 text-orange-700',
  },
  {
    path: '/scrap',
    label: 'Scrap pickup',
    description: 'Get old items collected and recycled',
    icon: Recycle,
    color: 'bg-emerald-100 text-emerald-700',
  },
  {
    path: '/helpdesk',
    label: 'Helpdesk',
    description: 'Report a problem and follow the fix',
    icon: LifeBuoy,
    color: 'bg-sky-100 text-sky-700',
  },
  {
    path: '/payments',
    label: 'Payments',
    description: 'See what you paid and received',
    icon: CreditCard,
    color: 'bg-violet-100 text-violet-700',
  },
  {
    path: '/profile',
    label: 'My profile',
    description: 'Edit your details and password',
    icon: CircleUser,
    color: 'bg-rose-100 text-rose-700',
  },
  {
    path: '/representative',
    label: 'Representative',
    description: 'Help run Vendora on your campus',
    icon: Megaphone,
    color: 'bg-amber-100 text-amber-700',
    roles: [...STUDENT_ROLES, 'APP_REPRESENTATIVE'],
  },
  {
    path: '/staff/pickups',
    label: 'Assigned pickups',
    description: 'Scrap pickups waiting for you',
    icon: Truck,
    color: 'bg-teal-100 text-teal-700',
    roles: ['COLLECTION_STAFF', 'ADMIN'],
  },
  {
    path: '/staff/tickets',
    label: 'Ticket queue',
    description: 'Helpdesk tickets to work on',
    icon: ClipboardList,
    color: 'bg-indigo-100 text-indigo-700',
    roles: ['MAINTENANCE_STAFF', 'ADMIN'],
  },
  {
    path: '/admin/users',
    label: 'Manage users',
    description: 'Change roles and account status',
    icon: Users,
    color: 'bg-fuchsia-100 text-fuchsia-700',
    roles: ['ADMIN'],
  },
  {
    path: '/admin/representatives',
    label: 'Review applications',
    description: 'Approve new representatives',
    icon: BadgeCheck,
    color: 'bg-lime-100 text-lime-700',
    roles: ['ADMIN'],
  },
]

export function navItemsFor(role: Role) {
  return NAV_ITEMS.filter((item) => !item.roles || item.roles.includes(role))
}

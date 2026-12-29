import type { ReactNode } from 'react'
import { Route, Routes } from 'react-router'
import { GuestOnly, RequireAuth, RequireRole } from './auth/guards'
import { AppLayout } from './layouts/AppLayout'
import { AuthLayout } from './layouts/AuthLayout'
import { NAV_ITEMS } from './navigation'
import { AdminRepresentativesPage } from './pages/AdminRepresentativesPage'
import { AdminUsersPage } from './pages/AdminUsersPage'
import { HomePage } from './pages/HomePage'
import { LoginPage } from './pages/LoginPage'
import { MessagePage } from './pages/MessagePage'
import { ProfilePage } from './pages/ProfilePage'
import { RegisterPage } from './pages/RegisterPage'
import { RepresentativePage } from './pages/RepresentativePage'

// Finished pages by path. Paths missing here show "coming soon" until their module is built.
const PAGES: Record<string, ReactNode> = {
  '/profile': <ProfilePage />,
  '/representative': <RepresentativePage />,
  '/admin/users': <AdminUsersPage />,
  '/admin/representatives': <AdminRepresentativesPage />,
}

export function App() {
  return (
    <Routes>
      <Route element={<GuestOnly />}>
        <Route element={<AuthLayout />}>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
        </Route>
      </Route>

      <Route element={<RequireAuth />}>
        <Route element={<AppLayout />}>
          <Route index element={<HomePage />} />
          {NAV_ITEMS.map(({ path, label, roles }) => {
            const page = PAGES[path] ?? <MessagePage title={label} text="This page is coming soon." />
            return roles ? (
              <Route key={path} element={<RequireRole roles={roles} />}>
                <Route path={path} element={page} />
              </Route>
            ) : (
              <Route key={path} path={path} element={page} />
            )
          })}
          <Route
            path="/forbidden"
            element={<MessagePage title="No access" text="Your account is not allowed to open this page." />}
          />
          <Route path="*" element={<MessagePage title="Page not found" text="This page does not exist." />} />
        </Route>
      </Route>
    </Routes>
  )
}

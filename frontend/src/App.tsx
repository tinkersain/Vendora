import { Route, Routes } from 'react-router'
import { GuestOnly, RequireAuth, RequireRole } from './auth/guards'
import { AppLayout } from './layouts/AppLayout'
import { AuthLayout } from './layouts/AuthLayout'
import { NAV_ITEMS } from './navigation'
import { HomePage } from './pages/HomePage'
import { LoginPage } from './pages/LoginPage'
import { MessagePage } from './pages/MessagePage'
import { RegisterPage } from './pages/RegisterPage'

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
          {/* Placeholder pages; each later module replaces its own. */}
          {NAV_ITEMS.map(({ path, label, roles }) => {
            const page = <MessagePage title={label} text="This page is coming soon." />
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

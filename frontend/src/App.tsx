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
import { BrowsePage } from './pages/marketplace/BrowsePage'
import { ChatPage } from './pages/marketplace/ChatPage'
import { ChatsPage } from './pages/marketplace/ChatsPage'
import { EditListingPage, NewListingPage } from './pages/marketplace/ListingFormPage'
import { ListingPage } from './pages/marketplace/ListingPage'
import { MarketplaceLayout } from './pages/marketplace/MarketplaceLayout'
import { MyListingsPage } from './pages/marketplace/MyListingsPage'
import { MyRequestsPage } from './pages/marketplace/MyRequestsPage'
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
          {/* The marketplace has several pages, so it gets its own routes. */}
          <Route path="/marketplace" element={<MarketplaceLayout />}>
            <Route index element={<BrowsePage />} />
            <Route path="new" element={<NewListingPage />} />
            <Route path="mine" element={<MyListingsPage />} />
            <Route path="requests" element={<MyRequestsPage />} />
            <Route path="chats" element={<ChatsPage />} />
            <Route path="chats/:id" element={<ChatPage />} />
            <Route path=":id" element={<ListingPage />} />
            <Route path=":id/edit" element={<EditListingPage />} />
          </Route>
          {NAV_ITEMS.filter((item) => item.path !== '/marketplace').map(({ path, label, roles }) => {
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

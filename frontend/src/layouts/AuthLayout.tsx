import { Outlet } from 'react-router'

// Centered card used by the login and registration pages.
export function AuthLayout() {
  return (
    <main className="grid min-h-screen place-items-center p-4">
      <div className="w-full max-w-md">
        <p className="mb-6 text-center text-3xl font-bold text-emerald-700">Vendora</p>
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
          <Outlet />
        </div>
      </div>
    </main>
  )
}

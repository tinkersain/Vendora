import { LifeBuoy, Recycle, ShoppingBag } from 'lucide-react'
import { Outlet } from 'react-router'
import stall from '../assets/campus-stall.svg'
import { Logo } from '../components/Logo'

const FEATURES = [
  { icon: ShoppingBag, text: 'Buy and sell with people on your campus' },
  { icon: Recycle, text: 'Book a scrap pickup from your room' },
  { icon: LifeBuoy, text: 'Report a problem and follow the fix' },
]

// Login and registration: the form on the right, a welcome panel on the left (large screens only).
export function AuthLayout() {
  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <aside className="hidden flex-col justify-center gap-8 bg-linear-to-br from-brand-500 to-[#ffa64d] p-12 text-brand-900 lg:flex">
        <p className="max-w-md text-4xl leading-tight font-bold">Your campus, all in one place.</p>
        <img src={stall} alt="" className="w-full max-w-md rounded-3xl bg-brand-100" />
        <ul className="space-y-4">
          {FEATURES.map(({ icon: Icon, text }) => (
            <li key={text} className="flex items-center gap-3 font-medium">
              <span className="rounded-xl bg-white/50 p-2">
                <Icon aria-hidden className="size-5" />
              </span>
              {text}
            </li>
          ))}
        </ul>
      </aside>
      <main className="grid place-items-center p-4">
        <div className="w-full max-w-md">
          <p className="mb-6 text-center">
            <Logo />
          </p>
          <div className="rounded-3xl border border-brand-100 bg-white p-6 shadow-lg shadow-brand-100 sm:p-8">
            <Outlet />
          </div>
        </div>
      </main>
    </div>
  )
}

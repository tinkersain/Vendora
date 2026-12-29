import { ArrowRight, ShoppingBag } from 'lucide-react'
import { Link } from 'react-router'
import stall from '../assets/campus-stall.svg'
import { useAuth } from '../auth/auth-context'
import { navItemsFor } from '../navigation'

export function HomePage() {
  const { session } = useAuth()
  if (!session) return null
  return (
    <>
      <section className="flex items-center gap-6 overflow-hidden rounded-3xl bg-linear-to-r from-brand-500 to-[#ffa64d] p-6 text-brand-900 sm:px-10">
        <div className="flex-1">
          <h1 className="text-3xl font-bold sm:text-4xl">Welcome to Vendora</h1>
          <p className="mt-2 max-w-md">Trade, recycle and get things fixed, without leaving campus.</p>
          <Link
            to="/marketplace"
            className="mt-5 inline-flex items-center gap-2 rounded-xl bg-white px-4 py-2 font-semibold text-brand-700 hover:bg-brand-50 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-900"
          >
            <ShoppingBag aria-hidden className="size-4" />
            Explore the marketplace
          </Link>
        </div>
        <img src={stall} alt="" className="hidden w-72 shrink-0 rounded-2xl bg-brand-100 md:block" />
      </section>

      <h2 className="mt-8 text-xl font-bold">What do you need today?</h2>
      <ul className="mt-4 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {navItemsFor(session.role).map(({ path, label, description, icon: Icon, color }) => (
          <li key={path}>
            <Link
              to={path}
              className="group card flex h-full items-center gap-4 transition hover:-translate-y-0.5 hover:border-brand-500 hover:shadow-md motion-reduce:transform-none"
            >
              <span className={`rounded-2xl p-3 ${color}`}>
                <Icon aria-hidden className="size-6" />
              </span>
              <span className="min-w-0 flex-1">
                <span className="block font-semibold">{label}</span>
                <span className="block text-sm text-slate-500">{description}</span>
              </span>
              <ArrowRight aria-hidden className="size-5 shrink-0 text-slate-300 group-hover:text-brand-500" />
            </Link>
          </li>
        ))}
      </ul>
    </>
  )
}

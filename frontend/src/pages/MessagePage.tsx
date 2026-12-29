import type { LucideIcon } from 'lucide-react'
import { Link } from 'react-router'

// Simple page for "coming soon", "no access" and "not found".
export function MessagePage({ icon: Icon, title, text }: { icon: LucideIcon; title: string; text: string }) {
  return (
    <section className="flex flex-col items-center px-4 py-16 text-center">
      <span className="rounded-3xl bg-brand-100 p-6 text-brand-600">
        <Icon aria-hidden className="size-12" />
      </span>
      <h1 className="mt-6 text-2xl font-bold">{title}</h1>
      <p className="mt-2 text-slate-600">{text}</p>
      <Link to="/" className="btn-primary mt-6">
        Back to home
      </Link>
    </section>
  )
}

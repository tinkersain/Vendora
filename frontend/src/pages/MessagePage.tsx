import { Link } from 'react-router'

// Simple page for "coming soon", "no access" and "not found".
export function MessagePage({ title, text }: { title: string; text: string }) {
  return (
    <section className="p-4">
      <h1 className="text-2xl font-semibold">{title}</h1>
      <p className="mt-2 text-slate-600">{text}</p>
      <Link to="/" className="link mt-4 inline-block">
        Back to home
      </Link>
    </section>
  )
}

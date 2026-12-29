import type { LucideIcon } from 'lucide-react'

// Friendly placeholder for a list that has nothing to show.
export function EmptyState({ icon: Icon, children }: { icon: LucideIcon; children: string }) {
  return (
    <div className="flex flex-col items-center gap-3 rounded-2xl border border-dashed border-brand-200 bg-white px-4 py-10 text-center text-slate-600">
      <span className="rounded-full bg-brand-50 p-4 text-brand-500">
        <Icon aria-hidden className="size-8" />
      </span>
      <p>{children}</p>
    </div>
  )
}

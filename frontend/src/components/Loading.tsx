import { LoaderCircle } from 'lucide-react'

export function Loading() {
  return (
    <p className="flex items-center gap-2 text-slate-600">
      <LoaderCircle aria-hidden className="size-5 animate-spin text-brand-500 motion-reduce:animate-none" />
      Loading…
    </p>
  )
}

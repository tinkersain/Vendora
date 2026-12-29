// The Vendora mark with its name. The mark is the same picture as the browser tab icon.
export function Logo() {
  return (
    <span className="inline-flex items-center gap-2 text-xl font-bold tracking-tight text-slate-900">
      <img src="/favicon.svg" alt="" className="size-8" />
      Vendora
    </span>
  )
}

// Shows an error or success message. role="alert" makes screen readers announce it.
export function Alert({ kind, children }: { kind: 'error' | 'success'; children: string }) {
  const colors =
    kind === 'error'
      ? 'border-red-200 bg-red-50 text-red-800'
      : 'border-emerald-200 bg-emerald-50 text-emerald-800'
  return (
    <p role="alert" className={`rounded-lg border px-3 py-2 text-sm ${colors}`}>
      {children}
    </p>
  )
}

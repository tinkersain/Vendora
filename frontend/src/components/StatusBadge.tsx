import { enumLabel } from '../auth/roles'

const COLORS: Record<string, string> = {
  ACTIVE: 'bg-emerald-100 text-emerald-800',
  AVAILABLE: 'bg-emerald-100 text-emerald-800',
  ACCEPTED: 'bg-emerald-100 text-emerald-800',
  APPROVED: 'bg-emerald-100 text-emerald-800',
  RESERVED: 'bg-amber-100 text-amber-800',
  PENDING: 'bg-amber-100 text-amber-800',
  REJECTED: 'bg-red-100 text-red-800',
  SUSPENDED: 'bg-red-100 text-red-800',
}

// Small coloured label for a status such as PENDING.
export function StatusBadge({ status }: { status: string }) {
  return (
    <span className={`shrink-0 rounded-full px-2.5 py-0.5 text-xs font-semibold ${COLORS[status] ?? 'bg-slate-200 text-slate-700'}`}>
      {enumLabel(status)}
    </span>
  )
}

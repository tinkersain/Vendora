import { ChevronLeft, ChevronRight } from 'lucide-react'
import type { Page } from '../api/users'

interface PaginationProps {
  page: Page<unknown>['page']
  itemName: string
  onChange: (page: number) => void
}

// Previous/Next buttons. Hidden when everything fits on one page.
export function Pagination({ page, itemName, onChange }: PaginationProps) {
  const { number, totalPages, totalElements } = page
  if (totalPages <= 1) return null
  return (
    <nav aria-label="Pages" className="flex items-center gap-3 text-sm">
      <button type="button" className="btn-secondary" disabled={number === 0} onClick={() => onChange(number - 1)}>
        <ChevronLeft aria-hidden />
        Previous
      </button>
      <span>
        Page {number + 1} of {totalPages} ({totalElements} {itemName})
      </span>
      <button
        type="button"
        className="btn-secondary"
        disabled={number + 1 >= totalPages}
        onClick={() => onChange(number + 1)}
      >
        Next
        <ChevronRight aria-hidden />
      </button>
    </nav>
  )
}

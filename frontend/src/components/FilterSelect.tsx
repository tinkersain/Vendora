import { enumLabel } from '../auth/roles'

interface FilterSelectProps<T extends string> {
  label: string
  value: T | ''
  options: readonly T[]
  onChange: (value: T | '') => void
}

// A dropdown for filtering a list. The empty value means "All".
export function FilterSelect<T extends string>({ label, value, options, onChange }: FilterSelectProps<T>) {
  return (
    <label className="text-sm font-medium">
      {label}
      <select className="input mt-1" value={value} onChange={(event) => onChange(event.target.value as T | '')}>
        <option value="">All</option>
        {options.map((option) => (
          <option key={option} value={option}>
            {enumLabel(option)}
          </option>
        ))}
      </select>
    </label>
  )
}

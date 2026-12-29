import { useCallback, useState } from 'react'
import { errorMessage } from '../api/client'
import { useLoad } from '../api/useLoad'
import { ACCOUNT_STATUSES, listUsers, setUserRole, setUserStatus, type AccountStatus, type User } from '../api/users'
import { useAuth } from '../auth/auth-context'
import { enumLabel, ROLES, type Role } from '../auth/roles'
import { Alert } from '../components/Alert'
import { FilterSelect } from '../components/FilterSelect'

export function AdminUsersPage() {
  const { session } = useAuth()
  const [role, setRole] = useState<Role | ''>('')
  const [status, setStatus] = useState<AccountStatus | ''>('')
  const [page, setPage] = useState(0)
  const [saveError, setSaveError] = useState('')
  const [savingId, setSavingId] = useState<number | null>(null)

  // Changing a filter or the page creates a new function, which reloads the list.
  const load = useCallback(() => listUsers(role, status, page), [role, status, page])
  const { data, setData, error } = useLoad(load)

  // Asks first, saves, then replaces that one user in the list.
  async function change(user: User, newValue: string, save: () => Promise<User>) {
    if (!window.confirm(`Change ${user.fullName} (${user.email}) to ${enumLabel(newValue)}?`)) return
    setSaveError('')
    setSavingId(user.id)
    try {
      const updated = await save()
      setData((old) => old && { ...old, content: old.content.map((item) => (item.id === updated.id ? updated : item)) })
    } catch (err) {
      setSaveError(errorMessage(err))
    } finally {
      setSavingId(null)
    }
  }

  return (
    <>
      <h1 className="text-2xl font-semibold">Manage users</h1>
      <p className="mt-1 text-slate-600">Role and status changes apply the next time the user logs in.</p>

      <div className="mt-4 grid max-w-md grid-cols-2 gap-3">
        <FilterSelect
          label="Filter by role"
          value={role}
          options={ROLES}
          onChange={(value) => {
            setRole(value)
            setPage(0)
          }}
        />
        <FilterSelect
          label="Filter by status"
          value={status}
          options={ACCOUNT_STATUSES}
          onChange={(value) => {
            setStatus(value)
            setPage(0)
          }}
        />
      </div>

      <div className="mt-4 space-y-4">
        {(error || saveError) && <Alert kind="error">{error || saveError}</Alert>}
        {!data && !error && <p className="text-slate-600">Loading…</p>}
        {data?.content.length === 0 && <p className="text-slate-600">No users match these filters.</p>}
        {data && data.content.length > 0 && (
          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 text-slate-500">
                <tr>
                  <th className="px-4 py-3 font-medium">User</th>
                  <th className="px-4 py-3 font-medium">Contact</th>
                  <th className="px-4 py-3 font-medium">Role</th>
                  <th className="px-4 py-3 font-medium">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data.content.map((user) => {
                  // The backend also stops admins from changing their own account.
                  const locked = user.id === session?.userId || savingId !== null
                  return (
                    <tr key={user.id}>
                      <td className="px-4 py-3">
                        <p className="font-medium">
                          {user.fullName}
                          {user.id === session?.userId && ' (you)'}
                        </p>
                        <p className="text-slate-500">{user.registrationNumber}</p>
                      </td>
                      <td className="px-4 py-3">
                        <p>{user.email}</p>
                        <p className="text-slate-500">{user.phone}</p>
                      </td>
                      <td className="min-w-48 px-4 py-3">
                        <select
                          className="input"
                          aria-label={`Role of ${user.fullName}`}
                          value={user.role}
                          disabled={locked}
                          onChange={(event) => {
                            const next = event.target.value as Role
                            void change(user, next, () => setUserRole(user.id, next))
                          }}
                        >
                          {ROLES.map((option) => (
                            <option key={option} value={option}>
                              {enumLabel(option)}
                            </option>
                          ))}
                        </select>
                      </td>
                      <td className="min-w-36 px-4 py-3">
                        <select
                          className="input"
                          aria-label={`Status of ${user.fullName}`}
                          value={user.accountStatus}
                          disabled={locked}
                          onChange={(event) => {
                            const next = event.target.value as AccountStatus
                            void change(user, next, () => setUserStatus(user.id, next))
                          }}
                        >
                          {ACCOUNT_STATUSES.map((option) => (
                            <option key={option} value={option}>
                              {enumLabel(option)}
                            </option>
                          ))}
                        </select>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}

        {data && data.page.totalPages > 1 && (
          <nav aria-label="Pages" className="flex items-center gap-3 text-sm">
            <button type="button" className="btn-secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>
              Previous
            </button>
            <span>
              Page {data.page.number + 1} of {data.page.totalPages} ({data.page.totalElements} users)
            </span>
            <button
              type="button"
              className="btn-secondary"
              disabled={page + 1 >= data.page.totalPages}
              onClick={() => setPage(page + 1)}
            >
              Next
            </button>
          </nav>
        )}
      </div>
    </>
  )
}

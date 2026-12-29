import { useCallback } from 'react'
import { useLoad } from '../api/useLoad'
import { getUserName } from '../api/users'

// Shows a user's name when we only know their ID.
export function UserName({ id }: { id: number }) {
  const load = useCallback(() => getUserName(id), [id])
  const { data } = useLoad(load)
  return <>{data ?? `User ${id}`}</>
}

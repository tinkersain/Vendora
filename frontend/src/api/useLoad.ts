import { useEffect, useState } from 'react'
import { errorMessage } from './client'

// Loads data when a page opens, and again whenever the load function changes.
// Pass a function that stays the same between renders (top-level or useCallback).
export function useLoad<T>(load: () => Promise<T>) {
  const [data, setData] = useState<T>()
  const [error, setError] = useState('')

  useEffect(() => {
    // Ignore a slow answer that arrives after a newer request or after leaving the page.
    let current = true
    load().then(
      (result) => {
        if (!current) return
        setData(result)
        setError('')
      },
      (err) => current && setError(errorMessage(err)),
    )
    return () => {
      current = false
    }
  }, [load])

  return { data, setData, error }
}

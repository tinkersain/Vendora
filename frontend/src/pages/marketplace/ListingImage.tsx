import { useState } from 'react'

// Shows the listing photo, or a plain box when there is none or its link is broken.
export function ListingImage({ url, className }: { url: string | null; className: string }) {
  const [brokenUrl, setBrokenUrl] = useState<string | null>(null)
  if (!url || url === brokenUrl) {
    return <div className={`flex items-center justify-center bg-slate-100 text-sm text-slate-500 ${className}`}>No photo</div>
  }
  return <img src={url} alt="" loading="lazy" className={`object-cover ${className}`} onError={() => setBrokenUrl(url)} />
}

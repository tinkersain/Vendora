import { useState } from 'react'
import type { Listing } from '../../api/marketplace'
import { CATEGORY_STYLES } from './categories'

// Shows the listing photo, or a colourful category picture when there is none or its link is broken.
export function ListingImage({ listing, className }: { listing: Listing; className: string }) {
  const [brokenUrl, setBrokenUrl] = useState<string | null>(null)
  const url = listing.imageUrl
  if (!url || url === brokenUrl) {
    const { icon: Icon, color } = CATEGORY_STYLES[listing.category]
    return (
      <div className={`flex items-center justify-center bg-linear-to-br ${color} ${className}`}>
        <Icon aria-hidden className="size-16 opacity-80" strokeWidth={1.5} />
      </div>
    )
  }
  return <img src={url} alt="" loading="lazy" className={`object-cover ${className}`} onError={() => setBrokenUrl(url)} />
}

import { useCallback, type SubmitEvent } from 'react'
import { Link, useSearchParams } from 'react-router'
import { browseListings, CATEGORIES, SORTS, type Category, type Sort } from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { enumLabel } from '../../auth/roles'
import { Alert } from '../../components/Alert'
import { FilterSelect } from '../../components/FilterSelect'
import { Pagination } from '../../components/Pagination'
import { formatPrice } from '../../format'
import { ListingImage } from './ListingImage'

export function BrowsePage() {
  // Filters live in the page address, so the Back button returns to the same results.
  const [params, setParams] = useSearchParams()
  const keyword = params.get('q') ?? ''
  const category = (params.get('category') ?? '') as Category | ''
  const sort = (params.get('sort') ?? 'NEWEST') as Sort
  const page = Number(params.get('page')) || 0

  const load = useCallback(() => browseListings(keyword, category, sort, page), [keyword, category, sort, page])
  const { data, error } = useLoad(load)

  // Changes one filter. Any change except the page itself starts again at the first page.
  function setFilter(name: string, value: string) {
    const next = new URLSearchParams(params)
    next.delete('page')
    if (value) next.set(name, value)
    else next.delete(name)
    setParams(next)
  }

  function handleSearch(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setFilter('q', String(new FormData(event.currentTarget).get('q')).trim())
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-semibold">Marketplace</h1>
        <Link to="/marketplace/new" className="btn-primary">
          Sell an item
        </Link>
      </div>

      <div className="mt-4 grid gap-3 sm:grid-cols-[1fr_12rem_12rem] sm:items-end">
        {/* The key resets the box when the address changes, for example with the Back button. */}
        <form key={keyword} role="search" onSubmit={handleSearch} className="flex items-end gap-2">
          <label className="min-w-0 flex-1 text-sm font-medium">
            Search
            <input name="q" type="search" className="input mt-1 font-normal" defaultValue={keyword} />
          </label>
          <button className="btn-secondary">Search</button>
        </form>
        <FilterSelect
          label="Category"
          value={category}
          options={CATEGORIES}
          onChange={(value) => setFilter('category', value)}
        />
        <label className="text-sm font-medium">
          Sort by
          <select className="input mt-1" value={sort} onChange={(event) => setFilter('sort', event.target.value)}>
            {Object.entries(SORTS).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>
      </div>

      <div className="mt-5 space-y-5">
        {error && <Alert kind="error">{error}</Alert>}
        {!data && !error && <p className="text-slate-600">Loading…</p>}
        {data?.content.length === 0 && <p className="text-slate-600">No items found.</p>}
        <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {data?.content.map((listing) => (
            <li key={listing.id}>
              <Link
                to={`/marketplace/${listing.id}`}
                className="block h-full overflow-hidden rounded-xl border border-slate-200 bg-white hover:border-emerald-600"
              >
                <ListingImage url={listing.imageUrl} className="h-40 w-full" />
                <div className="p-4">
                  <h2 className="line-clamp-2 font-medium break-words">{listing.title}</h2>
                  <p className="mt-1 text-lg font-semibold">{formatPrice(listing.price)}</p>
                  <p className="mt-1 text-sm text-slate-500">
                    {enumLabel(listing.category)} · {enumLabel(listing.condition)}
                  </p>
                </div>
              </Link>
            </li>
          ))}
        </ul>
        {data && (
          <Pagination page={data.page} itemName="items" onChange={(next) => setFilter('page', next ? String(next) : '')} />
        )}
      </div>
    </>
  )
}

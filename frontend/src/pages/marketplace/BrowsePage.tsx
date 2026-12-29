import { Plus, Search, SearchX } from 'lucide-react'
import { useCallback, type SubmitEvent } from 'react'
import { Link, useSearchParams } from 'react-router'
import { browseListings, CATEGORIES, SORTS, type Category, type Sort } from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import stall from '../../assets/campus-stall.svg'
import { enumLabel } from '../../auth/roles'
import { Alert } from '../../components/Alert'
import { Loading } from '../../components/Loading'
import { EmptyState } from '../../components/EmptyState'
import { Pagination } from '../../components/Pagination'
import { formatPrice } from '../../format'
import { CATEGORY_STYLES } from './categories'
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
      <section className="flex items-center gap-6 rounded-3xl bg-linear-to-r from-brand-500 to-[#ffa64d] p-6 text-brand-900 sm:px-10">
        <div className="min-w-0 flex-1">
          <h1 className="text-3xl font-bold">Marketplace</h1>
          <p className="mt-1">Great finds from people on your campus.</p>
          {/* The key resets the box when the address changes, for example with the Back button. */}
          <form key={keyword} role="search" onSubmit={handleSearch} className="mt-5 flex max-w-xl gap-2 rounded-2xl bg-white p-1.5">
            <input
              name="q"
              type="search"
              aria-label="Search items"
              placeholder="Search for books, lamps, laptops…"
              className="min-w-0 flex-1 rounded-xl px-3 text-slate-900 focus:outline-2 focus:outline-brand-600"
              defaultValue={keyword}
            />
            <button className="btn-primary">
              <Search aria-hidden />
              Search
            </button>
          </form>
        </div>
        <img src={stall} alt="" className="hidden w-60 shrink-0 rounded-2xl bg-brand-100 lg:block" />
      </section>

      <h2 className="mt-7 text-xl font-bold">What are you looking for?</h2>
      <div role="group" aria-label="Category" className="mt-3 grid grid-cols-4 gap-2 sm:grid-cols-8">
        {CATEGORIES.map((option) => {
          const { icon: Icon, color } = CATEGORY_STYLES[option]
          const selected = option === category
          return (
            // Pressing the selected category again shows all items.
            <button
              key={option}
              type="button"
              aria-pressed={selected}
              onClick={() => setFilter('category', selected ? '' : option)}
              className={`flex min-w-0 cursor-pointer flex-col items-center gap-2 rounded-2xl p-2 text-xs font-semibold focus-visible:outline-2 focus-visible:outline-brand-600 ${
                selected ? 'bg-brand-100 text-brand-700' : 'hover:bg-brand-50'
              }`}
            >
              <span className={`grid size-14 place-items-center rounded-full bg-linear-to-br ${color} ${selected ? 'ring-3 ring-brand-500' : ''}`}>
                <Icon aria-hidden className="size-7" />
              </span>
              {enumLabel(option)}
            </button>
          )
        })}
      </div>

      <div className="mt-6 flex flex-wrap items-end justify-between gap-3">
        <label className="flex items-center gap-2 text-sm font-medium whitespace-nowrap">
          Sort by
          <select className="input" value={sort} onChange={(event) => setFilter('sort', event.target.value)}>
            {Object.entries(SORTS).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>
        <Link to="/marketplace/new" className="btn-primary">
          <Plus aria-hidden />
          Sell an item
        </Link>
      </div>

      <div className="mt-5 space-y-5">
        {error && <Alert kind="error">{error}</Alert>}
        {!data && !error && <Loading />}
        {data?.content.length === 0 && <EmptyState icon={SearchX}>No items found. Try another search or category.</EmptyState>}
        <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {data?.content.map((listing) => (
            <li key={listing.id}>
              <Link
                to={`/marketplace/${listing.id}`}
                className="block h-full overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm transition hover:-translate-y-1 hover:border-brand-500 hover:shadow-lg motion-reduce:transform-none"
              >
                <div className="relative">
                  <ListingImage listing={listing} className="h-44 w-full" />
                  <span className="absolute top-3 left-3 rounded-full bg-white px-2.5 py-1 text-xs font-semibold shadow-sm">
                    {enumLabel(listing.condition)}
                  </span>
                </div>
                <div className="p-4">
                  <h2 className="line-clamp-2 font-semibold break-words">{listing.title}</h2>
                  <p className="mt-1 text-lg font-bold text-brand-600">{formatPrice(listing.price)}</p>
                  <p className="mt-1 text-sm text-slate-500">
                    {enumLabel(listing.category)} · {listing.quantity} left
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

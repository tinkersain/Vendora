import { useCallback, useState, type SubmitEvent } from 'react'
import { useNavigate, useParams } from 'react-router'
import { errorMessage } from '../../api/client'
import {
  CATEGORIES,
  CONDITIONS,
  createListing,
  getListing,
  updateListing,
  type Category,
  type Condition,
  type Listing,
} from '../../api/marketplace'
import { useLoad } from '../../api/useLoad'
import { enumLabel } from '../../auth/roles'
import { Alert } from '../../components/Alert'
import { Loading } from '../../components/Loading'
import { Field } from '../../components/Field'

export function NewListingPage() {
  return <ListingForm />
}

export function EditListingPage() {
  const { id = '' } = useParams()
  const load = useCallback(() => getListing(id), [id])
  const { data: listing, error } = useLoad(load)
  if (error) return <Alert kind="error">{error}</Alert>
  if (!listing) return <Loading />
  return <ListingForm listing={listing} />
}

// One form for both jobs: with a listing it edits, without one it creates.
function ListingForm({ listing }: { listing?: Listing }) {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const text = (name: string) => String(form.get(name)).trim()
    const input = {
      title: text('title'),
      description: text('description') || null,
      price: Number(text('price')),
      quantity: Number(text('quantity')),
      category: text('category') as Category,
      condition: text('condition') as Condition,
      imageUrl: text('imageUrl') || null,
    }
    setError('')
    setBusy(true)
    try {
      const saved = listing ? await updateListing(listing.id, input) : await createListing(input)
      await navigate(`/marketplace/${saved.id}`, { replace: true })
    } catch (err) {
      setError(errorMessage(err))
      setBusy(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card max-w-xl space-y-4">
      <h1 className="text-2xl font-bold">{listing ? 'Edit listing' : 'Sell an item'}</h1>
      <Field label="Title" name="title" maxLength={200} defaultValue={listing?.title} required />
      <label className="block text-sm font-medium">
        Description (optional)
        <textarea
          name="description"
          className="input mt-1 font-normal"
          rows={4}
          maxLength={2000}
          defaultValue={listing?.description ?? ''}
        />
      </label>
      <div className="grid gap-4 sm:grid-cols-2">
        <Field
          label="Price in rupees"
          name="price"
          type="number"
          min={0}
          max={9999999999}
          step="0.01"
          hint="Enter 0 to give it away"
          defaultValue={listing?.price}
          required
        />
        <Field
          label="Quantity"
          name="quantity"
          type="number"
          min={1}
          max={100000}
          defaultValue={listing?.quantity ?? 1}
          required
        />
        <ChoiceField label="Category" name="category" options={CATEGORIES} value={listing?.category} />
        <ChoiceField label="Condition" name="condition" options={CONDITIONS} value={listing?.condition} />
      </div>
      <Field
        label="Photo link (optional)"
        name="imageUrl"
        type="url"
        pattern="https?://.+"
        title="Enter a link that starts with http:// or https://"
        maxLength={500}
        hint="Paste a public link to a photo of the item"
        defaultValue={listing?.imageUrl ?? ''}
      />
      {error && <Alert kind="error">{error}</Alert>}
      <div className="flex gap-3">
        <button className="btn-primary" disabled={busy}>
          {busy ? 'Saving…' : listing ? 'Save changes' : 'Publish listing'}
        </button>
        <button type="button" className="btn-secondary" onClick={() => navigate(-1)}>
          Cancel
        </button>
      </div>
    </form>
  )
}

interface ChoiceFieldProps {
  label: string
  name: string
  options: readonly string[]
  value?: string
}

function ChoiceField({ label, name, options, value }: ChoiceFieldProps) {
  return (
    <label className="text-sm font-medium">
      {label}
      <select name={name} className="input mt-1 font-normal" defaultValue={value ?? ''} required>
        <option value="" disabled>
          Choose one
        </option>
        {options.map((option) => (
          <option key={option} value={option}>
            {enumLabel(option)}
          </option>
        ))}
      </select>
    </label>
  )
}

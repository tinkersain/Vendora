import { api } from './client'
import type { Page } from './users'

// These lists must match the enums in the marketplace service.
export const CATEGORIES = [
  'BOOKS',
  'ELECTRONICS',
  'FURNITURE',
  'CLOTHING',
  'STATIONERY',
  'SPORTS',
  'ACCESSORIES',
  'OTHER',
] as const
export type Category = (typeof CATEGORIES)[number]

export const CONDITIONS = ['NEW', 'LIKE_NEW', 'GOOD', 'FAIR', 'USED'] as const
export type Condition = (typeof CONDITIONS)[number]

export const SORTS = { NEWEST: 'Newest first', PRICE_LOW: 'Price: low to high', PRICE_HIGH: 'Price: high to low' }
export type Sort = keyof typeof SORTS

export interface ListingInput {
  title: string
  description: string | null
  price: number
  quantity: number
  category: Category
  condition: Condition
  imageUrl: string | null
}

export interface Listing extends ListingInput {
  id: number
  sellerId: number
  status: 'AVAILABLE' | 'RESERVED' | 'SOLD' | 'REMOVED'
  createdAt: string
}

export interface PurchaseRequest {
  id: number
  listingId: number
  buyerId: number
  requestedQuantity: number
  message: string | null
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'CANCELLED'
  createdAt: string
  // These three are null when the listing was deleted.
  listingTitle: string | null
  listingPrice: number | null
  sellerId: number | null
}

// Listings

export async function browseListings(keyword: string, category: Category | '', sort: Sort, page: number) {
  const params = { keyword: keyword || undefined, category: category || undefined, sort, page }
  return (await api.get<Page<Listing>>(keyword ? '/api/listings/search' : '/api/listings', { params })).data
}

export async function getListing(id: string) {
  return (await api.get<Listing>(`/api/listings/${id}`)).data
}

export async function getListingsBySeller(sellerId: number) {
  return (await api.get<Listing[]>(`/api/listings/seller/${sellerId}`)).data
}

export async function createListing(listing: ListingInput) {
  return (await api.post<Listing>('/api/listings', listing)).data
}

export async function updateListing(id: number, listing: ListingInput) {
  return (await api.put<Listing>(`/api/listings/${id}`, listing)).data
}

export async function setListingStatus(id: number, status: Listing['status']) {
  return (await api.patch<Listing>(`/api/listings/${id}/status`, null, { params: { status } })).data
}

// Purchase requests

export async function sendRequest(listingId: number, requestedQuantity: number, message: string) {
  const body = { requestedQuantity, message: message || null }
  return (await api.post<PurchaseRequest>(`/api/listings/${listingId}/requests`, body)).data
}

export async function getRequestsForListing(listingId: number) {
  return (await api.get<PurchaseRequest[]>(`/api/listings/${listingId}/requests`)).data
}

export async function getMyRequests() {
  return (await api.get<PurchaseRequest[]>('/api/listings/requests/my')).data
}

export async function answerRequest(id: number, status: 'ACCEPTED' | 'REJECTED') {
  return (await api.patch<PurchaseRequest>(`/api/listings/requests/${id}/status`, null, { params: { status } })).data
}

export async function cancelRequest(id: number) {
  return (await api.patch<PurchaseRequest>(`/api/listings/requests/${id}/cancel`)).data
}

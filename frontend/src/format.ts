const RUPEES = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })

// 1500 becomes "₹1,500.00", and 0 becomes "Free".
export function formatPrice(price: number) {
  return price === 0 ? 'Free' : RUPEES.format(price)
}

export function formatDateTime(value: string) {
  return new Date(value).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })
}

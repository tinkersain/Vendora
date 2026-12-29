import {
  Armchair,
  BookOpen,
  Dumbbell,
  Laptop,
  Package,
  PencilRuler,
  Shirt,
  Watch,
  type LucideIcon,
} from 'lucide-react'
import type { Category } from '../../api/marketplace'

// Icon and colours for each category, used by the category buttons and by items without a photo.
export const CATEGORY_STYLES: Record<Category, { icon: LucideIcon; color: string }> = {
  BOOKS: { icon: BookOpen, color: 'from-amber-100 to-orange-200 text-orange-700' },
  ELECTRONICS: { icon: Laptop, color: 'from-sky-100 to-blue-200 text-blue-700' },
  FURNITURE: { icon: Armchair, color: 'from-lime-100 to-emerald-200 text-emerald-700' },
  CLOTHING: { icon: Shirt, color: 'from-pink-100 to-rose-200 text-rose-700' },
  STATIONERY: { icon: PencilRuler, color: 'from-yellow-100 to-amber-200 text-amber-700' },
  SPORTS: { icon: Dumbbell, color: 'from-teal-100 to-cyan-200 text-cyan-800' },
  ACCESSORIES: { icon: Watch, color: 'from-violet-100 to-purple-200 text-purple-700' },
  OTHER: { icon: Package, color: 'from-stone-100 to-stone-300 text-stone-700' },
}

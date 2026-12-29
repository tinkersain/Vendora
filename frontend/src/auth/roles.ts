// These names must match the Role enum in the user service.
export const ROLES = [
  'STUDENT',
  'FACULTY',
  'RESIDENT',
  'ADMIN',
  'MAINTENANCE_STAFF',
  'COLLECTION_STAFF',
  'APP_REPRESENTATIVE',
] as const
export type Role = (typeof ROLES)[number]

// Faculty and residents use the same screens as students.
export const STUDENT_ROLES: Role[] = ['STUDENT', 'FACULTY', 'RESIDENT']

// Turns "MAINTENANCE_STAFF" into "Maintenance staff" for display.
export function enumLabel(value: string) {
  const text = value.replaceAll('_', ' ').toLowerCase()
  return text.charAt(0).toUpperCase() + text.slice(1)
}

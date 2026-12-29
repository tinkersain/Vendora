// These names must match the Role enum in the user service.
export type Role =
  | 'STUDENT'
  | 'FACULTY'
  | 'RESIDENT'
  | 'ADMIN'
  | 'MAINTENANCE_STAFF'
  | 'COLLECTION_STAFF'
  | 'APP_REPRESENTATIVE'

// Faculty and residents use the same screens as students.
export const STUDENT_ROLES: Role[] = ['STUDENT', 'FACULTY', 'RESIDENT']

// Turns "MAINTENANCE_STAFF" into "Maintenance staff" for display.
export function roleLabel(role: Role) {
  const text = role.replaceAll('_', ' ').toLowerCase()
  return text.charAt(0).toUpperCase() + text.slice(1)
}

// Same password rule as the backend, so mistakes show up before sending.
const PASSWORD_RULE = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,50}$/
export const PASSWORD_HINT =
  '8 to 50 characters with an uppercase letter, a lowercase letter, a number and one of @#$%^&+=!'

// Returns an error message, or '' when the new password is fine.
export function checkNewPassword(password: string, confirmation: string) {
  if (!PASSWORD_RULE.test(password)) return `Password must have ${PASSWORD_HINT}.`
  if (password !== confirmation) return 'The two passwords do not match.'
  return ''
}

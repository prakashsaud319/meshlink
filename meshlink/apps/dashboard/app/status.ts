export function errorForStatus(status: number): string {
  if (status === 401) return "Sign in required";
  if (status === 403) return "Permission denied for this action";
  if (status === 503) return "Local API is offline";
  return "Request failed";
}
export function receiptLabel(status: string): string {
  return status === "stored_unverified" ? "Stored on server; cryptographic receipt not verified" : "Unknown receipt state";
}

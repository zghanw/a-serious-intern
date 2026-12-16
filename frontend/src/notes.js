// Small pure helpers for the notes list. Tested in notes.test.js.

/** True when the note's title or content contains the query (case-insensitive). A blank query matches everything. */
export function matchesQuery(note, query) {
  const q = query.trim().toLowerCase()
  return q === '' || `${note.title}\n${note.content}`.toLowerCase().includes(q)
}

const MINUTE = 60_000
const HOUR = 60 * MINUTE
const DAY = 24 * HOUR

/** "just now", "5 min ago", "3 h ago", "2 d ago", then a plain date such as "5 Dec 2026". */
export function timeAgo(iso, now = Date.now()) {
  const elapsed = now - new Date(iso).getTime()
  if (elapsed < MINUTE) return 'just now'
  if (elapsed < HOUR) return `${Math.floor(elapsed / MINUTE)} min ago`
  if (elapsed < DAY) return `${Math.floor(elapsed / HOUR)} h ago`
  if (elapsed < 7 * DAY) return `${Math.floor(elapsed / DAY)} d ago`
  return new Date(iso).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })
}

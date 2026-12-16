import { describe, expect, it } from 'vitest'
import { matchesQuery, timeAgo } from './notes.js'

describe('matchesQuery', () => {
  const note = { title: 'Groceries', content: 'Milk and eggs' }

  it('matches the title', () => expect(matchesQuery(note, 'groc')).toBe(true))
  it('matches the content', () => expect(matchesQuery(note, 'eggs')).toBe(true))
  it('ignores case', () => expect(matchesQuery(note, 'MILK')).toBe(true))
  it('treats a blank query as "show everything"', () => expect(matchesQuery(note, '   ')).toBe(true))
  it('returns false when nothing matches', () => expect(matchesQuery(note, 'bread')).toBe(false))
})

describe('timeAgo', () => {
  const now = Date.parse('2026-12-15T12:00:00Z')
  const ago = (ms) => new Date(now - ms).toISOString()
  const MIN = 60_000
  const HOUR = 60 * MIN
  const DAY = 24 * HOUR

  it('says "just now" under a minute', () => expect(timeAgo(ago(30_000), now)).toBe('just now'))
  it('counts minutes', () => expect(timeAgo(ago(5 * MIN), now)).toBe('5 min ago'))
  it('counts hours', () => expect(timeAgo(ago(3 * HOUR), now)).toBe('3 h ago'))
  it('counts days', () => expect(timeAgo(ago(2 * DAY), now)).toBe('2 d ago'))
  it('shows the date after a week', () => expect(timeAgo(ago(10 * DAY), now)).toBe('5 Dec 2026'))
})

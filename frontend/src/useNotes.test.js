import { afterEach, describe, expect, it, vi } from 'vitest'
import { useNotes } from './useNotes.js'

// Fake server: each fetch call returns the next queued response.
function serverAnswers(...responses) {
  const queue = [...responses]
  vi.stubGlobal('fetch', vi.fn(async () => queue.shift()))
}
const json = (status, body) => new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })
const note = (id, title) => ({ id, title, content: '', createdAt: '2026-12-15T00:00:00Z', updatedAt: '2026-12-15T00:00:00Z' })

afterEach(() => vi.unstubAllGlobals())

describe('useNotes', () => {
  it('drops a note that was deleted elsewhere when saving it gets a 404', async () => {
    serverAnswers(json(200, [note(1, 'Gone'), note(2, 'Kept')]), json(404, { status: 404, detail: 'Note 1 not found' }))
    const { notes, load, save } = useNotes()
    await load()

    await expect(save({ id: 1, title: 'Edited', content: '' }))
      .rejects.toMatchObject({ status: 404, message: 'This note no longer exists' })
    expect(notes.value.map((n) => n.id)).toEqual([2])
  })

  it('drops a note that was deleted elsewhere when deleting it gets a 404', async () => {
    serverAnswers(json(200, [note(1, 'Gone'), note(2, 'Kept')]), json(404, { status: 404, detail: 'Note 1 not found' }))
    const { notes, load, remove } = useNotes()
    await load()

    await expect(remove(notes.value[0])).rejects.toMatchObject({ status: 404 })
    expect(notes.value.map((n) => n.id)).toEqual([2])
  })

  it('says the server is unreachable when the proxy answers 502, and keeps the list', async () => {
    serverAnswers(json(200, [note(1, 'Kept')]), new Response('<html>Bad Gateway</html>', { status: 502 }))
    const { notes, load, save } = useNotes()
    await load()

    await expect(save({ title: 'New', content: '' })).rejects.toMatchObject({ status: 0, message: expect.stringMatching(/^Can't reach the server/) })
    expect(notes.value.map((n) => n.id)).toEqual([1])
  })

  it('shows the error state when the list cannot load', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => { throw new TypeError('Failed to fetch') }))
    const { status, load } = useNotes()
    await load()

    expect(status.value).toBe('error')
  })

  it('puts a saved note at the top of the list', async () => {
    serverAnswers(json(200, [note(1, 'Old')]), json(201, note(2, 'New')))
    const { notes, load, save } = useNotes()
    await load()

    await save({ title: 'New', content: '' })
    expect(notes.value.map((n) => n.id)).toEqual([2, 1])
  })
})

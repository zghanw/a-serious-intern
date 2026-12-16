// The only file that knows the API's URLs. On failure every function throws an Error whose message
// can be shown to the user as-is, with .status set (0 when the server can't be reached).

async function request(path, options = {}) {
  const unreachable = () =>
    Object.assign(new Error("Can't reach the server. Check your connection and try again."), { status: 0 })

  let response
  try {
    response = await fetch(`/api/notes${path}`, {
      ...options,
      headers: options.body ? { 'Content-Type': 'application/json' } : undefined,
    })
  } catch {
    throw unreachable()
  }

  // 502/503/504 come from the proxy (nginx, or Vite in dev) when the API itself is down.
  if (response.status >= 502 && response.status <= 504) throw unreachable()
  if (!response.ok) {
    // The API answers errors with RFC 9457 Problem Details: { status, title, detail }.
    const problem = await response.json().catch(() => ({}))
    const message = problem.detail ?? `Something went wrong (${response.status}). Please try again.`
    throw Object.assign(new Error(message), { status: response.status })
  }
  return response.status === 204 ? undefined : response.json()
}

export const listNotes = () => request('')
export const createNote = (note) => request('', { method: 'POST', body: JSON.stringify(note) })
export const updateNote = (id, note) => request(`/${id}`, { method: 'PUT', body: JSON.stringify(note) })
export const deleteNote = (id) => request(`/${id}`, { method: 'DELETE' })

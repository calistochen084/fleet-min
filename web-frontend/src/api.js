async function request(path){
  const r = await fetch(path, { headers: { 'Accept': 'application/json' } })
  const j = await r.json()
  if (j.code !== 0) throw new Error(j.msg || 'error')
  return j.data
}
export async function fetchLatest(id){
  return request(`/api/vehicles/${encodeURIComponent(id)}/latest`)
}
export async function fetchTracks(id, start, end, limit=1000){
  const qs = `?start=${start}&end=${end}&limit=${limit}`
  return request(`/api/vehicles/${encodeURIComponent(id)}/tracks${qs}`)
}

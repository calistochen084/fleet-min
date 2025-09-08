import React, { useMemo, useState } from 'react'
import { fetchLatest, fetchTracks } from './api'
import LatestCard from './components/LatestCard'
import TrackTable from './components/TrackTable'

export default function App(){
  const [vehicleId, setVehicleId] = useState('京A12345')
  const now = Date.now()
  const [start, setStart] = useState(now - 60*60*1000) // 默认近1小时
  const [end, setEnd] = useState(now)
  const [latest, setLatest] = useState(null)
  const [tracks, setTracks] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const startIso = useMemo(()=>new Date(start).toISOString().slice(0,16), [start])
  const endIso   = useMemo(()=>new Date(end).toISOString().slice(0,16), [end])

  const onFetchLatest = async ()=>{
    setError(''); setLoading(true)
    try{ const data = await fetchLatest(vehicleId); setLatest(data) }
    catch(e){ setError(e.message || '请求失败') }
    finally{ setLoading(false) }
  }

  const onFetchTracks = async ()=>{
    setError(''); setLoading(true)
    try{
      const s = new Date(start).getTime()
      const e = new Date(end).getTime()
      const pts = await fetchTracks(vehicleId, s, e, 1000)
      setTracks(pts)
    }catch(e){ setError(e.message || '请求失败') }
    finally{ setLoading(false) }
  }

  return (
    <div className="container">
      <h1>Fleet Web（无地图版）</h1>
      <div className="card">
        <label>
          车辆ID：
          <input value={vehicleId} onChange={e=>setVehicleId(e.target.value)} placeholder="Car001 / 京A12345" />
        </label>
        <div className="row">
          <label>开始：</label>
          <input type="datetime-local" value={startIso}
                 onChange={e=>setStart(new Date(e.target.value).getTime())}/>
          <label>结束：</label>
          <input type="datetime-local" value={endIso}
                 onChange={e=>setEnd(new Date(e.target.value).getTime())}/>
        </div>
        <div className="row">
          <button onClick={onFetchLatest} disabled={loading}>查询最新</button>
          <button onClick={onFetchTracks} disabled={loading}>查询轨迹</button>
        </div>
        {error && <div className="error">错误：{error}</div>}
      </div>

      <LatestCard data={latest} />
      <TrackTable items={tracks} />
    </div>
  )
}

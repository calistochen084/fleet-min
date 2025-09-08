import React from 'react'
export default function LatestCard({ data }){
  if(!data) return null
  return (
    <div className="card">
      <h3>最新点</h3>
      <div className="grid">
        <div><b>vehicle_id</b><br/>{data.vehicle_id}</div>
        <div><b>ts</b><br/>{new Date(Number(data.ts || data.TS || 0)).toLocaleString()}</div>
        <div><b>lng</b><br/>{data.lng}</div>
        <div><b>lat</b><br/>{data.lat}</div>
        <div><b>speed</b><br/>{data.speed}</div>
        <div><b>heading</b><br/>{data.heading}</div>
        <div><b>status</b><br/>{data.status}</div>
      </div>
    </div>
  )
}

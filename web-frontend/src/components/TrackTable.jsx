import React from 'react'
export default function TrackTable({ items }){
  if(!items || items.length===0) return null
  return (
    <div className="card">
      <h3>轨迹（{items.length} 条）</h3>
      <div className="table">
        <div className="thead">
          <div>时间</div><div>lng</div><div>lat</div><div>speed</div><div>heading</div><div>status</div>
        </div>
        {items.map((p,i)=>(
          <div className="trow" key={i}>
            <div>{new Date(Number(p.ts||0)).toLocaleString()}</div>
            <div>{p.lng}</div>
            <div>{p.lat}</div>
            <div>{p.speed}</div>
            <div>{p.heading}</div>
            <div>{p.status}</div>
          </div>
        ))}
      </div>
    </div>
  )
}

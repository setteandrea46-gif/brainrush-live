import { useEffect,useMemo,useState } from 'react'
import type { GameSnapshot } from '../lib/types'
export function useCountdown(snapshot:GameSnapshot|null){
  const offset=useMemo(()=>snapshot?new Date(snapshot.serverTime).getTime()-Date.now():0,[snapshot?.serverTime])
  const [now,setNow]=useState(Date.now())
  useEffect(()=>{const id=window.setInterval(()=>setNow(Date.now()),100);return()=>clearInterval(id)},[])
  if(!snapshot?.phaseEndsAt)return {seconds:0,progress:0}
  const end=new Date(snapshot.phaseEndsAt).getTime()-offset
  const start=new Date(snapshot.phaseStartedAt).getTime()-offset
  const remaining=Math.max(0,end-now),duration=Math.max(1,end-start)
  return {seconds:Math.ceil(remaining/1000),progress:Math.min(1,remaining/duration)}
}

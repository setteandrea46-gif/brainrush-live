import type { GameMode } from './types'

export type StaticAdminControl={mode:GameMode;selectedMode:GameMode;status:'PLAYING'|'PAUSED'|'STOPPED';changedAt:number}
const key='brainrush-public-control'
const fallback:StaticAdminControl={mode:'MATH_CHALLENGE',selectedMode:'MATH_CHALLENGE',status:'PLAYING',changedAt:Date.now()}

export function readStaticControl():StaticAdminControl{
  try{return {...fallback,...JSON.parse(localStorage.getItem(key)||'{}')}}catch{return fallback}
}
export function writeStaticControl(next:StaticAdminControl){localStorage.setItem(key,JSON.stringify(next));try{new BroadcastChannel('brainrush-control').postMessage(next)}catch{/* unsupported browser */}}

import { useEffect,useRef } from 'react'
import type { GameSnapshot } from '../lib/types'

export function useGameAudio(snapshot:GameSnapshot|null,seconds:number){
  const context=useRef<AudioContext|null>(null),lastState=useRef(''),lastSecond=useRef(-1)
  const tone=(frequency:number,duration=.12,type:OscillatorType='sine')=>{
    if(snapshot?.overlaySettings.muted)return
    const ctx=context.current??new AudioContext();context.current=ctx
    const oscillator=ctx.createOscillator(),gain=ctx.createGain();oscillator.type=type;oscillator.frequency.value=frequency
    gain.gain.setValueAtTime(.0001,ctx.currentTime);gain.gain.exponentialRampToValueAtTime(.12*snapshot!.overlaySettings.masterVolume*snapshot!.overlaySettings.effectsVolume,ctx.currentTime+.01);gain.gain.exponentialRampToValueAtTime(.0001,ctx.currentTime+duration)
    oscillator.connect(gain).connect(ctx.destination);oscillator.start();oscillator.stop(ctx.currentTime+duration)
  }
  useEffect(()=>{if(!snapshot)return;if(snapshot.state!==lastState.current){if(snapshot.state==='QUESTION')tone(snapshot.specialEvent==='GOLDEN'?740:440,.2,'triangle');if(snapshot.state==='REVEAL')tone(180,.3,'sawtooth');if(snapshot.state==='WINNER'){tone(660,.35,'triangle');setTimeout(()=>tone(880,.35,'triangle'),120)}lastState.current=snapshot.state}},[snapshot?.state,snapshot?.roundNumber])
  useEffect(()=>{if(snapshot?.state==='COUNTDOWN'&&seconds<=3&&seconds>0&&seconds!==lastSecond.current){tone(seconds===1?220:320,.16,'square');lastSecond.current=seconds}},[seconds,snapshot?.state])
}

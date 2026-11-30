import { useState } from 'react'
import { Flag,FunctionSquare,Layers3,Pause,Play,Radio,Shirt,Square,UserRoundSearch } from 'lucide-react'
import type { GameMode } from '../lib/types'
import { readStaticControl,writeStaticControl,type StaticAdminControl } from '../lib/staticControl'

const choices=[
  ['MATH_CHALLENGE','Math Challenge',FunctionSquare],['GUESS_THE_FLAG','Guess the Flag',Flag],['GUESS_THE_CAREER','Guess the Career',Layers3],['GUESS_THE_PLAYER','Guess the Player',UserRoundSearch],['GUESS_THE_CLUB','Guess the Club',Shirt]
] as const

export function StaticAdminPage(){const [control,setControl]=useState<StaticAdminControl>(readStaticControl());
  const update=(value:StaticAdminControl)=>{setControl(value);writeStaticControl(value)}
  const status=(next:StaticAdminControl['status'])=>update({...control,mode:next==='PLAYING'?control.selectedMode:control.mode,status:next,changedAt:next==='PLAYING'?Date.now():control.changedAt})
  return <main className="simple-admin"><header><div><b>BRAINRUSH</b><span>CONTROLLO LIVE</span></div><a href="../live/" target="_blank"><Radio/>Apri schermata LIVE</a></header><section className="simple-admin-card"><p>1 · SCEGLI IL GIOCO</p><h1>Quale gioco vuoi trasmettere?</h1><div className="simple-mode-grid">{choices.map(([mode,label,Icon])=><button key={mode} className={control.selectedMode===mode?'selected':''} onClick={()=>update({...control,selectedMode:mode as GameMode})}><Icon/><strong>{label}</strong>{control.selectedMode===mode&&<span>SELEZIONATO</span>}</button>)}</div></section><section className="simple-admin-card"><p>2 · CONTROLLA LA LIVE</p><div className="simple-actions"><button className="play" onClick={()=>status('PLAYING')}><Play/>PLAY</button><button className="pause" onClick={()=>status('PAUSED')}><Pause/>PAUSA</button><button className="stop" onClick={()=>status('STOPPED')}><Square/>STOP</button></div><div className={`simple-status ${control.status.toLowerCase()}`}>STATO: {control.status} · {choices.find(c=>c[0]===control.mode)?.[1]}</div></section><aside>Apri ADMIN e LIVE nello stesso browser del PC. La pagina LIVE è già nel formato verticale 1080 × 1920 per OBS.</aside></main>
}

import { useEffect,useState } from 'react'
import { motion } from 'framer-motion'
import { Check,ChevronDown,CircleStop,Clock3,Database,Flag,FunctionSquare,Layers3,Pause,Play,RotateCcw,Save,ShieldQuestion,Shirt,Shuffle,SkipForward,UserRoundSearch,Wifi,WifiOff,Zap } from 'lucide-react'
import { AdminLayout } from '../components/AdminLayout'
import { useGameState } from '../hooks/useGameState'
import { useCountdown } from '../hooks/useCountdown'
import { gameAction,getGameManager,saveGameManager } from '../lib/api'
import type { GameManagerConfig,GameMode,RotationStrategy } from '../lib/types'

const modeCards:{mode:GameMode;title:string;copy:string;Icon:typeof Flag}[]=[
  {mode:'MATH_CHALLENGE',title:'Math Challenge',copy:'Procedural operations',Icon:FunctionSquare},
  {mode:'GUESS_THE_FLAG',title:'Guess the Flag',copy:'195 sovereign states',Icon:Flag},
  {mode:'GUESS_THE_CAREER',title:'Guess the Career',copy:'Verified senior careers',Icon:Layers3},
  {mode:'GUESS_THE_PLAYER',title:'Guess the Player',copy:'Licensed photographs only',Icon:UserRoundSearch},
  {mode:'GUESS_THE_CLUB',title:'Guess the Club',copy:'Verified club crests',Icon:Shirt}
]

function GameManager(){const [config,setConfig]=useState<GameManagerConfig|null>(null),[selected,setSelected]=useState<GameMode[]>([]),[saving,setSaving]=useState(false),[error,setError]=useState('');
  useEffect(()=>{getGameManager().then(value=>{setConfig(value);setSelected(value.pendingModes?.length?value.pendingModes:value.activeModes)}).catch(e=>setError(String(e)))},[])
  const toggle=(mode:GameMode)=>setSelected(values=>values.includes(mode)?values.filter(value=>value!==mode):[...values,mode]);
  const persist=async(immediate:boolean)=>{if(!config||!selected.length)return;setSaving(true);setError('');try{const value=await saveGameManager(config,selected,config.rotationStrategy,config.blockSize,immediate);setConfig(value);setSelected(value.pendingModes?.length?value.pendingModes:value.activeModes)}catch(e){setError(String(e))}finally{setSaving(false)}}
  if(!config)return <section className="panel game-manager"><p>{error||'Loading Game Manager…'}</p></section>
  return <section className="panel game-manager"><div className="manager-head"><div><span>GAME MANAGER</span><h2>Multigame rotation</h2><p>Select one or more games. Changes can wait for a clean round boundary.</p></div><div className="manager-count"><strong>{selected.length}</strong><span>active modes</span></div></div>
    <div className="mode-card-grid">{modeCards.map(({mode,title,copy,Icon})=>{const checked=selected.includes(mode),count=config.availableQuestions[mode]??0;return <button className={`mode-card ${checked?'selected':''}`} onClick={()=>toggle(mode)} key={mode}><span className="mode-check">{checked&&<Check/>}</span><Icon/><b>{title}</b><small>{copy}</small><em>{count>1_000_000?'∞ procedural':`${count.toLocaleString()} available`}</em></button>})}</div>
    <div className="manager-toolbar"><button className="button" onClick={()=>setSelected(modeCards.map(card=>card.mode))}>Select all</button><button className="button" onClick={()=>setSelected([])}>Clear all</button><label>Rotation <select value={config.rotationStrategy} onChange={event=>setConfig({...config,rotationStrategy:event.target.value as RotationStrategy})}><option>SEQUENTIAL</option><option>RANDOM</option><option>BLOCKS</option><option>WEIGHTED</option><option>SCHEDULED</option></select><ChevronDown/></label><label>Questions per block <input type="number" min="1" max="100" value={config.blockSize} onChange={event=>setConfig({...config,blockSize:Number(event.target.value)})}/></label></div>
    <div className="manager-status"><span><Database/>Database ready</span><span><ShieldQuestion/>Unavailable visual modes are skipped safely</span><span><Shuffle/>Next round rotation</span></div>{error&&<p className="manager-error">{error}</p>}
    <div className="manager-actions"><button className="button" disabled={saving||!selected.length} onClick={()=>persist(false)}><Save/>Save · next round</button><button className="button primary" disabled={saving||!selected.length} onClick={()=>persist(true)}><Zap/>Apply now</button></div>
  </section>}

export function AdminPage(){const {snapshot,connected}=useGameState();const {seconds}=useCountdown(snapshot);const [busy,setBusy]=useState('');
  const action=async(name:string)=>{setBusy(name);try{await gameAction(name)}finally{setBusy('')}}
  return <AdminLayout title="Control room" subtitle="Run the show from one calm, authoritative console.">
    <div className="status-ribbon"><span className={connected?'ok':'bad'}>{connected?<Wifi/>:<WifiOff/>}{connected?'Realtime connected':'Reconnecting'}</span><span><i/>Mode: {snapshot?.demoMode?'DEMO':'YOUTUBE'}</span><span><Clock3/>Server clock synced</span></div>
    <section className="dashboard-grid"><motion.div className="panel current-round" initial={{opacity:0,y:10}} animate={{opacity:1,y:0}}><div className="panel-title"><div><span>CURRENT ROUND</span><h2>Challenge #{snapshot?.roundNumber??0}</h2></div><span className="state-pill">{snapshot?.state??'LOADING'}</span></div><div className="admin-expression">{snapshot?.prompt||'Preparing…'}</div><div className="answer-preview"><span>Answer</span><strong>{snapshot?.answer??'Hidden until reveal'}</strong></div><div className="round-stats"><div><b>{seconds}s</b><span>Phase time</span></div><div><b>{snapshot?.answersReceived??0}</b><span>Answers</span></div><div><b>{snapshot?.difficulty??'—'}</b><span>Difficulty</span></div><div><b>{snapshot?.specialEvent??'—'}</b><span>Event</span></div></div></motion.div>
      <div className="panel controls"><div className="panel-title"><div><span>GAME ENGINE</span><h2>Session controls</h2></div></div><div className="control-grid"><button className="button primary" onClick={()=>action('start')} disabled={!!busy}><Play/>Start</button><button className="button" onClick={()=>action('pause')}><Pause/>Pause</button><button className="button" onClick={()=>action('resume')}><RotateCcw/>Resume</button><button className="button" onClick={()=>action('skip')}><SkipForward/>Skip</button><button className="button danger-button" onClick={()=>confirm('End the current session?')&&action('stop')}><CircleStop/>End session</button></div><div className="engine-note"><Zap/><div><b>Server-authoritative engine</b><p>Reloading OBS or this dashboard never resets the active round.</p></div></div></div>
      <div className="panel leaderboard-panel"><div className="panel-title"><div><span>SESSION PULSE</span><h2>Top players</h2></div><a href="/leaderboard">View all</a></div>{snapshot?.leaderboard.slice(0,6).map((p,i)=><div className="admin-rank" key={p.playerId}><span>{i+1}</span><div><b>{p.displayName}</b><small>Lv. {p.level} · {p.levelName}</small></div><strong>{p.xp.toLocaleString()} XP</strong></div>)}</div>
      <div className="panel connection-panel"><div className="panel-title"><div><span>CHAT PROVIDER</span><h2>{snapshot?.connectionStatus.replaceAll('_',' ')}</h2></div><span className="big-signal"><Wifi/></span></div><p>{snapshot?.demoMode?'Mock players are using the exact production answer pipeline.':'Official YouTube API connection status.'}</p><div className="quota"><span>API mode</span><b>{snapshot?.demoMode?'No quota used':'Official list fallback'}</b></div></div>
    </section><GameManager/>
  </AdminLayout>}

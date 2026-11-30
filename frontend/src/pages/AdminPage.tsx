import { useState } from 'react'
import { motion } from 'framer-motion'
import { CircleStop,Clock3,Pause,Play,RotateCcw,SkipForward,Wifi,WifiOff,Zap } from 'lucide-react'
import { AdminLayout } from '../components/AdminLayout'
import { useGameState } from '../hooks/useGameState'
import { useCountdown } from '../hooks/useCountdown'
import { gameAction } from '../lib/api'

export function AdminPage(){const {snapshot,connected}=useGameState();const {seconds}=useCountdown(snapshot);const [busy,setBusy]=useState('');
  const action=async(name:string)=>{setBusy(name);try{await gameAction(name)}finally{setBusy('')}}
  return <AdminLayout title="Control room" subtitle="Run the show from one calm, authoritative console.">
    <div className="status-ribbon"><span className={connected?'ok':'bad'}>{connected?<Wifi/>:<WifiOff/>}{connected?'Realtime connected':'Reconnecting'}</span><span><i/>Mode: {snapshot?.demoMode?'DEMO':'YOUTUBE'}</span><span><Clock3/>Server clock synced</span></div>
    <section className="dashboard-grid"><motion.div className="panel current-round" initial={{opacity:0,y:10}} animate={{opacity:1,y:0}}><div className="panel-title"><div><span>CURRENT ROUND</span><h2>Challenge #{snapshot?.roundNumber??0}</h2></div><span className="state-pill">{snapshot?.state??'LOADING'}</span></div><div className="admin-expression">{snapshot?.prompt||'Preparing…'}</div><div className="answer-preview"><span>Answer</span><strong>{snapshot?.answer??'Hidden until reveal'}</strong></div><div className="round-stats"><div><b>{seconds}s</b><span>Phase time</span></div><div><b>{snapshot?.answersReceived??0}</b><span>Answers</span></div><div><b>{snapshot?.difficulty??'—'}</b><span>Difficulty</span></div><div><b>{snapshot?.specialEvent??'—'}</b><span>Event</span></div></div></motion.div>
      <div className="panel controls"><div className="panel-title"><div><span>GAME ENGINE</span><h2>Session controls</h2></div></div><div className="control-grid"><button className="button primary" onClick={()=>action('start')} disabled={!!busy}><Play/>Start</button><button className="button" onClick={()=>action('pause')}><Pause/>Pause</button><button className="button" onClick={()=>action('resume')}><RotateCcw/>Resume</button><button className="button" onClick={()=>action('skip')}><SkipForward/>Skip</button><button className="button danger-button" onClick={()=>confirm('End the current session?')&&action('stop')}><CircleStop/>End session</button></div><div className="engine-note"><Zap/><div><b>Server-authoritative engine</b><p>Reloading OBS or this dashboard never resets the active round.</p></div></div></div>
      <div className="panel leaderboard-panel"><div className="panel-title"><div><span>SESSION PULSE</span><h2>Top players</h2></div><a href="/leaderboard">View all</a></div>{snapshot?.leaderboard.slice(0,6).map((p,i)=><div className="admin-rank" key={p.playerId}><span>{i+1}</span><div><b>{p.displayName}</b><small>Lv. {p.level} · {p.levelName}</small></div><strong>{p.xp.toLocaleString()} XP</strong></div>)}</div>
      <div className="panel connection-panel"><div className="panel-title"><div><span>CHAT PROVIDER</span><h2>{snapshot?.connectionStatus.replaceAll('_',' ')}</h2></div><span className="big-signal"><Wifi/></span></div><p>{snapshot?.demoMode?'Mock players are using the exact production answer pipeline.':'Official YouTube API connection status.'}</p><div className="quota"><span>API mode</span><b>{snapshot?.demoMode?'No quota used':'Official list fallback'}</b></div></div>
    </section>
  </AdminLayout>}

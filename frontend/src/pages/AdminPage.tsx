import { useEffect,useState } from 'react'
import { motion } from 'framer-motion'
import { Check,CircleStop,Clock3,Eye,Flag,FunctionSquare,Layers3,Pause,Play,Plus,RotateCcw,Save,Shirt,SkipForward,UserRoundSearch,Wifi,WifiOff,Youtube,Zap,Volume2,VolumeX } from 'lucide-react'
import { AdminLayout } from '../components/AdminLayout'
import { useGameState } from '../hooks/useGameState'
import { useCountdown } from '../hooks/useCountdown'
import { connectYouTube,disconnectYouTube,gameAction,getAdminCurrent,getGameManager,getRuntimeSettings,getYouTubeBroadcasts,getYouTubeStatus,playGame,reconnectYouTube,saveRuntimeSettings,selectYouTubeBroadcast,type YouTubeBroadcast } from '../lib/api'
import type { GameMode,RuntimeSettings } from '../lib/types'

const modes=[
  {mode:'MATH_CHALLENGE' as GameMode,title:'MATH CHALLENGE',copy:'Operazioni matematiche generate automaticamente.',Icon:FunctionSquare,preview:'29 − 3 × 6'},
  {mode:'GUESS_THE_FLAG' as GameMode,title:'GUESS THE FLAG',copy:'Indovina la nazione osservando la bandiera.',Icon:Flag,preview:'🌍'},
  {mode:'GUESS_THE_CAREER' as GameMode,title:'GUESS THE CAREER',copy:'Indovina il calciatore dalla carriera.',Icon:Layers3,preview:'CLUB → CLUB'},
  {mode:'GUESS_THE_PLAYER' as GameMode,title:'GUESS THE PLAYER',copy:'Indovina il calciatore dalla fotografia.',Icon:UserRoundSearch,preview:'PLAYER'},
  {mode:'GUESS_THE_CLUB' as GameMode,title:'GUESS THE CLUB',copy:'Indovina la squadra osservando lo stemma.',Icon:Shirt,preview:'CLUB'}
]

export function AdminPage(){
  const {snapshot,connected,answerFeed}=useGameState();const {seconds}=useCountdown(snapshot)
  const [selected,setSelected]=useState<GameMode>('MATH_CHALLENGE'),[counts,setCounts]=useState<Record<string,number>>({}),[settings,setSettings]=useState<RuntimeSettings|null>(null)
  const [correctAnswer,setCorrectAnswer]=useState<string|null>(null),[busy,setBusy]=useState(''),[abortCurrent,setAbortCurrent]=useState(false),[youtube,setYoutube]=useState<Record<string,unknown>>({})
  const [broadcasts,setBroadcasts]=useState<YouTubeBroadcast[]>([]),[liveChatId,setLiveChatId]=useState('')
  const refreshYouTube=()=>getYouTubeStatus().then(value=>{setYoutube(value);if(value.authorized)getYouTubeBroadcasts().then(setBroadcasts)})
  useEffect(()=>{getGameManager().then(c=>{setCounts(c.availableQuestions);setSelected(c.activeModes[0]??'MATH_CHALLENGE')});getRuntimeSettings().then(setSettings);refreshYouTube()},[])
  useEffect(()=>{if(snapshot)getAdminCurrent().then(v=>setCorrectAnswer(v.correctAnswer)).catch(()=>{})},[snapshot?.version])
  const action=async(name:string)=>{setBusy(name);try{await gameAction(name)}finally{setBusy('')}}
  const play=async()=>{setBusy('play');try{await playGame(selected,abortCurrent)}finally{setBusy('')}}
  const save=async()=>{if(!settings)return;setBusy('settings');try{setSettings(await saveRuntimeSettings(settings))}finally{setBusy('')}}
  const active=snapshot&&snapshot.state!=='WAITING'
  return <AdminLayout title="Dashboard live" subtitle="Scegli una modalità, premi PLAY e controlla tutta la diretta da qui.">
    <div className="status-ribbon"><span className={connected?'ok':'bad'}>{connected?<Wifi/>:<WifiOff/>}{connected?'WebSocket connesso':'Riconnessione WebSocket'}</span><span><i/>Ambiente: {snapshot?.demoMode?'DEMO':'LIVE'}</span><span><Clock3/>Motore: {snapshot?.state??'CARICAMENTO'}</span><span><Youtube/>YouTube: {snapshot?.connectionStatus.replaceAll('_',' ')}</span></div>

    <section className="director-grid">
      <div className="panel live-preview-panel"><div className="panel-title"><div><span>ANTEPRIMA LIVE</span><h2>Overlay verticale in tempo reale</h2></div></div><div className="live-preview"><iframe src="/live" title="Anteprima live"/></div></div>
      <div className="director-side">
        <section className="panel control-deck"><div className="panel-title"><div><span>CONTROLLO SESSIONE</span><h2>{active?snapshot?.gameMode.replaceAll('_',' '):'In attesa'}</h2></div><span className="state-pill">{snapshot?.state}</span></div>
          <div className="primary-controls"><button className="director-button play" disabled={!!busy} onClick={play}><Play/>PLAY</button><button className="director-button pause" disabled={!active} onClick={()=>action(snapshot?.state==='PAUSED'?'resume':'pause')}>{snapshot?.state==='PAUSED'?<RotateCcw/>:<Pause/>}{snapshot?.state==='PAUSED'?'RIPRENDI':'PAUSA'}</button><button className="director-button stop" disabled={!active} onClick={()=>confirm('Terminare la sessione di gioco? La diretta OBS non verrà interrotta.')&&action('stop')}><CircleStop/>STOP</button></div>
          <label className="abort-toggle"><input type="checkbox" checked={abortCurrent} onChange={e=>setAbortCurrent(e.target.checked)}/> Annulla immediatamente il round precedente quando premo PLAY</label>
          <div className="secondary-controls"><button onClick={()=>action('skip')}><SkipForward/>Prossima domanda</button><button onClick={()=>action('reveal')}><Eye/>Mostra soluzione</button><button onClick={()=>action('extra')}><Plus/>Aggiungi 10 secondi</button><button onClick={()=>action('double')}><Zap/>Punti doppi</button><button onClick={()=>settings&&setSettings({...settings,audioEnabled:!settings.audioEnabled})}>{settings?.audioEnabled?<Volume2/>:<VolumeX/>}Audio</button></div>
        </section>
        <motion.section className="panel current-compact" initial={{opacity:0,y:10}} animate={{opacity:1,y:0}}><div className="panel-title"><div><span>DOMANDA CORRENTE</span><h2>Round #{snapshot?.roundNumber??0}</h2></div><strong className="countdown-admin">{seconds}s</strong></div><div className="compact-question">{snapshot?.prompt||'Premi PLAY per iniziare'}</div><div className="admin-secret"><span>Soluzione amministratore</span><strong>{correctAnswer??'—'}</strong></div><div className="round-stats"><div><b>{snapshot?.answersReceived??0}</b><span>Risposte</span></div><div><b>{new Set(answerFeed.map(a=>a.playerId)).size}</b><span>Giocatori</span></div><div><b>{snapshot?.difficulty??'—'}</b><span>Difficoltà</span></div><div><b>{snapshot?.specialEvent??'—'}</b><span>Bonus</span></div></div></motion.section>
      </div>
    </section>

    <section className="panel manual-modes" id="modalita"><div className="manager-head"><div><span>MODALITÀ DI GIOCO</span><h2>Seleziona un solo gioco</h2><p>La selezione non avvia il motore. Dopo aver scelto premi PLAY.</p></div><strong>{modes.find(m=>m.mode===selected)?.title}</strong></div><div className="single-mode-grid">{modes.map(({mode,title,copy,Icon,preview})=><button key={mode} className={`single-mode-card ${selected===mode?'selected':''}`} onClick={()=>setSelected(mode)}><span className="selection-mark">{selected===mode&&<Check/>}</span><Icon/><b>{title}</b><small>{copy}</small><em>{counts[mode]>1000000?'∞':(counts[mode]??0).toLocaleString('it-IT')} contenuti</em><div>{preview}</div></button>)}</div></section>

    <section className="operations-grid">
      <div className="panel answer-stream"><div className="panel-title"><div><span>RISPOSTE LIVE</span><h2>Ultime interazioni</h2></div></div>{answerFeed.length===0?<p className="empty-row">In attesa delle prime risposte…</p>:answerFeed.slice(0,8).map(a=><div className={`answer-line ${a.correct?'correct':'wrong'}`} key={a.sequence}>{a.profileImageUrl?<img src={a.profileImageUrl} alt="" referrerPolicy="no-referrer"/>:<span className="avatar-fallback">{a.displayName.slice(0,1)}</span>}<div><b>{a.displayName}</b><small>{a.text}</small></div><strong>{a.correct?`✓ +${a.points}`:'✕ 0'}</strong></div>)}</div>
      <div className="panel leaderboard-panel"><div className="panel-title"><div><span>CLASSIFICA LIVE</span><h2>Top {settings?.leaderboardSize??5}</h2></div></div>{snapshot?.leaderboard.map((p,i)=><motion.div layout className="admin-rank" key={p.playerId}><span>{i+1}</span>{p.profileImageUrl?<img className="rank-avatar" src={p.profileImageUrl} alt=""/>:<span className="rank-avatar fallback">{p.displayName.slice(0,1)}</span>}<div><b>{p.displayName}</b><small>Serie {p.streak} · Livello {p.level}</small></div><motion.strong key={p.xp} initial={{scale:1.35,color:'#5cff9a'}} animate={{scale:1,color:'#ffc25b'}}>{p.xp} pt</motion.strong></motion.div>)}</div>
      <div className="panel connection-panel" id="youtube"><div className="panel-title"><div><span>YOUTUBE</span><h2>Connessione ufficiale</h2></div><Youtube/></div><p>Configurazione: <b>{youtube.configured?'PRONTA':'CREDENZIALI MANCANTI'}</b><br/>Account: <b>{youtube.authorized?'COLLEGATO':'NON COLLEGATO'}</b><br/>Chat: <b>{String(youtube.connection??snapshot?.connectionStatus??'DISCONNESSA')}</b></p><p>La connessione resta attiva quando cambi gioco.</p>{broadcasts.length>0&&<div className="youtube-selector"><select value={liveChatId} onChange={e=>setLiveChatId(e.target.value)}><option value="">Seleziona una diretta attiva</option>{broadcasts.map(b=><option value={b.liveChatId} key={b.id}>{b.title}</option>)}</select><button className="button" disabled={!liveChatId} onClick={()=>selectYouTubeBroadcast(liveChatId)}>Usa questa live</button></div>}<div className="youtube-actions"><button className="button primary" onClick={()=>connectYouTube()}><Youtube/>Collega</button><button className="button" onClick={()=>reconnectYouTube().then(refreshYouTube)}><RotateCcw/>Riconnetti</button><button className="button danger-button" onClick={()=>confirm('Scollegare YouTube?')&&disconnectYouTube().then(refreshYouTube)}>Disconnetti</button></div></div>
    </section>

    {settings&&<section className="panel quick-settings"><div className="panel-title"><div><span>IMPOSTAZIONI ROUND E PUNTI</span><h2>Configurazione immediata</h2></div><button className="button primary" onClick={save} disabled={busy==='settings'}><Save/>Salva</button></div><div className="settings-fields">{([['countdownSeconds','Countdown'],['graceSeconds','Tolleranza latenza'],['revealSeconds','Visualizzazione soluzione'],['firstPoints','Punti 1°'],['secondPoints','Punti 2°'],['thirdPoints','Punti 3°'],['otherPoints','Punti altri'],['leaderboardSize','Giocatori mostrati']] as const).map(([key,label])=><label key={key}><span>{label}</span><input type="number" value={settings[key]} onChange={e=>setSettings({...settings,[key]:Number(e.target.value)})}/></label>)}<label><span>Difficoltà</span><select value={settings.difficulty} onChange={e=>setSettings({...settings,difficulty:e.target.value})}><option>EASY</option><option>MEDIUM</option><option>HARD</option><option>EXPERT</option></select></label><label className="check-setting"><input type="checkbox" checked={settings.showWrongAnswers} onChange={e=>setSettings({...settings,showWrongAnswers:e.target.checked})}/> Mostra risposte sbagliate</label><label className="check-setting"><input type="checkbox" checked={settings.showProfileImages} onChange={e=>setSettings({...settings,showProfileImages:e.target.checked})}/> Mostra fotografie profilo</label></div></section>}
  </AdminLayout>
}

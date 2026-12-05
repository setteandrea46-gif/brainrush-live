import { AnimatePresence,motion } from 'framer-motion'
import { useLayoutEffect,useRef,useState,type CSSProperties,type ReactNode } from 'react'
import { Crown,MessageCircle,Radio,Signal,SignalZero,Sparkles,Trophy,Zap } from 'lucide-react'
import { useGameState } from '../hooks/useGameState'
import { useCountdown } from '../hooks/useCountdown'
import { useGameAudio } from '../hooks/useGameAudio'
import type { GameSnapshot } from '../lib/types'
import { bonusNames, connectionNames, difficultyNames, gameModeNames, gamePrompts, italianMathExplanation, italianMathPrompt } from '../i18n/live'

export function Expression({value}:{value:string}){return <div className="expression" aria-label={value}>{value.split(/([+×÷−=])/).map((part,i)=><span className={/[+×÷−=]/.test(part)?'operator':''} key={i}>{part}</span>)}</div>}
const italianPhaseTitles: Record<string, string> = {
  REVEAL: 'Tempo scaduto', WINNER: 'Vincitore del turno', GRACE_PERIOD: 'Ultime risposte',
  PAUSED: 'Gioco in pausa', WAITING: 'In attesa',
}
export function phaseTitle(state: string) { return italianPhaseTitles[state] ?? gamePrompts.MATH_CHALLENGE }
const countryNames = typeof Intl.DisplayNames === 'function' ? new Intl.DisplayNames('it', {type:'region'}) : null
type CareerRow={club:string;officialClub?:string;startYear?:number;endYear?:number;loan?:boolean;crest?:string|null}

function ContentCanvas({snapshot,revealed}:{snapshot:GameSnapshot;revealed:boolean}){
  let content:Record<string,unknown>={};try{content=JSON.parse(snapshot.contentJson||'{}')}catch{content={}}
  if(snapshot.gameMode==='MATH_CHALLENGE')return <><Expression value={italianMathPrompt(snapshot.prompt)||'Preparati'}/><div className={`answer-slot ${revealed?'revealed':''}`}><span>=</span><strong>{revealed?snapshot.answer:'?'}</strong></div></>
  if(snapshot.gameMode==='GUESS_THE_CAREER'){
    const entries=(content.entries as CareerRow[]|undefined)??[]
    return <div className={`career-canvas ${entries.length>10?'long-career':''}`}><div className="career-grid">{entries.map((entry,index)=><div className="career-row" key={`${entry.club}-${index}`}>{entry.crest?<img src={entry.crest} alt=""/>:<span className="club-fallback">{entry.club.slice(0,2).toUpperCase()}</span>}<div><b>{entry.club}</b><small>{entry.startYear??'?'}–{entry.endYear??'oggi'}{entry.loan?' · prestito':''}</small></div></div>)}</div><strong className="game-question">{gamePrompts[snapshot.gameMode]}</strong>{revealed&&<div className="text-reveal">{snapshot.answer}</div>}</div>
  }
  const iso = typeof content.iso2 === 'string' ? content.iso2.toUpperCase() : ''
  const displayAnswer = revealed && snapshot.gameMode === 'GUESS_THE_FLAG' && /^[A-Z]{2}$/.test(iso)
    ? countryNames?.of(iso) || snapshot.answer : snapshot.answer
  return <div className="visual-canvas">{snapshot.assetPath?<motion.img key={snapshot.assetPath} src={snapshot.assetPath} alt="Indizio fotografico" initial={{opacity:0,scale:.92}} animate={{opacity:1,scale:1}}/>:<div className="missing-visual">Immagine non disponibile</div>}<strong className="game-question">{gamePrompts[snapshot.gameMode]}</strong>{revealed&&<div className="text-reveal">{displayAnswer}</div>}</div>
}

type RenderMetrics={viewportWidth:number;viewportHeight:number;devicePixelRatio:number;canvasWidth:number;canvasHeight:number;scale:number;scaleX:number;scaleY:number;questionWidth:number;questionHeight:number}
const emptyMetrics:RenderMetrics={viewportWidth:0,viewportHeight:0,devicePixelRatio:1,canvasWidth:1080,canvasHeight:1920,scale:1,scaleX:1,scaleY:1,questionWidth:0,questionHeight:0}
export const calculateTikTokScale=(viewportWidth:number,viewportHeight:number)=>Math.min(viewportWidth/1080,viewportHeight/1920)
export const calculateTikTokTransform=(viewportWidth:number,viewportHeight:number)=>{
  const scale=calculateTikTokScale(viewportWidth,viewportHeight)
  // TikTok LIVE Studio 1.40 constrains its hidden 1080x1920 Chromium window to
  // the Windows work-area height (typically 816px). Fill that capture surface;
  // the scene applies the inverse vertical stretch and restores the 9:16 image.
  const studioConstrained=viewportWidth>=900&&viewportHeight<1200&&viewportWidth/viewportHeight>1
  return studioConstrained?{scale,scaleX:viewportWidth/1080,scaleY:viewportHeight/1920}:{scale,scaleX:scale,scaleY:scale}
}

export function TikTokRenderShell({children,studio=true}:{children:ReactNode;studio?:boolean}){
  const host=useRef<HTMLDivElement>(null),canvas=useRef<HTMLDivElement>(null),[metrics,setMetrics]=useState<RenderMetrics>(emptyMetrics)
  const diagnostic=new URLSearchParams(location.search).get('debug')==='layout'
  useLayoutEffect(()=>{
    const measure=()=>{
      const viewportWidth=document.documentElement.clientWidth||window.innerWidth,viewportHeight=document.documentElement.clientHeight||window.innerHeight
      const uniform = calculateTikTokScale(viewportWidth,viewportHeight)
      const transform=studio?calculateTikTokTransform(viewportWidth,viewportHeight):{scale:uniform,scaleX:uniform,scaleY:uniform}
      const question=canvas.current?.querySelector('.question-card')?.getBoundingClientRect()
      setMetrics({viewportWidth,viewportHeight,devicePixelRatio:window.devicePixelRatio||1,canvasWidth:1080,canvasHeight:1920,...transform,questionWidth:question?question.width/transform.scaleX:0,questionHeight:question?question.height/transform.scaleY:0})
    }
    measure();const observer=new ResizeObserver(measure),mutations=new MutationObserver(()=>requestAnimationFrame(measure));if(host.current)observer.observe(host.current);if(canvas.current){observer.observe(canvas.current);mutations.observe(canvas.current,{childList:true,subtree:true})}window.addEventListener('resize',measure)
    return()=>{observer.disconnect();mutations.disconnect();window.removeEventListener('resize',measure)}
  },[studio])
  const style={'--tiktok-scale-x':String(metrics.scaleX),'--tiktok-scale-y':String(metrics.scaleY)} as CSSProperties
  return <div ref={host} className="tiktok-render-host" style={style}><div ref={canvas} className="tiktok-render-canvas">{children}</div>{diagnostic&&<aside className="render-diagnostics" data-testid="render-diagnostics"><b>DIAGNOSTICA TIKTOK</b><span>Viewport: {metrics.viewportWidth} × {metrics.viewportHeight}</span><span>DPR: {metrics.devicePixelRatio}</span><span>Canvas: {metrics.canvasWidth} × {metrics.canvasHeight}</span><span>Scala: {metrics.scaleX.toFixed(4)} × {metrics.scaleY.toFixed(4)}</span><span>Domanda: {Math.round(metrics.questionWidth)} × {Math.round(metrics.questionHeight)}</span></aside>}</div>
}

export function LiveOverlay(){
  const {snapshot,connected,answerFeed}=useGameState()
  const {seconds,progress}=useCountdown(snapshot)
  const params=new URLSearchParams(location.search)
  const tiktokOutput=params.get('output')==='tiktok'
  const mobileQuery='(max-width: 700px)'
  const [mobile,setMobile]=useState(()=>window.matchMedia?.(mobileQuery).matches??false)
  const [audioStatus,setAudioStatus]=useState('')
  const [ambience,setAmbience]=useState(false)
  const audio=useGameAudio(snapshot,seconds,answerFeed[0],ambience)
  useLayoutEffect(()=>{
    const query=window.matchMedia?.(mobileQuery)
    const update=()=>setMobile(query?.matches??false)
    query?.addEventListener?.('change',update)
    return ()=>query?.removeEventListener?.('change',update)
  },[])
  if(params.get('audio')==='setup')return <main lang="it" className="sound-check">
    <h1>Audio di BrainRush</h1>
    <p>Premi il pulsante per attivare e ascoltare gli effetti del gioco in questo browser.</p>
    <button className="button primary" disabled={!snapshot || audio.volume <= 0} onClick={async()=>{
      if(await audio.unlock()){audio.test();setAudioStatus('Audio attivo in questo browser. Verifica che il mixer di TikTok rilevi i suoni.')}
      else setAudioStatus('Il browser non ha attivato l’audio.')
    }}>Attiva e prova l’audio</button>
    <label className="sound-check-option"><input type="checkbox" checked={ambience} disabled={!audioStatus.startsWith('Audio attivo')} onChange={event=>setAmbience(event.target.checked)}/> Sottofondo sintetico durante il gioco</label>
    {snapshot&&audio.volume<=0&&<p>L’audio del gioco è disattivato nelle impostazioni.</p>}
    <p role="status">{audioStatus}</p>
  </main>
  if(!snapshot){const loader=<div className="live-stage"><div className="live-loader"><span/>Connessione a BrainRush…</div></div>;return tiktokOutput||mobile?<TikTokRenderShell studio={tiktokOutput}>{loader}</TikTokRenderShell>:loader}
  const revealed=Boolean(snapshot.answer);const danger=snapshot.state==='COUNTDOWN'&&seconds<=10;const critical=snapshot.state==='COUNTDOWN'&&seconds<=5
  const stage=<div className={`live-stage event-${snapshot.specialEvent.toLowerCase()} mode-${snapshot.gameMode.toLowerCase()} ${snapshot.overlaySettings.safeAreaBottom>=250?'tiktok-safe':''}`} style={tiktokOutput||mobile?undefined:{paddingTop:snapshot.overlaySettings.safeAreaTop,paddingBottom:snapshot.overlaySettings.safeAreaBottom}}>
    <div className="ambient ambient-one"/><div className="ambient ambient-two"/><div className="noise"/>
    <header className="live-header">
      <div className="live-brand"><span className="brand-icon"><Zap fill="currentColor"/></span><div><b>BRAINRUSH</b><small>QUIZ IN DIRETTA</small></div></div>
      <div className="live-status">{snapshot.demoMode?<><span className="demo-dot"/>MODALITÀ DEMO</>:<><Radio size={17}/>DIRETTA</>}</div>
    </header>
    <main className="challenge">
      <motion.div key={snapshot.roundNumber} initial={{opacity:0,y:-20}} animate={{opacity:1,y:0}} className="challenge-meta"><span>{gameModeNames[snapshot.gameMode]} · #{String(snapshot.roundNumber).padStart(4,'0')}</span><span className="difficulty">{difficultyNames[snapshot.difficulty]??snapshot.difficulty}</span></motion.div>
      <AnimatePresence mode="wait"><motion.div key={`${snapshot.roundNumber}-${snapshot.state}`} className={`question-card ${revealed?'is-revealed':''}`} initial={{opacity:0,scale:.97}} animate={{opacity:1,scale:1}} exit={{opacity:0,scale:1.02}} transition={{duration:.35}}>
        <div className="card-glint"/><p className="phase-title">{italianPhaseTitles[snapshot.state]??(snapshot.gameMode==='MATH_CHALLENGE'?gamePrompts.MATH_CHALLENGE:'Osserva l’indizio')}</p>
        <ContentCanvas snapshot={snapshot} revealed={revealed}/>
        {revealed&&snapshot.explanation&&<motion.p className="explanation" initial={{opacity:0,y:10}} animate={{opacity:1,y:0}}>{snapshot.gameMode==='MATH_CHALLENGE'?italianMathExplanation(snapshot.explanation):snapshot.explanation.replace('Capital:','Capitale:')}</motion.p>}
      </motion.div></AnimatePresence>
      <section className={`timer-panel ${danger?'danger':''} ${critical?'critical':''}`}>
        <div className="timer-copy"><span>TEMPO RIMASTO</span><strong>{snapshot.state==='COUNTDOWN'?`${seconds}s`:snapshot.state==='REVEAL'?'SOLUZIONE':'—'}</strong></div>
        <div className="timer-track"><motion.div className="timer-fill" animate={{width:`${progress*100}%`}} transition={{duration:.1,ease:'linear'}}/><div className="timer-shine"/></div>
        <div className="ticks">{Array.from({length:12},(_,i)=><i key={i}/>)}</div>
      </section>
      <div className="chat-cta"><MessageCircle/><div><span>SCRIVI LA RISPOSTA</span><strong>IN CHAT</strong></div><Sparkles className="cta-spark"/></div>
      <div className="feedback-zone"><div className="answer-popups"><AnimatePresence>{answerFeed.slice(0,4).map(a=><motion.div key={a.sequence} className={`answer-popup ${a.correct?`correct place-${a.rank}`:'wrong'}`} initial={{opacity:0,x:80,scale:.9}} animate={{opacity:1,x:0,scale:1}} exit={{opacity:0,x:60}}>{a.profileImageUrl?<img src={a.profileImageUrl} alt="" referrerPolicy="no-referrer"/>:<span>{a.displayName.slice(0,1)}</span>}<b>{a.displayName}</b><strong>{a.correct?`✓ +${a.points}`:'✕'}</strong></motion.div>)}</AnimatePresence>{answerFeed.length>4&&<div className="answer-overflow">+{answerFeed.length-4} ALTRI GIOCATORI</div>}</div></div>
    </main>
    <footer className="live-footer">
      {snapshot.overlaySettings.showTopThree&&<div className="podium glass"><div className="panel-label"><Trophy size={16}/>CLASSIFICA</div>{snapshot.leaderboard.slice(0,5).map((p,index)=><motion.div layout className="rank-row live-rank-row" key={p.playerId}><span className={`rank rank-${index+1}`}>{index+1}</span>{p.profileImageUrl?<img className="live-rank-avatar" src={p.profileImageUrl} alt="" referrerPolicy="no-referrer"/>:<span className="live-rank-avatar fallback">{p.displayName.slice(0,1)}</span>}<b>{p.displayName}</b><motion.strong key={p.xp} initial={{scale:1.4}} animate={{scale:1}}>{p.xp.toLocaleString('it-IT')} PT</motion.strong></motion.div>)}{snapshot.leaderboard.length===0&&<p className="empty-row">In attesa dei giocatori…</p>}</div>}
      <div className="footer-grid">
        {snapshot.overlaySettings.showLastWinner&&<div className="mini-card glass"><Crown/><span>ULTIMO VINCITORE</span><strong>{snapshot.winner?.displayName??'—'}</strong></div>}
        {snapshot.overlaySettings.showBonus&&<div className="mini-card glass"><Zap/><span>BONUS DEL TURNO</span><strong>{bonusNames[snapshot.specialEvent]??snapshot.specialEvent}</strong></div>}
        {snapshot.overlaySettings.showAnswerCount&&<div className="mini-card glass"><MessageCircle/><span>RISPOSTE</span><strong>{snapshot.answersReceived}</strong></div>}
      </div>
      <div className="connection-strip">{connected?<Signal/>:<SignalZero/>}<span>{connectionNames[snapshot.connectionStatus]??(connected?'Connesso':'In attesa di connessione')}</span>{!snapshot.competitive&&<b>MODALITÀ NON COMPETITIVA</b>}</div>
    </footer>
  </div>;return tiktokOutput||mobile?<TikTokRenderShell studio={tiktokOutput}>{stage}</TikTokRenderShell>:stage
}

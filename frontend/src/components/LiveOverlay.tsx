import { AnimatePresence,motion } from 'framer-motion'
import { useLayoutEffect,useRef,useState,type CSSProperties,type ReactNode } from 'react'
import { Crown,MessageCircle,Radio,Signal,SignalZero,Sparkles,Trophy,Zap } from 'lucide-react'
import { useGameState } from '../hooks/useGameState'
import { useCountdown } from '../hooks/useCountdown'
import { useGameAudio } from '../hooks/useGameAudio'
import type { GameMode,GameSnapshot } from '../lib/types'

export function Expression({value}:{value:string}){return <div className="expression" aria-label={value}>{value.split(/([+×÷−=])/).map((part,i)=><span className={/[+×÷−=]/.test(part)?'operator':''} key={i}>{part}</span>)}</div>}
export function phaseTitle(state:string){if(state==='REVEAL')return 'TIME IS UP';if(state==='WINNER')return 'ROUND WINNER';if(state==='GRACE_PERIOD')return 'FINAL ANSWERS';if(state==='PAUSED')return 'GAME PAUSED';return 'SOLVE IT'}
const modeNames:Record<GameMode,string>={MATH_CHALLENGE:'MATH CHALLENGE',GUESS_THE_FLAG:'GUESS THE COUNTRY',GUESS_THE_CAREER:'CAREER CHALLENGE',GUESS_THE_PLAYER:'GUESS THE PLAYER',GUESS_THE_CLUB:'GUESS THE CLUB'}
type CareerRow={club:string;officialClub?:string;startYear?:number;endYear?:number;loan?:boolean;crest?:string|null}

function ContentCanvas({snapshot,revealed}:{snapshot:GameSnapshot;revealed:boolean}){
  let content:Record<string,unknown>={};try{content=JSON.parse(snapshot.contentJson||'{}')}catch{content={}}
  if(snapshot.gameMode==='MATH_CHALLENGE')return <><Expression value={snapshot.prompt||'GET READY'}/><div className={`answer-slot ${revealed?'revealed':''}`}><span>=</span><strong>{revealed?snapshot.answer:'?'}</strong></div></>
  if(snapshot.gameMode==='GUESS_THE_CAREER'){
    const entries=(content.entries as CareerRow[]|undefined)??[]
    return <div className={`career-canvas ${entries.length>10?'long-career':''}`}><div className="career-grid">{entries.map((entry,index)=><div className="career-row" key={`${entry.club}-${index}`}>{entry.crest?<img src={entry.crest} alt=""/>:<span className="club-fallback">{entry.club.slice(0,2).toUpperCase()}</span>}<div><b>{entry.club}</b><small>{entry.startYear??'?'}–{entry.endYear??'NOW'}{entry.loan?' · LOAN':''}</small></div></div>)}</div><strong className="game-question">{snapshot.prompt}</strong>{revealed&&<div className="text-reveal">{snapshot.answer}</div>}</div>
  }
  return <div className="visual-canvas">{snapshot.assetPath?<motion.img key={snapshot.assetPath} src={snapshot.assetPath} alt="Game visual" initial={{opacity:0,scale:.92}} animate={{opacity:1,scale:1}}/>:<div className="missing-visual">ASSET UNAVAILABLE</div>}<strong className="game-question">{snapshot.prompt}</strong>{revealed&&<div className="text-reveal">{snapshot.answer}</div>}</div>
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

export function TikTokRenderShell({children}:{children:ReactNode}){
  const host=useRef<HTMLDivElement>(null),canvas=useRef<HTMLDivElement>(null),[metrics,setMetrics]=useState<RenderMetrics>(emptyMetrics)
  const diagnostic=new URLSearchParams(location.search).get('debug')==='layout'
  useLayoutEffect(()=>{
    const measure=()=>{
      const viewportWidth=document.documentElement.clientWidth||window.innerWidth,viewportHeight=document.documentElement.clientHeight||window.innerHeight
      const transform=calculateTikTokTransform(viewportWidth,viewportHeight),question=canvas.current?.querySelector('.question-card')?.getBoundingClientRect()
      setMetrics({viewportWidth,viewportHeight,devicePixelRatio:window.devicePixelRatio||1,canvasWidth:1080,canvasHeight:1920,...transform,questionWidth:question?question.width/transform.scaleX:0,questionHeight:question?question.height/transform.scaleY:0})
    }
    measure();const observer=new ResizeObserver(measure),mutations=new MutationObserver(()=>requestAnimationFrame(measure));if(host.current)observer.observe(host.current);if(canvas.current){observer.observe(canvas.current);mutations.observe(canvas.current,{childList:true,subtree:true})}window.addEventListener('resize',measure)
    return()=>{observer.disconnect();mutations.disconnect();window.removeEventListener('resize',measure)}
  },[])
  const style={'--tiktok-scale-x':String(metrics.scaleX),'--tiktok-scale-y':String(metrics.scaleY)} as CSSProperties
  return <div ref={host} className="tiktok-render-host" style={style}><div ref={canvas} className="tiktok-render-canvas">{children}</div>{diagnostic&&<aside className="render-diagnostics" data-testid="render-diagnostics"><b>TIKTOK OUTPUT DIAGNOSTICS</b><span>Viewport: {metrics.viewportWidth} × {metrics.viewportHeight}</span><span>DPR: {metrics.devicePixelRatio}</span><span>Canvas: {metrics.canvasWidth} × {metrics.canvasHeight}</span><span>Scale: {metrics.scaleX.toFixed(4)} × {metrics.scaleY.toFixed(4)}</span><span>Question: {Math.round(metrics.questionWidth)} × {Math.round(metrics.questionHeight)}</span></aside>}</div>
}

export function LiveOverlay(){
  const {snapshot,connected,answerFeed}=useGameState();const {seconds,progress}=useCountdown(snapshot);useGameAudio(snapshot,seconds)
  const tiktokOutput=new URLSearchParams(location.search).get('output')==='tiktok'
  if(!snapshot){const loader=<div className="live-stage"><div className="live-loader"><span/>Connecting to BrainRush…</div></div>;return tiktokOutput?<TikTokRenderShell>{loader}</TikTokRenderShell>:loader}
  const revealed=Boolean(snapshot.answer);const danger=snapshot.state==='COUNTDOWN'&&seconds<=10;const critical=snapshot.state==='COUNTDOWN'&&seconds<=5
  const stage=<div className={`live-stage event-${snapshot.specialEvent.toLowerCase()} mode-${snapshot.gameMode.toLowerCase()} ${snapshot.overlaySettings.safeAreaBottom>=250?'tiktok-safe':''}`} style={tiktokOutput?undefined:{paddingTop:snapshot.overlaySettings.safeAreaTop,paddingBottom:snapshot.overlaySettings.safeAreaBottom}}>
    <div className="ambient ambient-one"/><div className="ambient ambient-two"/><div className="noise"/>
    <header className="live-header">
      <div className="live-brand"><span className="brand-icon"><Zap fill="currentColor"/></span><div><b>BRAINRUSH</b><small>LIVE GAME SHOW</small></div></div>
      <div className="live-status">{snapshot.demoMode?<><span className="demo-dot"/>DEMO MODE</>:<><Radio size={17}/>LIVE</>}</div>
    </header>
    <main className="challenge">
      <motion.div key={snapshot.roundNumber} initial={{opacity:0,y:-20}} animate={{opacity:1,y:0}} className="challenge-meta"><span>{modeNames[snapshot.gameMode]??snapshot.gameMode} · #{String(snapshot.roundNumber).padStart(4,'0')}</span><span className="difficulty">{snapshot.difficulty}</span></motion.div>
      <AnimatePresence mode="wait"><motion.div key={`${snapshot.roundNumber}-${snapshot.state}`} className={`question-card ${revealed?'is-revealed':''}`} initial={{opacity:0,scale:.97}} animate={{opacity:1,scale:1}} exit={{opacity:0,scale:1.02}} transition={{duration:.35}}>
        <div className="card-glint"/><p className="phase-title">{snapshot.state==='QUESTION'&&snapshot.gameMode!=='MATH_CHALLENGE'?modeNames[snapshot.gameMode]:phaseTitle(snapshot.state)}</p>
        <ContentCanvas snapshot={snapshot} revealed={revealed}/>
        {revealed&&<motion.p className="explanation" initial={{opacity:0,y:10}} animate={{opacity:1,y:0}}>{snapshot.explanation}</motion.p>}
      </motion.div></AnimatePresence>
      <section className={`timer-panel ${danger?'danger':''} ${critical?'critical':''}`}>
        <div className="timer-copy"><span>TIME LEFT</span><strong>{snapshot.state==='COUNTDOWN'?`${seconds}s`:snapshot.state==='REVEAL'?'ANSWER':'—'}</strong></div>
        <div className="timer-track"><motion.div className="timer-fill" animate={{width:`${progress*100}%`}} transition={{duration:.1,ease:'linear'}}/><div className="timer-shine"/></div>
        <div className="ticks">{Array.from({length:12},(_,i)=><i key={i}/>)}</div>
      </section>
      <div className="chat-cta"><MessageCircle/><div><span>TYPE YOUR ANSWER</span><strong>IN THE CHAT</strong></div><Sparkles className="cta-spark"/></div>
      <div className="feedback-zone"><div className="answer-popups"><AnimatePresence>{answerFeed.slice(0,4).map(a=><motion.div key={a.sequence} className={`answer-popup ${a.correct?`correct place-${a.rank}`:'wrong'}`} initial={{opacity:0,x:80,scale:.9}} animate={{opacity:1,x:0,scale:1}} exit={{opacity:0,x:60}}>{a.profileImageUrl?<img src={a.profileImageUrl} alt="" referrerPolicy="no-referrer"/>:<span>{a.displayName.slice(0,1)}</span>}<b>{a.displayName}</b><strong>{a.correct?`✓ +${a.points}`:'✕'}</strong></motion.div>)}</AnimatePresence>{answerFeed.length>4&&<div className="answer-overflow">+{answerFeed.length-4} OTHER PLAYERS</div>}</div></div>
    </main>
    <footer className="live-footer">
      {snapshot.overlaySettings.showTopThree&&<div className="podium glass"><div className="panel-label"><Trophy size={16}/>TOP BRAINS</div>{snapshot.leaderboard.slice(0,5).map((p,index)=><motion.div layout className="rank-row live-rank-row" key={p.playerId}><span className={`rank rank-${index+1}`}>{index+1}</span>{p.profileImageUrl?<img className="live-rank-avatar" src={p.profileImageUrl} alt="" referrerPolicy="no-referrer"/>:<span className="live-rank-avatar fallback">{p.displayName.slice(0,1)}</span>}<b>{p.displayName}</b><motion.strong key={p.xp} initial={{scale:1.4}} animate={{scale:1}}>{p.xp.toLocaleString()} PT</motion.strong></motion.div>)}{snapshot.leaderboard.length===0&&<p className="empty-row">Waiting for the first challenger…</p>}</div>}
      <div className="footer-grid">
        {snapshot.overlaySettings.showLastWinner&&<div className="mini-card glass"><Crown/><span>LAST WINNER</span><strong>{snapshot.winner?.displayName??'—'}</strong></div>}
        {snapshot.overlaySettings.showBonus&&<div className="mini-card glass"><Zap/><span>ROUND BONUS</span><strong>{snapshot.specialEvent==='NONE'?'STANDARD':snapshot.specialEvent}</strong></div>}
        {snapshot.overlaySettings.showAnswerCount&&<div className="mini-card glass"><MessageCircle/><span>ANSWERS</span><strong>{snapshot.answersReceived}</strong></div>}
      </div>
      <div className="connection-strip">{connected?<Signal/>:<SignalZero/>}<span>{snapshot.connectionStatus.replaceAll('_',' ')}</span>{!snapshot.competitive&&<b>NON-COMPETITIVE MODE</b>}</div>
    </footer>
  </div>;return tiktokOutput?<TikTokRenderShell>{stage}</TikTokRenderShell>:stage
}

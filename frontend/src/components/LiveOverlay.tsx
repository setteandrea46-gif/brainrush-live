import { AnimatePresence,motion } from 'framer-motion'
import { Crown,MessageCircle,Radio,Signal,SignalZero,Sparkles,Trophy,Zap } from 'lucide-react'
import { useGameState } from '../hooks/useGameState'
import { useCountdown } from '../hooks/useCountdown'
import { useGameAudio } from '../hooks/useGameAudio'

export function Expression({value}:{value:string}){return <div className="expression" aria-label={value}>{value.split(/([+×÷−=])/).map((part,i)=><span className={/[+×÷−=]/.test(part)?'operator':''} key={i}>{part}</span>)}</div>}
export function phaseTitle(state:string){if(state==='REVEAL')return 'TIME IS UP';if(state==='WINNER')return 'ROUND WINNER';if(state==='GRACE_PERIOD')return 'FINAL ANSWERS';if(state==='PAUSED')return 'GAME PAUSED';return 'SOLVE IT'}

export function LiveOverlay(){
  const {snapshot,connected}=useGameState();const {seconds,progress}=useCountdown(snapshot);useGameAudio(snapshot,seconds)
  if(!snapshot)return <div className="live-stage"><div className="live-loader"><span/>Connecting to BrainRush…</div></div>
  const revealed=Boolean(snapshot.answer);const danger=snapshot.state==='COUNTDOWN'&&seconds<=3
  return <div className={`live-stage event-${snapshot.specialEvent.toLowerCase()}`} style={{paddingTop:snapshot.overlaySettings.safeAreaTop,paddingBottom:snapshot.overlaySettings.safeAreaBottom}}>
    <div className="ambient ambient-one"/><div className="ambient ambient-two"/><div className="noise"/>
    <header className="live-header">
      <div className="live-brand"><span className="brand-icon"><Zap fill="currentColor"/></span><div><b>BRAINRUSH</b><small>LIVE MATH BATTLE</small></div></div>
      <div className="live-status">{snapshot.demoMode?<><span className="demo-dot"/>DEMO MODE</>:<><Radio size={17}/>LIVE</>}</div>
    </header>
    <main className="challenge">
      <motion.div key={snapshot.roundNumber} initial={{opacity:0,y:-20}} animate={{opacity:1,y:0}} className="challenge-meta"><span>CHALLENGE #{String(snapshot.roundNumber).padStart(4,'0')}</span><span className="difficulty">{snapshot.difficulty}</span></motion.div>
      <AnimatePresence mode="wait"><motion.div key={`${snapshot.roundNumber}-${snapshot.state}`} className="question-card" initial={{opacity:0,scale:.97}} animate={{opacity:1,scale:1}} exit={{opacity:0,scale:1.02}} transition={{duration:.35}}>
        <div className="card-glint"/><p className="phase-title">{phaseTitle(snapshot.state)}</p>
        <Expression value={snapshot.prompt||'GET READY'}/>
        <div className={`answer-slot ${revealed?'revealed':''}`}><span>=</span><strong>{revealed?snapshot.answer:'?'}</strong></div>
        {revealed&&<motion.p className="explanation" initial={{opacity:0,y:10}} animate={{opacity:1,y:0}}>{snapshot.explanation}</motion.p>}
      </motion.div></AnimatePresence>
      <section className={`timer-panel ${danger?'danger':''}`}>
        <div className="timer-copy"><span>{snapshot.state==='GRACE_PERIOD'?'LATENCY GRACE':'TIME LEFT'}</span><strong>{['COUNTDOWN','GRACE_PERIOD'].includes(snapshot.state)?`${seconds}s`:snapshot.state.replace('_',' ')}</strong></div>
        <div className="timer-track"><motion.div className="timer-fill" animate={{width:`${progress*100}%`}} transition={{duration:.1,ease:'linear'}}/><div className="timer-shine"/></div>
        <div className="ticks">{Array.from({length:12},(_,i)=><i key={i}/>)}</div>
      </section>
      <div className="chat-cta"><MessageCircle/><div><span>TYPE YOUR ANSWER</span><strong>IN THE CHAT</strong></div><Sparkles className="cta-spark"/></div>
    </main>
    <footer className="live-footer">
      {snapshot.overlaySettings.showTopThree&&<div className="podium glass"><div className="panel-label"><Trophy size={16}/>TOP BRAINS</div>{snapshot.leaderboard.slice(0,3).map((p,index)=><div className="rank-row" key={p.playerId}><span className={`rank rank-${index+1}`}>{index+1}</span><b>{p.displayName}</b><strong>{p.xp.toLocaleString()} XP</strong></div>)}{snapshot.leaderboard.length===0&&<p className="empty-row">Waiting for the first challenger…</p>}</div>}
      <div className="footer-grid">
        {snapshot.overlaySettings.showLastWinner&&<div className="mini-card glass"><Crown/><span>LAST WINNER</span><strong>{snapshot.winner?.displayName??'—'}</strong></div>}
        {snapshot.overlaySettings.showBonus&&<div className="mini-card glass"><Zap/><span>ROUND BONUS</span><strong>{snapshot.specialEvent==='NONE'?'STANDARD':snapshot.specialEvent}</strong></div>}
        {snapshot.overlaySettings.showAnswerCount&&<div className="mini-card glass"><MessageCircle/><span>ANSWERS</span><strong>{snapshot.answersReceived}</strong></div>}
      </div>
      <div className="connection-strip">{connected?<Signal/>:<SignalZero/>}<span>{snapshot.connectionStatus.replaceAll('_',' ')}</span>{!snapshot.competitive&&<b>NON-COMPETITIVE MODE</b>}</div>
    </footer>
  </div>
}

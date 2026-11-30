import { Client } from '@stomp/stompjs'
import { useEffect, useRef, useState } from 'react'
import { getSnapshot } from '../lib/api'
import type { AnswerFeedEvent,GameSnapshot } from '../lib/types'
import { createStaticDemoSnapshot } from '../lib/staticDemo'

export function useGameState(){
  const [snapshot,setSnapshot]=useState<GameSnapshot|null>(null)
  const [connected,setConnected]=useState(false)
  const [answerFeed,setAnswerFeed]=useState<AnswerFeedEvent[]>([])
  const version=useRef(-1)
  useEffect(()=>{
    let alive=true
    const accept=(next:GameSnapshot)=>{if(alive&&next.version>version.current){version.current=next.version;setSnapshot(next)}}
    if(import.meta.env.VITE_STATIC_DEMO==='true'){
      const startedAt=Date.now();let localVersion=0
      const publish=()=>accept({...createStaticDemoSnapshot(startedAt,Date.now()),version:++localVersion})
      publish();const timer=window.setInterval(publish,250)
      return()=>{alive=false;window.clearInterval(timer)}
    }
    getSnapshot().then(accept).catch(()=>undefined)
    const protocol=location.protocol==='https:'?'wss':'ws'
    const client=new Client({brokerURL:`${protocol}://${location.host}/ws`,reconnectDelay:2000,heartbeatIncoming:10000,heartbeatOutgoing:10000,
      onConnect:()=>{setConnected(true);client.subscribe('/topic/game',msg=>accept(JSON.parse(msg.body)));client.subscribe('/topic/answers',msg=>setAnswerFeed(items=>[JSON.parse(msg.body),...items].slice(0,30)))},
      onWebSocketClose:()=>setConnected(false),onStompError:()=>setConnected(false)})
    client.activate()
    return()=>{alive=false;void client.deactivate()}
  },[])
  return {snapshot,connected,answerFeed}
}

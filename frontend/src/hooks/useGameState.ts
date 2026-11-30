import { Client } from '@stomp/stompjs'
import { useEffect, useRef, useState } from 'react'
import { getSnapshot } from '../lib/api'
import type { GameSnapshot } from '../lib/types'

export function useGameState(){
  const [snapshot,setSnapshot]=useState<GameSnapshot|null>(null)
  const [connected,setConnected]=useState(false)
  const version=useRef(-1)
  useEffect(()=>{
    let alive=true
    const accept=(next:GameSnapshot)=>{if(alive&&next.version>version.current){version.current=next.version;setSnapshot(next)}}
    getSnapshot().then(accept).catch(()=>undefined)
    const protocol=location.protocol==='https:'?'wss':'ws'
    const client=new Client({brokerURL:`${protocol}://${location.host}/ws`,reconnectDelay:2000,heartbeatIncoming:10000,heartbeatOutgoing:10000,
      onConnect:()=>{setConnected(true);client.subscribe('/topic/game',msg=>accept(JSON.parse(msg.body)))},
      onWebSocketClose:()=>setConnected(false),onStompError:()=>setConnected(false)})
    client.activate()
    return()=>{alive=false;void client.deactivate()}
  },[])
  return {snapshot,connected}
}

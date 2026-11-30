import type { GameMode,GameSnapshot } from './types'
import { readStaticControl } from './staticControl'

type DemoContent={prompt:string;answer:string;explanation:string;assetPath:string|null;json:Record<string,unknown>}
const base=import.meta.env.BASE_URL.replace(/\/$/,'')
const asset=(path:string)=>`${base}${path}`
const leaderboard=[
  {playerId:1,displayName:'NovaBrain',profileImageUrl:null,xp:2450,wins:8,streak:5,accuracy:91,level:10,levelName:'Brain Master'},
  {playerId:2,displayName:'QuizPilot',profileImageUrl:null,xp:2180,wins:6,streak:3,accuracy:87,level:9,levelName:'Challenger'},
  {playerId:3,displayName:'MathFox',profileImageUrl:null,xp:1940,wins:5,streak:4,accuracy:84,level:8,levelName:'Challenger'}
]

const math:DemoContent[]=[
  {prompt:'29 − 3 × 6',answer:'11',explanation:'3 × 6 = 18 · 29 − 18 = 11',assetPath:null,json:{}},
  {prompt:'48 ÷ 6 + 17',answer:'25',explanation:'48 ÷ 6 = 8 · 8 + 17 = 25',assetPath:null,json:{}},
  {prompt:'8 + 4 × 3 − 2',answer:'18',explanation:'4 × 3 = 12 · 8 + 12 − 2 = 18',assetPath:null,json:{}},
  {prompt:'(12 + 8) ÷ 4',answer:'5',explanation:'12 + 8 = 20 · 20 ÷ 4 = 5',assetPath:null,json:{}},
  {prompt:'15% OF 200',answer:'30',explanation:'10% = 20 · 5% = 10 · TOTAL = 30',assetPath:null,json:{}},
  {prompt:'7 × 9 − 16',answer:'47',explanation:'7 × 9 = 63 · 63 − 16 = 47',assetPath:null,json:{}}
]
const flags:DemoContent[]=[
  ['it','ITALY','Capital: Rome · Europe'],['br','BRAZIL','Capital: Brasília · South America'],['jp','JAPAN','Capital: Tokyo · Asia'],
  ['ca','CANADA','Capital: Ottawa · North America'],['fr','FRANCE','Capital: Paris · Europe'],['za','SOUTH AFRICA','Capital: Pretoria · Africa']
].map(([code,answer,explanation])=>({prompt:'WHICH COUNTRY IS THIS?',answer,explanation,assetPath:asset(`/assets/flags/${code}.svg`),json:{}}))
const careers:DemoContent[]=[
  {prompt:'WHO AM I?',answer:'DAVID BECKHAM',explanation:'England · Midfielder',assetPath:null,json:{entries:[{club:'Manchester United',startYear:1992,endYear:2003},{club:'Real Madrid',startYear:2003,endYear:2007},{club:'LA Galaxy',startYear:2007,endYear:2012},{club:'AC Milan',startYear:2009,endYear:2010,loan:true,crest:asset('/assets/football/clubs/Q1543.png')},{club:'Paris Saint-Germain',startYear:2013,endYear:2013}]}},
  {prompt:'WHO AM I?',answer:'FABIO CANNAVARO',explanation:'Italy · Defender',assetPath:null,json:{entries:[{club:'Napoli',startYear:1991,endYear:1995},{club:'Parma',startYear:1995,endYear:2002},{club:'Inter Milan',startYear:2002,endYear:2004,crest:asset('/assets/football/clubs/Q631.png')},{club:'Juventus',startYear:2004,endYear:2006,crest:asset('/assets/football/clubs/Q1422.png')},{club:'Real Madrid',startYear:2006,endYear:2009},{club:'Juventus',startYear:2009,endYear:2010,crest:asset('/assets/football/clubs/Q1422.png')}]}},
  {prompt:'WHO AM I?',answer:'TOMÁŠ ROSICKÝ',explanation:'Czech Republic · Midfielder',assetPath:null,json:{entries:[{club:'Sparta Prague',startYear:1998,endYear:2001},{club:'Borussia Dortmund',startYear:2001,endYear:2006},{club:'Arsenal',startYear:2006,endYear:2016},{club:'Sparta Prague',startYear:2016,endYear:2017}]}}
]
const players:DemoContent[]=[
  ['Q102027','FABIO CANNAVARO','Italy · Defender'],['Q10520','DAVID BECKHAM','England · Midfielder'],['Q29162','TOMÁŠ ROSICKÝ','Czech Republic · Midfielder']
].map(([id,answer,explanation])=>({prompt:'WHO IS THIS?',answer,explanation,assetPath:asset(`/assets/football/players/${id}.jpg`),json:{}}))
const clubs:DemoContent[]=[
  ['Q1422','JUVENTUS FC','Italy · Turin'],['Q1543','AC MILAN','Italy · Milan'],['Q631','INTER MILAN','Italy · Milan']
].map(([id,answer,explanation])=>({prompt:'WHICH CLUB IS THIS?',answer,explanation,assetPath:asset(`/assets/football/clubs/${id}.png`),json:{}}))
const content:Record<GameMode,DemoContent[]>={MATH_CHALLENGE:math,GUESS_THE_FLAG:flags,GUESS_THE_CAREER:careers,GUESS_THE_PLAYER:players,GUESS_THE_CLUB:clubs}

export function createStaticDemoSnapshot(fallbackStartedAt:number,now:number):GameSnapshot{
  const control=readStaticControl(),startedAt=control.changedAt||fallbackStartedAt,roundDuration=14000
  const elapsedTotal=Math.max(0,now-startedAt),round=Math.floor(elapsedTotal/roundDuration),elapsed=elapsedTotal%roundDuration
  const gameMode=control.mode,item=content[gameMode][round%content[gameMode].length]
  const stopped=control.status==='STOPPED',paused=control.status==='PAUSED',revealed=!stopped&&!paused&&elapsed>=10000
  const state=stopped?'WAITING':paused?'PAUSED':revealed?'REVEAL':'COUNTDOWN'
  const phaseStart=startedAt+round*roundDuration+(revealed?10000:0)
  return {version:0,sessionId:'github-pages-showcase',state,roundNumber:round+1,gameMode,
    prompt:stopped?'PRESS PLAY TO START':item.prompt,category:gameMode,difficulty:['EASY','MEDIUM','HARD','EXPERT'][round%4],answer:revealed?item.answer:null,
    explanation:revealed?item.explanation:null,assetPath:stopped?null:item.assetPath,contentJson:stopped?'{}':JSON.stringify(item.json),serverTime:new Date(now).toISOString(),
    phaseStartedAt:new Date(phaseStart).toISOString(),phaseEndsAt:stopped||paused||revealed?null:new Date(startedAt+round*roundDuration+10000).toISOString(),
    specialEvent:'NONE',demoMode:true,competitive:false,connectionStatus:stopped?'WAITING FOR PLAY':paused?'GAME PAUSED':'PUBLIC DEMO',answersReceived:stopped?0:18+(round%9),
    winner:revealed?leaderboard[round%leaderboard.length]:null,leaderboard:stopped?[]:leaderboard,overlaySettings:{showTopThree:true,showLastWinner:true,showBonus:true,showAnswerCount:true,safeAreaTop:30,safeAreaBottom:30,muted:true,masterVolume:0,effectsVolume:0}}
}

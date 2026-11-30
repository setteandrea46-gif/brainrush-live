import type { GameMode,GameSnapshot } from './types'

const base=import.meta.env.BASE_URL.replace(/\/$/,'')
const asset=(path:string)=>`${base}${path}`
const modes:GameMode[]=['MATH_CHALLENGE','GUESS_THE_FLAG','GUESS_THE_CAREER','GUESS_THE_PLAYER','GUESS_THE_CLUB']
const leaderboard=[
  {playerId:1,displayName:'NovaBrain',xp:2450,wins:8,streak:5,accuracy:91,level:10,levelName:'Brain Master'},
  {playerId:2,displayName:'QuizPilot',xp:2180,wins:6,streak:3,accuracy:87,level:9,levelName:'Challenger'},
  {playerId:3,displayName:'MathFox',xp:1940,wins:5,streak:4,accuracy:84,level:8,levelName:'Challenger'}
]

const content:Record<GameMode,{prompt:string;answer:string;explanation:string;assetPath:string|null;json:Record<string,unknown>}>=
{
  MATH_CHALLENGE:{prompt:'29 − 3 × 6',answer:'11',explanation:'3 × 6 = 18 · 29 − 18 = 11',assetPath:null,json:{}},
  GUESS_THE_FLAG:{prompt:'WHICH COUNTRY IS THIS?',answer:'BRAZIL',explanation:'Capital: Brasília · South America',assetPath:asset('/assets/flags/br.svg'),json:{}},
  GUESS_THE_CAREER:{prompt:'WHO AM I?',answer:'ZLATAN IBRAHIMOVIĆ',explanation:'Sweden · Forward',assetPath:null,json:{entries:[
    {club:'Malmö FF',startYear:1999,endYear:2001},{club:'Ajax',startYear:2001,endYear:2004},
    {club:'Juventus',startYear:2004,endYear:2006,crest:asset('/assets/football/clubs/Q1422.png')},
    {club:'Inter Milan',startYear:2006,endYear:2009,crest:asset('/assets/football/clubs/Q631.png')},
    {club:'Barcelona',startYear:2009,endYear:2011},{club:'AC Milan',startYear:2010,endYear:2012,crest:asset('/assets/football/clubs/Q1543.png')}
  ]}},
  GUESS_THE_PLAYER:{prompt:'WHO IS THIS?',answer:'FABIO CANNAVARO',explanation:'Italy · Defender · World Cup winner',assetPath:asset('/assets/football/players/Q102027.jpg'),json:{}},
  GUESS_THE_CLUB:{prompt:'WHICH CLUB IS THIS?',answer:'JUVENTUS FC',explanation:'Italy · Turin',assetPath:asset('/assets/football/clubs/Q1422.png'),json:{}}
}

export function createStaticDemoSnapshot(startedAt:number,now:number):GameSnapshot{
  const roundDuration=14000,round=Math.floor((now-startedAt)/roundDuration),elapsed=(now-startedAt)%roundDuration
  const gameMode=modes[round%modes.length],item=content[gameMode],revealed=elapsed>=10000
  const phaseStart=startedAt+round*roundDuration+(revealed?10000:0)
  return {version:Math.floor((now-startedAt)/200),sessionId:'github-pages-showcase',state:revealed?'REVEAL':'COUNTDOWN',roundNumber:round+1,gameMode,
    prompt:item.prompt,category:gameMode,difficulty:['EASY','MEDIUM','HARD','EXPERT'][round%4],answer:revealed?item.answer:null,
    explanation:revealed?item.explanation:null,assetPath:item.assetPath,contentJson:JSON.stringify(item.json),serverTime:new Date(now).toISOString(),
    phaseStartedAt:new Date(phaseStart).toISOString(),phaseEndsAt:revealed?null:new Date(startedAt+round*roundDuration+10000).toISOString(),
    specialEvent:round%7===6?'GOLDEN':'NONE',demoMode:true,competitive:false,connectionStatus:'PUBLIC SHOWCASE',answersReceived:18+(round%9),
    winner:revealed?leaderboard[round%leaderboard.length]:null,leaderboard,overlaySettings:{showTopThree:true,showLastWinner:true,showBonus:true,showAnswerCount:true,safeAreaTop:30,safeAreaBottom:30,muted:true,masterVolume:0,effectsVolume:0}}
}

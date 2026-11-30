export type GameState='WAITING'|'QUESTION'|'COUNTDOWN'|'GRACE_PERIOD'|'REVEAL'|'WINNER'|'LEADERBOARD'|'NEXT_ROUND'|'PAUSED'
export type SpecialEvent='NONE'|'GOLDEN'|'EXPERT'|'SPEED'|'BOSS'
export type GameMode='MATH_CHALLENGE'|'GUESS_THE_FLAG'|'GUESS_THE_CAREER'|'GUESS_THE_PLAYER'|'GUESS_THE_CLUB'
export interface LeaderboardEntry {playerId:number;displayName:string;xp:number;wins:number;streak:number;accuracy:number;level:number;levelName:string}
export interface OverlaySettings {showTopThree:boolean;showLastWinner:boolean;showBonus:boolean;showAnswerCount:boolean;safeAreaTop:number;safeAreaBottom:number;muted:boolean;masterVolume:number;effectsVolume:number}
export interface GameSnapshot {version:number;sessionId:string;state:GameState;roundNumber:number;gameMode:GameMode;prompt:string;category:string;difficulty:string;answer:string|null;explanation:string|null;assetPath:string|null;contentJson:string;serverTime:string;phaseStartedAt:string;phaseEndsAt:string|null;specialEvent:SpecialEvent;demoMode:boolean;competitive:boolean;connectionStatus:string;answersReceived:number;winner:LeaderboardEntry|null;leaderboard:LeaderboardEntry[];overlaySettings:OverlaySettings}
export type RotationStrategy='RANDOM'|'SEQUENTIAL'|'BLOCKS'|'WEIGHTED'|'SCHEDULED'
export interface GameManagerConfig {activeModes:GameMode[];pendingModes:GameMode[];rotationStrategy:RotationStrategy;blockSize:number;weights:Partial<Record<GameMode,number>>;scheduleJson:string;timezone:string;minimumRepeatGap:number;adaptiveDifficulty:boolean;availableQuestions:Record<GameMode,number>;updatedAt:string}

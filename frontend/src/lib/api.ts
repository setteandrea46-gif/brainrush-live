import type { GameSnapshot, LeaderboardEntry } from './types'
export async function getSnapshot():Promise<GameSnapshot>{const r=await fetch('/api/public/snapshot');if(!r.ok)throw new Error('Backend unavailable');return r.json()}
export async function getLeaderboard():Promise<LeaderboardEntry[]>{const r=await fetch('/api/public/leaderboard');if(!r.ok)throw new Error('Leaderboard unavailable');return r.json()}
export async function gameAction(action:string):Promise<GameSnapshot>{const r=await fetch(`/api/admin/game/${action}`,{method:'POST'});if(!r.ok)throw new Error(`Action ${action} failed`);return r.json()}

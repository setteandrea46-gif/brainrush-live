import type { GameMode, GameState } from '../lib/types'

export const gameModeNames: Record<GameMode, string> = {
  MATH_CHALLENGE: 'Sfida matematica', GUESS_THE_FLAG: 'Indovina la bandiera',
  GUESS_THE_CAREER: 'Indovina dalla carriera', GUESS_THE_PLAYER: 'Indovina il calciatore',
  GUESS_THE_CLUB: 'Indovina la squadra',
}
export const gamePrompts: Record<GameMode, string> = {
  MATH_CHALLENGE: 'Risolvi il quiz', GUESS_THE_FLAG: 'Di quale Paese è la bandiera?',
  GUESS_THE_CAREER: 'Chi sono?', GUESS_THE_PLAYER: 'Chi è questo calciatore?',
  GUESS_THE_CLUB: 'Qual è questa squadra?',
}
export const stateNames: Record<GameState, string> = {
  WAITING: 'In attesa', QUESTION: 'Domanda', COUNTDOWN: 'Tempo per rispondere',
  GRACE_PERIOD: 'Ultime risposte', REVEAL: 'Soluzione', WINNER: 'Vincitore',
  LEADERBOARD: 'Classifica', NEXT_ROUND: 'Prossima domanda', PAUSED: 'In pausa',
}
export const difficultyNames: Record<string, string> = {
  EASY: 'Facile', MEDIUM: 'Media', HARD: 'Difficile', EXPERT: 'Esperto', MIXED: 'Mista',
}
export const bonusNames: Record<string, string> = {
  NONE: 'Normale', GOLDEN: 'Punti doppi', EXPERT: 'Esperto', SPEED: 'Velocità', BOSS: 'Finale',
}
export const connectionNames: Record<string, string> = {
  CONNECTED: 'Connesso', DISCONNECTED: 'Disconnesso', CONNECTING: 'Connessione in corso',
  RECONNECTING: 'Riconnessione in corso', OFFLINE: 'Non connesso', DEMO: 'Dimostrazione',
  PUBLIC_SHOWCASE: 'Anteprima pubblica', WAITING: 'In attesa', STOPPED: 'Disconnesso',
}
export function italianMathPrompt(prompt: string) {
  return prompt.replace(/^Rule:/, 'Regola:').replace(/(%\s+)of\s+/gi, '$1di ')
}
export function italianMathExplanation(explanation: string) {
  return italianMathPrompt(explanation)
    .replace(/^Square the number, then add (\d+)\.$/, 'Eleva il numero al quadrato e aggiungi $1.')
    .replace(/^Add (\d+), then increase that addition by (\d+) each time\.$/, 'Aggiungi $1, poi aumenta l’incremento di $2 ogni volta.')
}

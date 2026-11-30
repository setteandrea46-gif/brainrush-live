export type Locale='it'|'en'
export const messages={
  en:{controlRoom:'Control room',settings:'Settings',analytics:'Analytics',leaderboard:'Leaderboard',start:'Start',pause:'Pause',resume:'Resume'},
  it:{controlRoom:'Sala di controllo',settings:'Impostazioni',analytics:'Statistiche',leaderboard:'Classifica',start:'Avvia',pause:'Pausa',resume:'Riprendi'}
} as const
export function translate(locale:Locale,key:keyof typeof messages.en){return messages[locale][key]}

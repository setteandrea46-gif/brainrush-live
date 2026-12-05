import { useCallback, useEffect, useRef } from 'react'
import type { AnswerFeedEvent, GameSnapshot } from '../lib/types'

export function useGameAudio(snapshot: GameSnapshot | null, seconds: number, answer?: AnswerFeedEvent, ambience = false) {
  const context = useRef<AudioContext | null>(null)
  const lastCue = useRef('')
  const lastAnswer = useRef<number | undefined>(undefined)
  const settings = snapshot?.overlaySettings
  const volume = !settings || settings.muted ? 0 : settings.masterVolume * settings.effectsVolume

  const getContext = useCallback(() => {
    if (typeof AudioContext === 'undefined') return null
    try {
      return context.current ??= new AudioContext()
    } catch {
      return null
    }
  }, [])

  const unlock = useCallback(async () => {
    const ctx = getContext()
    if (!ctx) return false
    try {
      await ctx.resume()
      return ctx.state === 'running'
    } catch {
      return false
    }
  }, [getContext])

  const tone = useCallback((frequency: number, duration = .16, delay = 0) => {
    if (volume <= 0) return
    const ctx = getContext()
    if (!ctx || ctx.state !== 'running') return
    const oscillator = ctx.createOscillator()
    const gain = ctx.createGain()
    const start = ctx.currentTime + delay
    const peak = Math.min(.25, .24 * volume)
    if (peak <= .0001) return
    oscillator.type = 'triangle'
    oscillator.frequency.value = frequency
    gain.gain.setValueAtTime(.0001, start)
    gain.gain.exponentialRampToValueAtTime(peak, start + .015)
    gain.gain.exponentialRampToValueAtTime(.0001, start + duration)
    oscillator.connect(gain).connect(ctx.destination)
    oscillator.onended = () => { oscillator.disconnect(); gain.disconnect() }
    oscillator.start(start)
    oscillator.stop(start + duration)
  }, [getContext, volume])

  useEffect(() => {
    const onGesture = () => { void unlock() }
    window.addEventListener('pointerdown', onGesture)
    window.addEventListener('keydown', onGesture)
    return () => {
      window.removeEventListener('pointerdown', onGesture)
      window.removeEventListener('keydown', onGesture)
      const ctx = context.current
      context.current = null
      if (ctx && ctx.state !== 'closed') void ctx.close().catch(() => undefined)
    }
  }, [unlock])

  const round = snapshot ? `${snapshot.sessionId}:${snapshot.roundNumber}` : ''
  const phase = snapshot?.state
  const event = snapshot?.specialEvent
  const active = phase === 'COUNTDOWN' || phase === 'REVEAL'
  useEffect(() => {
    if (!active || !ambience || volume <= 0) return
    const ctx = getContext()
    if (!ctx || ctx.state !== 'running') return
    const gain = ctx.createGain()
    const now = ctx.currentTime
    gain.gain.setValueAtTime(0, now)
    gain.gain.linearRampToValueAtTime(.017 * volume, now + .65)
    gain.connect(ctx.destination)
    const voices = [110, 164.81, 220].map(frequency => {
      const voice = ctx.createOscillator()
      voice.frequency.value = frequency
      voice.connect(gain)
      voice.start()
      return voice
    })
    return () => {
      if (ctx.state === 'closed') return
      const stopAt = ctx.currentTime + .12
      gain.gain.cancelScheduledValues(ctx.currentTime)
      gain.gain.setTargetAtTime(0, ctx.currentTime, .02)
      for (const voice of voices) {
        voice.onended = () => { voice.disconnect(); gain.disconnect() }
        voice.stop(stopAt)
      }
    }
  }, [active, ambience, getContext, volume])
  useEffect(() => {
    if (!round || !phase) return
    const cue = `${round}:${phase}`
    if (lastCue.current === cue) return
    const previous = lastCue.current
    lastCue.current = cue
    if (phase === 'COUNTDOWN' && !previous.startsWith(`${round}:`)) {
      tone(event === 'GOLDEN' ? 784 : 440)
    } else if (phase === 'REVEAL') {
      tone(392, .24)
      tone(523, .24, .12)
    }
  }, [round, phase, event, tone])

  const lastTick = useRef('')
  useEffect(() => {
    const tick = `${round}:${seconds}`
    if (phase === 'COUNTDOWN' && seconds > 0 && seconds <= 3 && lastTick.current !== tick) {
      lastTick.current = tick
      tone(seconds === 1 ? 440 : 660)
    }
  }, [round, phase, seconds, tone])

  useEffect(() => {
    if (!answer || answer.sequence === lastAnswer.current) return
    lastAnswer.current = answer.sequence
    if (answer.correct && phase === 'COUNTDOWN') tone(784, .18)
  }, [answer, phase, tone])

  return { unlock, volume, test: () => { tone(523); tone(784, .2, .14) } }
}

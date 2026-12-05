import { act, renderHook } from '@testing-library/react'
import { afterEach, expect, it, vi } from 'vitest'
import { useGameAudio } from '../hooks/useGameAudio'
import type { GameSnapshot } from '../lib/types'

afterEach(() => vi.unstubAllGlobals())

it('sblocca il suono e riproduce il countdown senza duplicare i beep', async () => {
  const start = vi.fn()
  const context = {
    state: 'suspended', currentTime: 0, destination: {},
    resume: vi.fn(async () => { context.state = 'running' }),
    close: vi.fn(async () => { context.state = 'closed' }),
    createOscillator: () => ({ frequency: { value: 0 }, start, stop: vi.fn(),
      connect: (node: unknown) => node, disconnect: vi.fn() }),
    createGain: () => ({
      gain: { setValueAtTime: vi.fn(), exponentialRampToValueAtTime: vi.fn() },
      connect: vi.fn(), disconnect: vi.fn(),
    }),
  }
  vi.stubGlobal('AudioContext', class { constructor() { return context } })
  const snapshot = {
    sessionId: 'live', roundNumber: 1, state: 'COUNTDOWN', specialEvent: 'NONE',
    overlaySettings: { muted: false, masterVolume: .8, effectsVolume: .85 },
  } as GameSnapshot
  const { result, rerender, unmount } = renderHook(
    ({ game, seconds }) => useGameAudio(game, seconds), { initialProps: { game: snapshot, seconds: 40 } },
  )
  expect(start).not.toHaveBeenCalled()
  await act(async () => { expect(await result.current.unlock()).toBe(true) })
  rerender({ game: snapshot, seconds: 3 })
  rerender({ game: { ...snapshot }, seconds: 3 })
  expect(start).toHaveBeenCalledTimes(1)
  rerender({ game: { ...snapshot, overlaySettings: { ...snapshot.overlaySettings, muted: true } }, seconds: 2 })
  expect(start).toHaveBeenCalledTimes(1)
  unmount()
  expect(context.close).toHaveBeenCalledOnce()
})

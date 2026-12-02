import { render,screen } from '@testing-library/react'
import { calculateTikTokScale,Expression,phaseTitle } from '../components/LiveOverlay'
describe('Live overlay primitives',()=>{
  it('highlights mathematical operators without changing accessible expression',()=>{render(<Expression value="29 − 3 × 6"/>);expect(screen.getByLabelText('29 − 3 × 6')).toBeInTheDocument();expect(screen.getByText('−')).toHaveClass('operator');expect(screen.getByText('×')).toHaveClass('operator')})
  it('maps authoritative states to broadcast copy',()=>{expect(phaseTitle('REVEAL')).toBe('TIME IS UP');expect(phaseTitle('GRACE_PERIOD')).toBe('FINAL ANSWERS');expect(phaseTitle('COUNTDOWN')).toBe('SOLVE IT')})
  it('scales the fixed TikTok canvas uniformly without changing its aspect ratio',()=>{expect(calculateTikTokScale(1080,1920)).toBe(1);expect(calculateTikTokScale(1280,720)).toBe(.375);expect(calculateTikTokScale(540,1200)).toBe(.5)})
})

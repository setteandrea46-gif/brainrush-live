import { render,screen } from '@testing-library/react'
import { calculateTikTokScale,calculateTikTokTransform,Expression,phaseTitle } from '../components/LiveOverlay'
import { italianMathExplanation, italianMathPrompt } from '../i18n/live'
describe('Live overlay primitives',()=>{
  it('highlights mathematical operators without changing accessible expression',()=>{render(<Expression value="29 − 3 × 6"/>);expect(screen.getByLabelText('29 − 3 × 6')).toBeInTheDocument();expect(screen.getByText('−')).toHaveClass('operator');expect(screen.getByText('×')).toHaveClass('operator')})
  it('mostra le fasi in italiano',()=>{expect(phaseTitle('REVEAL')).toBe('Tempo scaduto');expect(phaseTitle('GRACE_PERIOD')).toBe('Ultime risposte');expect(phaseTitle('COUNTDOWN')).toBe('Risolvi il quiz')})
  it('mantiene numeri e simboli nelle espressioni tradotte',()=>{expect(italianMathPrompt('25% of 360 + 12 × 4')).toBe('25% di 360 + 12 × 4');expect(italianMathExplanation('Square the number, then add 6.')).toBe('Eleva il numero al quadrato e aggiungi 6.')})
  it('applica la stessa scala sui due assi in una viewport mobile',()=>{const result=calculateTikTokTransform(390,640);expect(result.scaleX).toBeCloseTo(1/3);expect(result.scaleY).toBe(result.scaleX)})
  it('scales the fixed TikTok canvas uniformly without changing its aspect ratio',()=>{expect(calculateTikTokScale(1080,1920)).toBe(1);expect(calculateTikTokScale(1280,720)).toBe(.375);expect(calculateTikTokScale(540,1200)).toBe(.5)})
})

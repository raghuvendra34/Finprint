import '@testing-library/jest-dom/vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import App from '../App';
import { SimulationSchema, type CardTerms, type SimulationResult } from '../api/finprint';

globalThis.ResizeObserver = class { observe() {} unobserve() {} disconnect() {} };

const { sampleTerms, sampleRes } = vi.hoisted(() => ({
  sampleTerms: {
    cardName: 'Standard Rewards Card', annualApr: 43.2, minDuePercent: 5, minDueFloor: 200,
    losesGraceOnPartialPay: true, forexMarkupPct: 3.5, taxPct: 18, lateFeeTiers: [], sourceClauses: ['APR 43.2%']
  } as CardTerms,
  sampleRes: {
    monthsToPayoff: 41, cappedAtLimit: false, totalPaid: 89240, totalInterestAndFees: 39240,
    traps: ['High APR Trap: 43.2%/yr'], schedule: [{ month: 1, opening: 50000, interest: 1775, fees: 0, tax: 320, payment: 2605, closing: 49490 }]
  } as SimulationResult
}));

vi.mock('../api/finprint', async () => ({
  ...(await vi.importActual<typeof import('../api/finprint')>('../api/finprint')),
  getPresets: vi.fn().mockResolvedValue([sampleTerms]),
  runSimulation: vi.fn().mockResolvedValue(sampleRes)
}));

describe('FinPrint UI & Validation', () => {
  it('renders Debt Shock summary and trap badge from API presets', async () => {
    render(<App />);
    await waitFor(() => expect(screen.getByText(/Debt shock/i)).toBeInTheDocument());
    expect(screen.getByText(/High APR Trap: 43.2%/i)).toBeInTheDocument();
  });

  it('rejects negative spend via Zod schema before API call', () => {
    expect(() => SimulationSchema.parse({ spend: -500, monthlyPay: 1000, missedMonth: 0, terms: sampleTerms })).toThrow();
  });
});

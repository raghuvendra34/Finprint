import axios from 'axios';
import { z } from 'zod';

export interface FeeTier { maxBalance: number; fee: number; }
export interface CardTerms {
  cardName: string; annualApr: number; minDuePercent: number; minDueFloor: number;
  losesGraceOnPartialPay: boolean; forexMarkupPct: number; taxPct: number;
  lateFeeTiers: FeeTier[]; sourceClauses: string[];
}
export interface MonthlySnapshot {
  month: number; opening: number; interest: number; fees: number; tax: number; payment: number; closing: number;
}
export interface SimulationResult {
  monthsToPayoff: number; cappedAtLimit: boolean; totalPaid: number;
  totalInterestAndFees: number; traps: string[]; schedule: MonthlySnapshot[];
}
export interface SavedReport { id: string; expiresAt: number; request: SimulationReq; result: SimulationResult; }

export const SimulationSchema = z.object({
  spend: z.number().positive(),
  monthlyPay: z.number().positive().nullable(),
  missedMonth: z.number().int().min(0),
  terms: z.any()
});
export type SimulationReq = z.infer<typeof SimulationSchema> & { terms: CardTerms };

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080' });

export const getPresets = () => api.get<CardTerms[]>('/api/v1/cards/presets').then(r => r.data);
export const runSimulation = (req: SimulationReq) => api.post<SimulationResult>('/api/v1/simulations/run', SimulationSchema.parse(req)).then(r => r.data);
export const createReport = (req: SimulationReq) => api.post<{ reportId: string; shareUrl: string }>('/api/v1/reports', SimulationSchema.parse(req)).then(r => r.data);
export const getReport = (id: string) => api.get<SavedReport>(`/api/v1/reports/${id}`).then(r => r.data);
export const analyzeCard = (file?: File | null, rawText?: string) => {
  const form = new FormData();
  if (file) form.append('file', file);
  if (rawText) form.append('rawText', rawText);
  return api.post<{ terms: CardTerms; traps: string[] }>('/api/v1/cards/analyze', form).then(r => r.data);
};



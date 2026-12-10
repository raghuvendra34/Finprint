import type { CardTerms, SimulationResult } from '../api/finprint';
import { inr, yrs } from '../lib/format';
import { BalanceChart, balanceLegend } from './PayoffChart';
import { CardHead, Legend, Ticks, type Tone } from './ui';

/** Hero: page title, tagline, the Debt Shock sentence, and the balance trajectory. */
export function HeroCard({ spend, trap, smart }: { spend: number; trap: SimulationResult; smart: SimulationResult }) {
  const monthsSaved = Math.max(0, trap.monthsToPayoff - smart.monthsToPayoff);
  return (
    <section className="fp-card s-7" aria-label="Debt trap analysis">
      <CardHead large icon="trend" title="Debt trap analysis" sub="GenAI reads the MITC fine print. Java BigDecimal exposes the debt trap." />
      <p className="fp-lede">
        <span className="fp-pill dark">Debt shock</span>
        Paying only the minimum due on <b>{inr(spend)}</b> costs <b>{inr(trap.totalPaid)}</b> ({inr(trap.totalInterestAndFees)} extra) over{' '}
        <b>{yrs(trap.monthsToPayoff, trap.cappedAtLimit)}</b>.
      </p>
      <Legend items={balanceLegend} />
      <div className="fp-hero-body">
        <div className="fp-bigstat">
          <div className="fp-bignum">{monthsSaved}<span>mos</span></div>
          <p>sooner debt-free with your smart plan.</p>
        </div>
        <div className="fp-hero-chart"><BalanceChart trap={trap} smart={smart} /></div>
      </div>
    </section>
  );
}

/** The four headline numbers, each with a tick meter showing its share of the total paid. */
export function BreakdownCard({ trap, smart }: { trap: SimulationResult; smart: SimulationResult }) {
  const saved = Math.max(0, trap.totalInterestAndFees - smart.totalInterestAndFees);
  const monthsSaved = Math.max(0, trap.monthsToPayoff - smart.monthsToPayoff);
  const total = trap.totalPaid || 1;
  const metrics: { label: string; value: string; note: string; tone: Tone; ratio: number }[] = [
    { label: 'Total paid (min-due)', value: inr(trap.totalPaid), note: `Over ${yrs(trap.monthsToPayoff, trap.cappedAtLimit)}`, tone: 'ink', ratio: 1 },
    { label: 'Min-due extra cost', value: inr(trap.totalInterestAndFees), note: 'Interest, fees and tax', tone: 'red', ratio: trap.totalInterestAndFees / total },
    { label: 'Your smart plan cost', value: inr(smart.totalInterestAndFees), note: `Cleared in ${yrs(smart.monthsToPayoff, smart.cappedAtLimit)}`, tone: 'blue', ratio: smart.totalInterestAndFees / total },
    { label: 'You save', value: inr(saved), note: `${monthsSaved} months sooner`, tone: 'green', ratio: saved / total }
  ];
  return (
    <section className="fp-card s-7" id="breakdown" aria-label="Cost breakdown">
      <CardHead icon="receipt" title="Cost breakdown" sub="Each bar shows the share of what the minimum-due path costs you" />
      <div className="fp-metrics">
        {metrics.map(m => (
          <div className={`fp-metric tone-${m.tone}`} key={m.label}>
            <span className="label">{m.label}</span>
            <span className="num">{m.value}</span>
            <span className="note">{m.note}</span>
            <Ticks ratio={m.ratio} />
          </div>
        ))}
      </div>
    </section>
  );
}

/** Predatory-clause chips and the verified MITC source clauses. */
export function TrapsCard({ trap, terms }: { trap: SimulationResult; terms: CardTerms }) {
  return (
    <section className="fp-card alt s-12" id="traps" aria-label="Traps found in this card">
      <div className="fp-traps">
        <div className="fp-titleblock">
          <span className="fp-tile" aria-hidden="true" style={{ background: '#fff' }}>
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"><path d="M12 4l9 16H3L12 4zM12 10v4M12 17v.5" /></svg>
          </span>
          <div>
            <h2 className="fp-h2">Traps found in this card</h2>
            <p className="fp-sub">Clauses that raise the real cost of borrowing</p>
          </div>
        </div>
        <div className="fp-chips">
          {trap.traps.length
            ? trap.traps.map((t, i) => <span className="fp-chip" key={i}>{t}</span>)
            : <span className="fp-chip ok">No predatory traps detected</span>}
        </div>
      </div>
      {terms.sourceClauses?.length > 0 && (
        <details className="fp-details">
          <summary>Verified MITC source clauses ({terms.sourceClauses.length})</summary>
          <ul>{terms.sourceClauses.map((c, i) => <li key={i}>"{c}"</li>)}</ul>
        </details>
      )}
    </section>
  );
}
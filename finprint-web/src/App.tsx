import { useEffect, useState } from 'react';
import { Alert, Form, Spinner } from 'react-bootstrap';
import { analyzeCard, createReport, getPresets, getReport, runSimulation, type CardTerms, type SimulationResult } from './api/finprint';
import { BreakdownCard, HeroCard, TrapsCard } from './components/DebtShockSummary';
import { CostAreaCard, TotalsBarCard } from './components/PayoffChart';
import { CardHead } from './components/ui';
import { inrShort } from './lib/format';

const TILE_COLORS = ['var(--red)', 'var(--navy)', 'var(--blue-deep)'];
const pct = (v: number, min: number, max: number) => `${Math.max(0, Math.min(100, ((v - min) / (max - min)) * 100))}%`;

export default function App() {
  const [presets, setPresets] = useState<CardTerms[]>([]);
  const [terms, setTerms] = useState<CardTerms | null>(null);
  const [spend, setSpend] = useState(50000);
  const [monthlyPay, setMonthlyPay] = useState(6000);
  const [missedMonth, setMissedMonth] = useState(0);
  const [file, setFile] = useState<File | null>(null);
  const [rawText, setRawText] = useState('');
  const [trap, setTrap] = useState<SimulationResult | null>(null);
  const [smart, setSmart] = useState<SimulationResult | null>(null);
  const [status, setStatus] = useState<{ type: 'danger' | 'success'; msg: string } | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const id = new URLSearchParams(window.location.search).get('report');
    getPresets().then(list => { setPresets(list); if (!id && list[0]) setTerms(list[0]); }).catch(() => setStatus({ type: 'danger', msg: 'Start finprint-api on port 8080 first.' }));
    if (id) getReport(id).then(r => { setTerms(r.request.terms); setSpend(r.request.spend); setMonthlyPay(r.request.monthlyPay ?? 6000); setMissedMonth(r.request.missedMonth); }).catch(() => setStatus({ type: 'danger', msg: 'Shared report not found.' }));
  }, []);

  useEffect(() => {
    if (!terms) return;
    const t = setTimeout(() => {
      Promise.all([
        runSimulation({ spend, monthlyPay: null, missedMonth, terms }),
        runSimulation({ spend, monthlyPay, missedMonth, terms })
      ]).then(([tr, sm]) => { setTrap(tr); setSmart(sm); }).catch(() => setStatus({ type: 'danger', msg: 'Simulation failed.' }));
    }, 150);
    return () => clearTimeout(t);
  }, [terms, spend, monthlyPay, missedMonth]);

  const onAnalyze = async () => {
    setLoading(true); setStatus(null);
    try {
      const res = await analyzeCard(file, file ? undefined : rawText);
      setTerms(res.terms);
      setStatus({ type: 'success', msg: `Extracted ${res.terms.cardName} (${res.terms.annualApr}% APR)` });
    } catch (e: any) {
      setStatus({ type: 'danger', msg: e?.response?.data?.error || 'PDF/Text analysis failed (check GEMINI_API_KEY).' });
    } finally { setLoading(false); }
  };

  const onShare = async () => {
    if (!terms) return;
    const { reportId } = await createReport({ spend, monthlyPay, missedMonth, terms });
    const url = `${window.location.origin}/?report=${reportId}`;
    navigator.clipboard?.writeText(url).catch(() => { });
    setStatus({ type: 'success', msg: `Shareable link copied: ${url}` });
  };

  const ready = terms && trap && smart;
  const payValue = Math.min(monthlyPay, spend);

  return (
    <div className="fp-page">
      <div className="fp-shell">
        <header className="fp-nav">
          <a className="fp-logo" href="#top"><span className="fp-logo-mark">F</span>FinPrint</a>
          <nav className="fp-links" aria-label="Sections">
            <a href="#card">Card</a>
            <a href="#traps">Traps</a>
            <a href="#simulator">Simulator</a>
            <a href="#breakdown">Breakdown</a>
          </nav>
          <div className="fp-nav-end">
            <button className="fp-btn dark" onClick={onShare} disabled={!terms}>Share report</button>
          </div>
        </header>

        {status && <Alert variant={status.type} className="fp-alert" dismissible onClose={() => setStatus(null)}>{status.msg}</Alert>}

        <main className="fp-grid" id="top">
          {ready
            ? <HeroCard spend={spend} trap={trap} smart={smart} />
            : <section className="fp-card empty s-7">Loading presets...</section>}

          <section className="fp-card plain s-5" id="card" aria-label="Choose a card">
            <div className="fp-section-head">
              <h2 className="fp-h2">Choose a card</h2>
              <p className="fp-sub">Pick a sample or upload your MITC document</p>
            </div>
            <div className="fp-presets" role="list">
              {presets.map((p, i) => {
                const active = terms?.cardName === p.cardName;
                return (
                  <button key={p.cardName} role="listitem" className={`fp-preset ${active ? 'active' : ''}`} aria-pressed={active} onClick={() => setTerms(p)}>
                    <span className="fp-preset-tile" style={{ background: TILE_COLORS[i % TILE_COLORS.length] }} aria-hidden="true">{p.cardName.charAt(0)}</span>
                    <span>
                      <span className="fp-preset-name">{p.cardName}</span>
                      <span className="fp-preset-note">{active ? 'Selected' : 'Sample card'}</span>
                    </span>
                    <span className={`fp-pill ${active ? 'dark' : ''}`}>{p.annualApr}% APR</span>
                  </button>
                );
              })}
            </div>
            <div className="fp-well">
              <Form.Group>
                <label className="fp-label" htmlFor="mitc-file">Upload MITC PDF (under 5 MB)</label>
                <Form.Control id="mitc-file" className="fp-input" type="file" accept="application/pdf" disabled={loading} onChange={e => { setRawText(''); setFile((e.target as HTMLInputElement).files?.[0] ?? null); }} />
              </Form.Group>
              <hr className="fp-divider" />
              <label className="fp-label" htmlFor="mitc-text">Or paste fee and APR terms</label>
              <Form.Control id="mitc-text" as="textarea" rows={3} className="fp-input mb-3" placeholder="Or paste fee and APR terms here..." value={rawText} onChange={e => { setFile(null); setRawText(e.target.value); }} />
              <button className="fp-btn dark block" disabled={loading || (!file && !rawText.trim())} onClick={onAnalyze}>
                {loading ? <Spinner size="sm" /> : file ? 'Analyze PDF with Gemini' : 'Analyze text with Gemini'}
              </button>
            </div>
          </section>

          {ready && <TrapsCard trap={trap} terms={terms} />}

          <section className="fp-card s-5" id="simulator" aria-label="Escape the trap">
            <CardHead icon="sliders" title="Escape the trap" sub="Change the inputs and watch the cost move" />
            <div className="fp-field">
              <div className="fp-field-head"><label htmlFor="spend">Card spend</label><strong>₹{spend.toLocaleString('en-IN')}</strong></div>
              <input id="spend" className="fp-range" type="range" min={5000} max={200000} step={5000} value={spend} style={{ ['--pct' as string]: pct(spend, 5000, 200000) }} onChange={e => setSpend(Number(e.target.value))} />
              <div className="fp-range-scale"><span>{inrShort(5000)}</span><span>{inrShort(200000)}</span></div>
            </div>
            <div className="fp-field">
              <div className="fp-field-head"><label htmlFor="pay">Monthly payment</label><strong>₹{monthlyPay.toLocaleString('en-IN')}/mo</strong></div>
              <input id="pay" className="fp-range" type="range" min={1000} max={spend} step={500} value={payValue} style={{ ['--pct' as string]: pct(payValue, 1000, spend) }} onChange={e => setMonthlyPay(Number(e.target.value))} />
              <div className="fp-range-scale"><span>{inrShort(1000)}</span><span>{inrShort(spend)}</span></div>
            </div>
            <label className="fp-toggle">
              <span><strong>Simulate 1 missed payment</strong><small>Month 2 late fee</small></span>
              <input type="checkbox" role="switch" checked={missedMonth === 2} onChange={e => setMissedMonth(e.target.checked ? 2 : 0)} />
              <span className="fp-switch" aria-hidden="true" />
            </label>
          </section>

          {ready && (
            <>
              <BreakdownCard trap={trap} smart={smart} />
              <CostAreaCard trap={trap} />
              <TotalsBarCard spend={spend} trap={trap} smart={smart} />
            </>
          )}
        </main>
      </div>
    </div>
  );
}
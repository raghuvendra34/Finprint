import { Area, AreaChart, Bar, BarChart, CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { SimulationResult } from '../api/finprint';
import { inr, inrShort } from '../lib/format';
import { CardHead, Legend } from './ui';

const C = { red: '#d9552b', blue: '#7e9bc9', blueDeep: '#5d7db3', navy: '#15171f', grid: '#e7e9ed', axis: '#8b8f99' };

const axis = { stroke: C.axis, fontSize: 12, tickLine: false, axisLine: false } as const;

// Dark pill tooltip + soft capsule cursor, after the reference's selected-day marker.
const tip = {
  contentStyle: { background: C.navy, border: 'none', borderRadius: 16, padding: '10px 14px', boxShadow: '0 12px 32px -8px rgba(22,23,27,0.35)' },
  labelStyle: { color: '#9aa0ad', fontSize: 12, marginBottom: 4 },
  itemStyle: { color: '#fff', fontSize: 13, padding: 0 },
  cursor: { stroke: 'rgba(22,23,27,0.06)', strokeWidth: 28, strokeLinecap: 'round' as const }
};

/** Dots on a handful of months plus the final point, instead of one per month. */
const sparseDot = (color: string, step: number, lastIndex: number) => (p: any) => {
  const { cx, cy, payload } = p;
  const key = `dot-${color}-${payload?.month}`;
  const index = Number(String(payload?.month ?? '').replace('M', '')) - 1; // "M12" -> 11
  if (cx == null || cy == null || !(index >= 0) || (index % step !== 0 && index !== lastIndex)) return <g key={key} />;
  return <circle key={key} cx={cx} cy={cy} r={4} fill={color} stroke="#fff" strokeWidth={2} />;
};
const activeDot = { r: 6, stroke: '#fff', strokeWidth: 2 };

export const balanceLegend = [
  { label: 'Min-due trap', color: C.red },
  { label: 'Smart plan', color: C.blue }
];

export function BalanceChart({ trap, smart }: { trap: SimulationResult; smart: SimulationResult }) {
  const n = Math.max(trap.schedule.length, smart.schedule.length);
  const data = Array.from({ length: n }, (_, i) => ({
    month: `M${i + 1}`,
    minDue: trap.schedule[i]?.closing ?? null,
    smartPay: smart.schedule[i]?.closing ?? null
  }));
  const step = Math.max(1, Math.round(n / 8));

  return (
    <div className="fp-chart" style={{ height: 300 }} role="img" aria-label="Line chart of remaining balance each month for the minimum-due trap and your smart plan">
      <ResponsiveContainer>
        <LineChart data={data} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
          <CartesianGrid stroke={C.grid} vertical={false} />
          <XAxis dataKey="month" {...axis} interval="preserveStartEnd" minTickGap={32} tickMargin={12} />
          <YAxis {...axis} tickFormatter={inrShort} width={56} tickMargin={8} domain={[0, 'auto']} />
          <Tooltip {...tip} formatter={v => inr(Number(v))} />
          <Line type="monotone" dataKey="minDue" name="Min-due trap" stroke={C.red} strokeWidth={2} dot={sparseDot(C.red, step, trap.schedule.length - 1)} activeDot={activeDot} />
          <Line type="monotone" dataKey="smartPay" name="Smart plan" stroke={C.blue} strokeWidth={2} dot={sparseDot(C.blue, step, smart.schedule.length - 1)} activeDot={activeDot} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}

export function CostAreaCard({ trap }: { trap: SimulationResult }) {
  const costs = trap.schedule.map(s => ({ month: `M${s.month}`, interest: s.interest, fees: s.fees, tax: s.tax }));
  const series = [
    { key: 'interest', name: 'Interest', color: C.red },
    { key: 'fees', name: 'Fees', color: C.navy },
    { key: 'tax', name: 'Tax', color: C.blue }
  ];
  return (
    <section className="fp-card s-7" aria-label="Where the extra money goes">
      <CardHead icon="layers" title="Where the extra money goes" sub="Monthly interest, fees and tax if you only pay the minimum due" />
      <Legend items={series.map(s => ({ label: s.name, color: s.color }))} />
      <div className="fp-chart" style={{ height: 280 }} role="img" aria-label="Stacked area chart of monthly interest, fees and tax">
        <ResponsiveContainer>
          <AreaChart data={costs} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
            <CartesianGrid stroke={C.grid} vertical={false} />
            <XAxis dataKey="month" {...axis} interval="preserveStartEnd" minTickGap={32} tickMargin={12} />
            <YAxis {...axis} tickFormatter={inrShort} width={56} tickMargin={8} domain={[0, 'auto']} />
            <Tooltip {...tip} formatter={v => inr(Number(v))} />
            {series.map(s => (
              <Area key={s.key} type="monotone" stackId="c" dataKey={s.key} name={s.name} stroke={s.color} strokeWidth={2} fill={s.color} fillOpacity={0.16} dot={false} activeDot={activeDot} />
            ))}
          </AreaChart>
        </ResponsiveContainer>
      </div>
    </section>
  );
}

export function TotalsBarCard({ spend, trap, smart }: { spend: number; trap: SimulationResult; smart: SimulationResult }) {
  const totals = [
    { name: 'Min-due only', principal: Math.max(0, trap.totalPaid - trap.totalInterestAndFees), extra: trap.totalInterestAndFees },
    { name: 'Smart plan', principal: Math.max(0, smart.totalPaid - smart.totalInterestAndFees), extra: smart.totalInterestAndFees }
  ];
  return (
    <section className="fp-card s-5" aria-label="What you pay in total">
      <CardHead icon="bars" title="What you pay in total" sub={`Your ${inr(spend)} spend plus the cost of borrowing it`} />
      <Legend items={[{ label: 'Your spend', color: C.blue }, { label: 'Interest, fees and tax', color: C.red }]} />
      <div className="fp-chart" style={{ height: 280 }} role="img" aria-label="Stacked bar chart comparing total paid under each plan">
        <ResponsiveContainer>
          <BarChart data={totals} margin={{ top: 8, right: 8, left: 0, bottom: 0 }} barSize={64}>
            <CartesianGrid stroke={C.grid} vertical={false} />
            <XAxis dataKey="name" {...axis} tickMargin={12} />
            <YAxis {...axis} tickFormatter={inrShort} width={56} tickMargin={8} domain={[0, 'auto']} />
            <Tooltip {...tip} cursor={{ fill: 'rgba(22,23,27,0.04)' }} formatter={v => inr(Number(v))} />
            <Bar dataKey="principal" stackId="t" name="Your spend" fill={C.blue} radius={[0, 0, 20, 20]} />
            <Bar dataKey="extra" stackId="t" name="Interest, fees and tax" fill={C.red} radius={[20, 20, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </section>
  );
}
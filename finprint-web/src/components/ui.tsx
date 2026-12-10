import type { ReactNode } from 'react';

export type Tone = 'ink' | 'red' | 'blue' | 'green';

const PATHS: Record<string, string> = {
    trend: 'M3 17l6-6 4 4 8-8M15 7h6v6',
    sliders: 'M4 7h10M18 7h2M4 17h2M10 17h10M14 5v4M8 15v4',
    receipt: 'M6 3h12v18l-3-2-3 2-3-2-3 2V3zM9 8h6M9 12h6',
    alert: 'M12 4l9 16H3L12 4zM12 10v4M12 17v.5',
    layers: 'M12 4l9 5-9 5-9-5 9-5zM3 14l9 5 9-5',
    bars: 'M6 20V10M12 20V4M18 20v-7',
    card: 'M3 6h18v12H3zM3 10h18'
};

export function Icon({ name }: { name: keyof typeof PATHS | string }) {
    return (
        <span className="fp-tile" aria-hidden="true">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round">
                <path d={PATHS[name]} />
            </svg>
        </span>
    );
}

export function CardHead({ icon, title, sub, large }: { icon: string; title: string; sub?: ReactNode; large?: boolean }) {
    const Tag = large ? 'h1' : 'h2';
    return (
        <div className="fp-head">
            <div className={`fp-titleblock ${large ? 'lg' : ''}`}>
                <Icon name={icon} />
                <div>
                    <Tag className={large ? 'fp-h1' : 'fp-h2'}>{title}</Tag>
                    {sub && <p className="fp-sub">{sub}</p>}
                </div>
            </div>
        </div>
    );
}

export function Legend({ items }: { items: { label: string; color: string }[] }) {
    return (
        <div className="fp-legend">
            {items.map(i => (
                <span className="fp-pill" key={i.label}><span className="dot" style={{ background: i.color }} />{i.label}</span>
            ))}
        </div>
    );
}

/** Barcode-style meter, echoing the reference's "Proposal Progress" ticks. */
export function Ticks({ ratio, count = 36 }: { ratio: number; count?: number }) {
    const r = Number.isFinite(ratio) ? Math.min(1, Math.max(0, ratio)) : 0;
    const filled = Math.max(r > 0 ? 1 : 0, Math.round(r * count));
    return (
        <div className="fp-ticks" aria-hidden="true">
            {Array.from({ length: count }, (_, i) => <span key={i} className={i < filled ? 'on' : ''} />)}
        </div>
    );
}
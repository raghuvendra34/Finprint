export const inr = (n: number) => `₹${Math.round(n).toLocaleString('en-IN')}`;

/** Compact axis label: ₹550, ₹1.1k, ₹60k, ₹120k — one consistent unit, no rounding collisions. */
export const inrShort = (n: number) => (n >= 1000 ? `₹${+(n / 1000).toFixed(1)}k` : `₹${Math.round(n)}`);

export const yrs = (m: number, cap: boolean) =>
    cap ? '60+ mos' : m >= 12 ? `${Math.floor(m / 12)}y ${m % 12}m` : `${m} mos`;


export const theme = {
  /* ---- Brand : Primary (actions, links, focus, highlights) ------------- */
  primary: {
    base: '#2563EB',
    hover: '#1D4ED8',
    dark: '#1E40AF',
    soft: '#EFF4FF', // tinted background for subtle emphasis
    text: '#FFFFFF', // text that sits on a primary fill
    ring: 'rgba(37, 99, 235, 0.18)', // focus ring
  },

  /* ---- Brand : Secondary (headers, dark surfaces, chat, landing) ------- */
  secondary: {
    base: '#0F172A',
    hover: '#1E293B',
    soft: '#F1F5F9',
    text: '#FFFFFF',
  },

  /* ---- Accent (amber highlights, "waiting" emphasis) ------------------- */
  accent: {
    base: '#D97706',
    soft: '#FEF3C7',
    border: '#FDE68A',
  },

  /* ---- Surfaces & canvas ----------------------------------------------- */
  surface: {
    base: '#FFFFFF', // cards, panels
    hover: '#F8FAFC',
    canvas: '#F8FAFC', // page background
    canvasAlt: '#F1F5F9', // inset fields, subtle fills
    canvasSubtle: '#E8EEF4',
  },

  /* ---- Text ------------------------------------------------------------ */
  text: {
    primary: '#1E293B',
    secondary: '#475569',
    meta: '#64748B',
    muted: '#94A3B8',
    inverted: '#FFFFFF',
  },

  /* ---- Borders --------------------------------------------------------- */
  border: {
    base: '#E2E8F0',
    strong: '#CBD5E1',
  },

  /* ---- Status / feedback ----------------------------------------------- */
  status: {
    success: '#16A34A',
    successSoft: '#DCFCE7',
    successBorder: 'rgba(22, 163, 74, 0.25)',
    warning: '#D97706',
    warningSoft: '#FEF3C7',
    danger: '#DC2626',
    dangerSoft: '#FEE2E2',
  },

  /* ---- Severity scale (triage: 1 = mild → 5 = critical) ---------------- */
  severity: {
    s1: { base: '#16A34A', soft: '#DCFCE7' },
    s2: { base: '#65A30D', soft: '#ECFCCB' },
    s3: { base: '#CA8A04', soft: '#FEF9C3' },
    s4: { base: '#EA580C', soft: '#FFEDD5' },
    s5: { base: '#DC2626', soft: '#FEE2E2' },
  },

  /* ---- Spacing scale --------------------------------------------------- */
  spacing: {
    xs: '4px',
    sm: '8px',
    md: '16px',
    lg: '24px',
    xl: '32px',
  },

  /* ---- Corner radii ---------------------------------------------------- */
  radius: {
    xs: '6px',
    sm: '8px',
    md: '10px',
    lg: '14px',
    pill: '9999px',
  },

  /* ---- Elevation / shadows (soft, layered) ----------------------------- */
  shadow: {
    sm: '0 1px 2px rgba(15, 23, 42, 0.04)',
    subtle: '0 1px 3px rgba(15, 23, 42, 0.06)',
    md: '0 4px 12px rgba(15, 23, 42, 0.08)',
    hover: '0 8px 24px rgba(15, 23, 42, 0.10)',
    lg: '0 16px 40px rgba(15, 23, 42, 0.14)',
  },

  /* ---- Typography ------------------------------------------------------ */
  font: {
    family:
      "'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif",
    mono: "ui-monospace, SFMono-Regular, Consolas, 'Liberation Mono', monospace",
  },

  /* ---- Motion ---------------------------------------------------------- */
  transition: {
    fast: '0.15s ease',
    base: '0.2s ease',
    spring: '0.35s cubic-bezier(0.16, 1, 0.3, 1)',
  },

  /* ---- Gradients & glows (hero, brand surfaces, floating widget) ------- */
  gradient: {
    brand: 'linear-gradient(135deg, #2563EB 0%, #1E40AF 100%)',
    hero: 'linear-gradient(180deg, #FFFFFF 0%, #EFF4FF 60%, #F8FAFC 100%)',
    sheen: 'linear-gradient(135deg, rgba(37,99,235,0.08) 0%, rgba(37,99,235,0) 60%)',
  },
  glow: {
    primary: '0 10px 30px rgba(37, 99, 235, 0.35)',
  },
} as const;

/**
 * Flat map of CSS custom properties derived from `theme`.
 * These are the exact token names every stylesheet consumes via `var(--…)`.
 */
export const cssVariables: Record<string, string> = {
  /* Surfaces */
  '--color-canvas-base': theme.surface.canvas,
  '--color-canvas-alt': theme.surface.canvasAlt,
  '--color-canvas-subtle': theme.surface.canvasSubtle,
  '--color-canvas-spotlight': theme.surface.base,
  '--color-surface': theme.surface.base,
  '--color-surface-hover': theme.surface.hover,
  '--color-surface-elevated': theme.surface.base,
  '--color-bg': theme.surface.canvas,
  '--color-bg-alt': theme.surface.canvasAlt,

  /* Text */
  '--color-text-primary': theme.text.primary,
  '--color-text-secondary': theme.text.secondary,
  '--color-text-meta': theme.text.meta,
  '--color-text-dim': theme.text.meta,
  '--color-text-muted': theme.text.muted,
  '--color-text-inverted': theme.text.inverted,
  '--color-text': theme.text.primary,

  /* Borders */
  '--color-border': theme.border.base,
  '--color-border-card': theme.border.base,
  '--color-border-delicate': theme.border.base,
  '--color-border-spotlight': theme.border.strong,

  /* Primary */
  '--color-primary': theme.primary.base,
  '--color-primary-hover': theme.primary.hover,
  '--color-primary-dark': theme.primary.dark,
  '--color-primary-soft': theme.primary.soft,
  '--color-primary-text': theme.primary.text,
  '--color-focus-ring': theme.primary.ring,

  /* Secondary */
  '--color-secondary': theme.secondary.base,
  '--color-secondary-hover': theme.secondary.hover,
  '--color-secondary-soft': theme.secondary.soft,
  '--color-secondary-text': theme.secondary.text,

  /* Accent */
  '--color-accent-amber': theme.accent.base,
  '--color-accent-gold': theme.accent.base,
  '--color-accent-gold-bg': theme.accent.soft,
  '--color-accent-gold-border': theme.accent.border,

  /* Status */
  '--color-success': theme.status.success,
  '--color-success-bg': theme.status.successSoft,
  '--color-success-border': theme.status.successBorder,
  '--color-warning': theme.status.warning,
  '--color-warning-bg': theme.status.warningSoft,
  '--color-danger': theme.status.danger,
  '--color-danger-bg': theme.status.dangerSoft,

  /* Severity scale */
  '--color-severity-1': theme.severity.s1.base,
  '--color-severity-1-bg': theme.severity.s1.soft,
  '--color-severity-2': theme.severity.s2.base,
  '--color-severity-2-bg': theme.severity.s2.soft,
  '--color-severity-3': theme.severity.s3.base,
  '--color-severity-3-bg': theme.severity.s3.soft,
  '--color-severity-4': theme.severity.s4.base,
  '--color-severity-4-bg': theme.severity.s4.soft,
  '--color-severity-5': theme.severity.s5.base,
  '--color-severity-5-bg': theme.severity.s5.soft,

  /* Spacing */
  '--spacing-xs': theme.spacing.xs,
  '--spacing-sm': theme.spacing.sm,
  '--spacing-md': theme.spacing.md,
  '--spacing-lg': theme.spacing.lg,
  '--spacing-xl': theme.spacing.xl,

  /* Radii */
  '--radius-sharp': '0px',
  '--radius-xs': theme.radius.xs,
  '--radius-sm': theme.radius.sm,
  '--radius': theme.radius.xs,
  '--radius-md': theme.radius.md,
  '--radius-lg': theme.radius.lg,
  '--radius-card': theme.radius.sm,
  '--radius-pill': theme.radius.pill,
  '--radius-full': theme.radius.pill,

  /* Shadows */
  '--shadow-sm': theme.shadow.sm,
  '--shadow-subtle': theme.shadow.subtle,
  '--shadow-md': theme.shadow.md,
  '--shadow-hover': theme.shadow.hover,
  '--shadow-lg': theme.shadow.lg,

  /* Typography */
  '--font-family': theme.font.family,
  '--font-heading': theme.font.family,
  '--font-mono': theme.font.mono,

  /* Motion */
  '--transition-fast': theme.transition.fast,
  '--transition-base': theme.transition.base,
  '--transition-spring': theme.transition.spring,

  /* Gradients & glows */
  '--gradient-brand': theme.gradient.brand,
  '--gradient-hero': theme.gradient.hero,
  '--gradient-sheen': theme.gradient.sheen,
  '--glow-primary': theme.glow.primary,
};

/**
 * Write every theme token onto the document root as a CSS custom property.
 * Called once at startup (see main.ts) so all stylesheets resolve `var(--…)`.
 */
export function applyTheme(root: HTMLElement = document.documentElement): void {
  for (const [name, value] of Object.entries(cssVariables)) {
    root.style.setProperty(name, value);
  }
}

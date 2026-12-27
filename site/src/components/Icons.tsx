import type { CSSProperties } from "react";

export type RoomKey = "today" | "tasks" | "focus" | "people" | "quotes" | "reminders";

type P = { size?: number; className?: string; style?: CSSProperties; stroke?: number };

const base = (size: number, stroke: number) => ({
  width: size,
  height: size,
  viewBox: "0 0 24 24",
  fill: "none",
  stroke: "currentColor",
  strokeWidth: stroke,
  strokeLinecap: "round" as const,
  strokeLinejoin: "round" as const,
});

export function RoomIcon({
  name,
  size = 20,
  stroke = 1.6,
  className,
  style,
}: P & { name: RoomKey }) {
  const common = { ...base(size, stroke), className, style, "aria-hidden": true };
  switch (name) {
    case "today":
      return (
        <svg {...common}>
          <circle cx="12" cy="12" r="3.6" />
          <path d="M12 3.5v2M12 18.5v2M3.5 12h2M18.5 12h2M6 6l1.4 1.4M16.6 16.6 18 18M18 6l-1.4 1.4M7.4 16.6 6 18" />
        </svg>
      );
    case "tasks":
      return (
        <svg {...common}>
          <rect x="4" y="4" width="16" height="16" rx="4.5" />
          <path d="m8.6 12.3 2.4 2.4 4.5-5" />
        </svg>
      );
    case "focus":
      return (
        <svg {...common}>
          <circle cx="12" cy="13" r="7.2" />
          <path d="M12 9.2V13l2.6 1.6M10 3.6h4" />
        </svg>
      );
    case "people":
      return (
        <svg {...common}>
          <circle cx="9" cy="9" r="3.1" />
          <path d="M3.6 19.4c.4-3 2.5-4.7 5.4-4.7s5 1.7 5.4 4.7" />
          <path d="M15.4 6.2a3 3 0 0 1 0 5.6M17 14.9c2 .5 3.2 2 3.4 4.3" />
        </svg>
      );
    case "quotes":
      return (
        <svg {...common}>
          <path d="M5 6h14a1 1 0 0 1 1 1v8a1 1 0 0 1-1 1h-7l-4 3.2V16H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1z" />
        </svg>
      );
    case "reminders":
      return (
        <svg {...common}>
          <path d="M6 16.5V11a6 6 0 0 1 12 0v5.5l1.6 2H4.4z" />
          <path d="M10 21a2 2 0 0 0 4 0" />
        </svg>
      );
  }
}

export function GithubMark({ size = 18, className }: P) {
  return (
    <svg width={size} height={size} viewBox="0 0 16 16" fill="currentColor" className={className} aria-hidden>
      <path d="M8 0C3.58 0 0 3.58 0 8c0 3.54 2.29 6.53 5.47 7.59.4.07.55-.17.55-.38 0-.19-.01-.82-.01-1.49-2.01.37-2.53-.49-2.69-.94-.09-.23-.48-.94-.82-1.13-.28-.15-.68-.52-.01-.53.63-.01 1.08.58 1.23.82.72 1.21 1.87.87 2.33.66.07-.52.28-.87.51-1.07-1.78-.2-3.64-.89-3.64-3.95 0-.87.31-1.59.82-2.15-.08-.2-.36-1.02.08-2.12 0 0 .67-.21 2.2.82.64-.18 1.32-.27 2-.27s1.36.09 2 .27c1.53-1.04 2.2-.82 2.2-.82.44 1.1.16 1.92.08 2.12.51.56.82 1.27.82 2.15 0 3.07-1.87 3.75-3.65 3.95.29.25.54.73.54 1.48 0 1.07-.01 1.93-.01 2.2 0 .21.15.46.55.38A8.01 8.01 0 0 0 16 8c0-4.42-3.58-8-8-8z" />
    </svg>
  );
}

export function Arrow({ size = 16, className, stroke = 1.6 }: P) {
  return (
    <svg {...base(size, stroke)} className={className} aria-hidden>
      <path d="M5 12h14M13 6l6 6-6 6" />
    </svg>
  );
}

export function Tick({ size = 14, className, stroke = 2.2 }: P) {
  return (
    <svg {...base(size, stroke)} className={className} aria-hidden>
      <path d="m5 12.5 4.5 4.5L19 7.5" />
    </svg>
  );
}

export function Copy({ size = 15, className, stroke = 1.6 }: P) {
  return (
    <svg {...base(size, stroke)} className={className} aria-hidden>
      <rect x="8.5" y="8.5" width="11" height="11" rx="2.5" />
      <path d="M15.5 8.5V6.5a2 2 0 0 0-2-2h-7a2 2 0 0 0-2 2v7a2 2 0 0 0 2 2h2" />
    </svg>
  );
}

export function SunMoon({ dark, size = 16 }: { dark: boolean; size?: number }) {
  return dark ? (
    <svg {...base(size, 1.7)} aria-hidden>
      <circle cx="12" cy="12" r="3.6" />
      <path d="M12 3.5v2M12 18.5v2M3.5 12h2M18.5 12h2M6 6l1.4 1.4M16.6 16.6 18 18M18 6l-1.4 1.4M7.4 16.6 6 18" />
    </svg>
  ) : (
    <svg {...base(size, 1.7)} aria-hidden>
      <path d="M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z" />
    </svg>
  );
}

/**
 * The mark: a tomato squircle with two sleeping eyes and a small mouth — the same geometry as
 * `LogoMark` in the app, on the same 40-unit grid, so the icon on this page and the icon on the
 * launcher are one shape.
 */
export function Mark({ size = 26, awake = false }: { size?: number; awake?: boolean }) {
  return (
    <svg width={size} height={size} viewBox="0 0 40 40" fill="none" aria-hidden>
      <rect x="2" y="2" width="36" height="36" rx="12" fill="#ee5b37" />
      <rect x="2" y="2" width="36" height="36" rx="12" stroke="var(--ink)" strokeWidth="2.5" />
      {awake ? (
        <>
          <circle cx="13.8" cy="17.2" r="2.6" fill="var(--ink)" />
          <circle cx="26.2" cy="17.2" r="2.6" fill="var(--ink)" />
        </>
      ) : (
        <>
          <ellipse cx="13.8" cy="17.2" rx="2.7" ry="2.2" fill="var(--ink)" />
          <ellipse cx="26.2" cy="17.2" rx="2.7" ry="2.2" fill="var(--ink)" />
        </>
      )}
      <path
        d="M15.4 25.6q4.6 4.2 9.2 0"
        stroke="var(--ink)"
        strokeWidth="2.5"
        strokeLinecap="round"
      />
    </svg>
  );
}

/**
 * The web mockup's mark, kept as the backup the way `WebLogoMark` is in the app: a progress ring
 * that has not quite finished. It is sharper on a 512px canvas and mush below 32dp, which is why
 * it is not the mark any more. Swap this for [Mark] to go back.
 */
export function MarkRing({ size = 26 }: { size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 32 32" fill="none" aria-hidden>
      <circle cx="17.5" cy="17.5" r="10" stroke="var(--border)" strokeWidth="2" />
      <circle cx="14.5" cy="14.5" r="10" stroke="var(--track)" strokeWidth="3.4" />
      <path d="M14.5 4.5a10 10 0 0 1 10 10" stroke="var(--accent)" strokeWidth="3.4" strokeLinecap="round" />
    </svg>
  );
}

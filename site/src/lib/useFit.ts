import { useEffect, useRef, useState } from "react";

/** Scale a fixed-size design box to whatever space its container gives it. */
export function useFit<T extends HTMLElement>(designW: number, designH: number, max = 1.2) {
  const ref = useRef<T>(null);
  const [scale, setScale] = useState(0.8);

  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    const measure = () => {
      const r = el.getBoundingClientRect();
      setScale(Math.max(0.3, Math.min(max, r.width / designW, r.height / designH)));
    };
    measure();
    const ro = new ResizeObserver(measure);
    ro.observe(el);
    return () => ro.disconnect();
  }, [designW, designH, max]);

  return [ref, scale] as const;
}

export const clamp = (v: number, a = 0, b = 1) => Math.min(b, Math.max(a, v));
export const ease = (t: number) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2);

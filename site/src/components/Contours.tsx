import { useEffect, useRef } from "react";
import { noise3 } from "../lib/noise";

const CELL = 15;
const LEVELS = 13;

/**
 * A topographic field fixed behind the whole page.
 * The third noise axis is scroll depth, so descending the page literally moves you
 * through the terrain: contours merge, split and re-form instead of sliding past.
 */
export default function Contours() {
  const ref = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const canvas = ref.current;
    if (!canvas) return;
    const ctx = canvas.getContext("2d");
    if (!ctx) return;

    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let w = 0;
    let h = 0;
    let cols = 0;
    let rows = 0;
    let field = new Float32Array(0);
    let raf = 0;
    let last = 0;
    let rgb = "155,163,148";
    let px = 0;
    let py = 0;
    let tx = 0;
    let ty = 0;
    let tick = 0;

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const box = canvas.parentElement!.getBoundingClientRect();
      w = Math.max(1, Math.round(box.width));
      h = Math.max(1, Math.round(box.height));
      canvas.width = Math.floor(w * dpr);
      canvas.height = Math.floor(h * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      cols = Math.ceil(w / CELL) + 2;
      rows = Math.ceil(h / CELL) + 2;
      field = new Float32Array(cols * rows);
    };

    const draw = (time: number) => {
      const depth = window.scrollY / 1100;
      const t = reduce ? 0 : time * 0.00005;
      const ox = px * 0.35;
      const oy = py * 0.35;
      const s = 0.0036 * CELL;

      let min = Infinity;
      let max = -Infinity;
      for (let j = 0; j < rows; j++) {
        for (let i = 0; i < cols; i++) {
          const x = (i + ox) * s;
          const y = (j + oy) * s;
          const v =
            noise3(x, y, depth + t) * 0.72 +
            noise3(x * 2.1 + 17, y * 2.1 - 9, depth * 1.4 + t * 1.6) * 0.28;
          field[j * cols + i] = v;
          if (v < min) min = v;
          if (v > max) max = v;
        }
      }

      ctx.clearRect(0, 0, w, h);
      ctx.lineJoin = "round";
      ctx.lineCap = "round";
      const span = 0.62;
      for (let l = 0; l < LEVELS; l++) {
        const level = -span + (l / (LEVELS - 1)) * span * 2;
        const index = l % 4 === 0;
        ctx.beginPath();
        for (let j = 0; j < rows - 1; j++) {
          for (let i = 0; i < cols - 1; i++) {
            const a = field[j * cols + i];
            const b = field[j * cols + i + 1];
            const c = field[(j + 1) * cols + i + 1];
            const d = field[(j + 1) * cols + i];
            let code = 0;
            if (a > level) code |= 8;
            if (b > level) code |= 4;
            if (c > level) code |= 2;
            if (d > level) code |= 1;
            if (code === 0 || code === 15) continue;
            const x0 = i * CELL - CELL;
            const y0 = j * CELL - CELL;
            // edge midpoints, interpolated
            const top = [x0 + ((level - a) / (b - a)) * CELL, y0] as const;
            const right = [x0 + CELL, y0 + ((level - b) / (c - b)) * CELL] as const;
            const bottom = [x0 + ((level - d) / (c - d)) * CELL, y0 + CELL] as const;
            const left = [x0, y0 + ((level - a) / (d - a)) * CELL] as const;
            const seg = (p: readonly [number, number], q: readonly [number, number]) => {
              ctx.moveTo(p[0], p[1]);
              ctx.lineTo(q[0], q[1]);
            };
            switch (code) {
              case 1:
              case 14:
                seg(left, bottom);
                break;
              case 2:
              case 13:
                seg(bottom, right);
                break;
              case 3:
              case 12:
                seg(left, right);
                break;
              case 4:
              case 11:
                seg(top, right);
                break;
              case 5:
                seg(left, top);
                seg(bottom, right);
                break;
              case 6:
              case 9:
                seg(top, bottom);
                break;
              case 7:
              case 8:
                seg(left, top);
                break;
              case 10:
                seg(top, right);
                seg(left, bottom);
                break;
            }
          }
        }
        ctx.strokeStyle = `rgba(${rgb},${index ? 0.2 : 0.085})`;
        ctx.lineWidth = index ? 1.1 : 0.8;
        ctx.stroke();
      }
    };

    const loop = (time: number) => {
      raf = requestAnimationFrame(loop);
      px += (tx - px) * 0.04;
      py += (ty - py) * 0.04;
      if (time - last < 42) return;
      last = time;
      if (++tick % 20 === 0) {
        const v = getComputedStyle(document.documentElement).getPropertyValue("--contour").trim();
        if (v) rgb = v.replace(/\s/g, "");
      }
      draw(time);
    };

    const onMove = (e: PointerEvent) => {
      tx = (e.clientX / Math.max(1, w) - 0.5) * 8;
      ty = (e.clientY / Math.max(1, h) - 0.5) * 8;
    };
    const onScroll = () => {
      if (reduce) draw(0);
    };

    resize();
    const v = getComputedStyle(document.documentElement).getPropertyValue("--contour").trim();
    if (v) rgb = v.replace(/\s/g, "");
    draw(0);
    if (!reduce) raf = requestAnimationFrame(loop);

    window.addEventListener("resize", resize);
    window.addEventListener("scroll", onScroll, { passive: true });
    window.addEventListener("pointermove", onMove, { passive: true });
    const mo = new MutationObserver(() => {
      const nv = getComputedStyle(document.documentElement).getPropertyValue("--contour").trim();
      if (nv) rgb = nv.replace(/\s/g, "");
      draw(performance.now());
    });
    mo.observe(document.documentElement, { attributes: true, attributeFilter: ["data-theme"] });

    return () => {
      cancelAnimationFrame(raf);
      mo.disconnect();
      window.removeEventListener("resize", resize);
      window.removeEventListener("scroll", onScroll);
      window.removeEventListener("pointermove", onMove);
    };
  }, []);

  return (
    <div className="pointer-events-none fixed inset-0 z-0" aria-hidden>
      <canvas ref={ref} className="absolute inset-0 h-full w-full" />
      <div
        className="absolute inset-0"
        style={{
          background:
            "radial-gradient(ellipse 120% 80% at 50% 0%, transparent 40%, var(--bg) 100%), linear-gradient(to bottom, transparent 70%, var(--bg) 100%)",
          opacity: 0.55,
        }}
      />
    </div>
  );
}

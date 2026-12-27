import { useEffect, useRef, useState } from "react";
import { clamp, ease, useFit } from "../lib/useFit";

const TOTAL = 25 * 60;
const R = 150;
const CIRC = 2 * Math.PI * R;

const fmt = (s: number) => {
  const t = Math.max(0, Math.floor(s));
  return `${String(Math.floor(t / 60)).padStart(2, "0")}:${String(t % 60).padStart(2, "0")}`;
};

export default function Breath() {
  const [mode, setMode] = useState<"pomodoro" | "flow">("pomodoro");
  const [running, setRunning] = useState(false);
  const [elapsed, setElapsed] = useState(0);
  const [phase, setPhase] = useState<"in" | "out">("in");
  const elapsedRef = useRef(0);
  const sectionRef = useRef<HTMLElement>(null);
  const tiltRef = useRef<HTMLDivElement>(null);
  const haloA = useRef<HTMLDivElement>(null);
  const haloB = useRef<HTMLDivElement>(null);
  const plate = useRef<HTMLDivElement>(null);
  const seen = useRef(false);
  const [fitRef, scale] = useFit<HTMLDivElement>(520, 520, 1.1);

  const done = mode === "pomodoro" && elapsed >= TOTAL;

  // the clock
  useEffect(() => {
    if (!running) return;
    let last = Date.now();
    const id = window.setInterval(() => {
      const now = Date.now();
      const next = elapsedRef.current + (now - last) / 1000;
      last = now;
      if (mode === "pomodoro" && next >= TOTAL) {
        elapsedRef.current = TOTAL;
        setElapsed(TOTAL);
        setRunning(false);
        return;
      }
      elapsedRef.current = next;
      setElapsed(next);
    }, 200);
    return () => window.clearInterval(id);
  }, [running, mode]);

  // the breath: four in, six out. The same clock drives the rings and the label.
  useEffect(() => {
    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const el = sectionRef.current;
    if (!el) return;
    const io = new IntersectionObserver(([e]) => (seen.current = e.isIntersecting), { threshold: 0 });
    io.observe(el);
    let raf = 0;
    let lastPhase: "in" | "out" = "in";
    const frame = (t: number) => {
      raf = requestAnimationFrame(frame);
      if (!seen.current) return;
      const c = (t % 10000) / 10000;
      let b = c < 0.4 ? ease(c / 0.4) : 1 - ease((c - 0.4) / 0.6);
      if (reduce) b = 0.5;
      const ph = c < 0.4 ? "in" : "out";
      if (ph !== lastPhase) {
        lastPhase = ph;
        setPhase(ph);
      }
      if (haloA.current) haloA.current.style.transform = `translateZ(-46px) scale(${1 + b * 0.085})`;
      if (haloB.current) haloB.current.style.transform = `translateZ(-96px) scale(${1 + b * 0.15})`;
      if (plate.current) plate.current.style.transform = `translateZ(0px) scale(${1 + b * 0.014})`;
    };
    raf = requestAnimationFrame(frame);
    return () => {
      cancelAnimationFrame(raf);
      io.disconnect();
    };
  }, []);

  const progress = mode === "pomodoro" ? clamp(elapsed / TOTAL) : (elapsed % 60) / 60;
  const shown = mode === "pomodoro" ? TOTAL - elapsed : elapsed;
  const budget = elapsed / 5;
  const ang = progress * Math.PI * 2 - Math.PI / 2;
  const hx = 180 + R * Math.cos(ang);
  const hy = 180 + R * Math.sin(ang);

  const reset = () => {
    setRunning(false);
    elapsedRef.current = 0;
    setElapsed(0);
  };
  const skip = () => {
    const n = mode === "pomodoro" ? Math.min(TOTAL, elapsedRef.current + 60) : elapsedRef.current + 60;
    elapsedRef.current = n;
    setElapsed(n);
    if (mode === "pomodoro" && n >= TOTAL) setRunning(false);
  };

  const onMove = (e: React.PointerEvent) => {
    const el = tiltRef.current;
    if (!el) return;
    const r = e.currentTarget.getBoundingClientRect();
    const x = (e.clientX - r.left) / r.width - 0.5;
    const y = (e.clientY - r.top) / r.height - 0.5;
    el.style.transition = "transform .18s ease-out";
    el.style.transform = `rotateX(${34 - y * 16}deg) rotateZ(${x * -10}deg) rotateY(${x * 14}deg)`;
  };
  const onLeave = () => {
    const el = tiltRef.current;
    if (!el) return;
    el.style.transition = "transform .9s cubic-bezier(.2,.7,.2,1)";
    el.style.transform = "rotateX(34deg) rotateZ(0deg) rotateY(0deg)";
  };

  return (
    <section id="breath" ref={sectionRef} className="relative z-10 overflow-x-clip py-28 sm:py-36">
      <div className="mx-auto grid max-w-[1240px] items-center gap-10 px-5 sm:px-8 lg:grid-cols-[1.05fr_0.95fr] lg:gap-16">
        {/* dial */}
        <div
          ref={fitRef}
          className="relative mx-auto aspect-square w-full max-w-[560px] touch-pan-y"
          style={{ perspective: 1500, perspectiveOrigin: "50% 38%" }}
          onPointerMove={onMove}
          onPointerLeave={onLeave}
        >
          <div className="preserve absolute left-1/2 top-1/2" style={{ width: 0, height: 0, transform: `scale(${scale})` }}>
            <div
              ref={tiltRef}
              className="preserve absolute"
              style={{ left: -260, top: -260, width: 520, height: 520, transform: "rotateX(34deg)" }}
            >
              <div
                ref={haloB}
                style={{ position: "absolute", left: 10, top: 10, width: 500, height: 500, borderRadius: 999, border: "1px solid var(--border-subtle)" }}
              />
              <div
                ref={haloA}
                style={{ position: "absolute", left: 30, top: 30, width: 460, height: 460, borderRadius: 999, border: "1px solid var(--border)" }}
              />
              <div
                ref={plate}
                style={{
                  position: "absolute",
                  left: 50,
                  top: 50,
                  width: 420,
                  height: 420,
                  borderRadius: 999,
                  background: "var(--panel)",
                  border: "1px solid var(--border)",
                  boxShadow: "var(--lift)",
                }}
              />
              <svg
                width="360"
                height="360"
                viewBox="0 0 360 360"
                fill="none"
                style={{ position: "absolute", left: 80, top: 80, transform: "translateZ(26px)" }}
              >
                <circle cx="180" cy="180" r={R} stroke="var(--track)" strokeWidth="16" />
              </svg>
              <div
                style={{
                  position: "absolute",
                  left: 130,
                  top: 130,
                  width: 260,
                  height: 260,
                  borderRadius: 999,
                  transform: "translateZ(14px)",
                  background: "var(--bg)",
                  boxShadow: "inset 0 6px 18px rgba(0,0,0,.35), inset 0 0 0 1px var(--border-subtle)",
                }}
              />
              <svg
                width="360"
                height="360"
                viewBox="0 0 360 360"
                fill="none"
                style={{ position: "absolute", left: 80, top: 80, transform: "translateZ(50px)" }}
              >
                <circle
                  cx="180"
                  cy="180"
                  r={R}
                  stroke="var(--hi)"
                  strokeWidth="16"
                  strokeLinecap="round"
                  strokeDasharray={CIRC}
                  strokeDashoffset={CIRC * (1 - Math.max(progress, 0.002))}
                  transform="rotate(-90 180 180)"
                  style={{ transition: "stroke-dashoffset .25s linear" }}
                />
                <circle cx={hx} cy={hy} r="6" fill="var(--accent-ink)" style={{ transition: "all .25s linear" }} />
              </svg>
              <div
                style={{
                  position: "absolute",
                  left: 130,
                  top: 130,
                  width: 260,
                  height: 260,
                  transform: "translateZ(84px)",
                  display: "grid",
                  placeItems: "center",
                  textAlign: "center",
                }}
              >
                <div>
                  <div className="font-mono tnum" style={{ fontSize: 70, lineHeight: 1, letterSpacing: "-0.045em" }}>
                    {fmt(shown)}
                  </div>
                  <div
                    className="eyebrow"
                    style={{ marginTop: 14, color: done ? "var(--sage)" : phase === "in" ? "var(--ember)" : "var(--muted)", transition: "color .6s" }}
                  >
                    {done ? "Block complete" : running || elapsed > 0 ? (phase === "in" ? "Breathe in" : "Breathe out") : "Ready when you are"}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* copy + controls */}
        <div>
          <p className="eyebrow">03 — Breath</p>
          <h2 className="display mt-4 text-[clamp(2rem,3.9vw,3.5rem)] leading-[1] tracking-[-0.04em]">
            A timer that breathes
            <br />
            <span className="italic text-muted">instead of barking.</span>
          </h2>
          <p className="mt-5 max-w-[30rem] text-[15.5px] leading-relaxed text-muted">
            This dial is the demo. It breathes on a four-in, six-out count, and the rings sit at different depths so
            the whole thing swells rather than flashes. Start it and leave it alone. In the app, a finished focus
            session books its minutes onto the task you picked, so a task list slowly becomes a record of where the
            week went.
          </p>

          <div className="mt-8 flex flex-wrap items-center gap-3">
            <div className="flex rounded-[11px] border border-line bg-panel p-1" role="tablist" style={{ boxShadow: "var(--lift-sm)" }}>
              {(["pomodoro", "flow"] as const).map((m) => (
                <button
                  key={m}
                  type="button"
                  role="tab"
                  aria-selected={mode === m}
                  onClick={() => {
                    setMode(m);
                    reset();
                  }}
                  className="flex min-h-11 items-center rounded-[8px] px-4 text-[13px] font-semibold capitalize transition-colors"
                  style={{
                    background: mode === m ? "var(--accent)" : "transparent",
                    color: mode === m ? "var(--accent-ink)" : "var(--muted)",
                  }}
                >
                  {m}
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={() => (done ? reset() : setRunning((r) => !r))}
              className="rounded-[11px] border border-line bg-raised px-5 py-2.5 text-[13.5px] font-semibold transition-transform hover:-translate-y-0.5"
              style={{ boxShadow: "var(--lift-sm)" }}
            >
              {done ? "Again" : running ? "Pause" : elapsed > 0 ? "Resume" : "Start"}
            </button>
            <button type="button" onClick={reset} className="px-2 py-2.5 text-[13px] font-medium text-muted hover:text-ink">
              Reset
            </button>
            <button type="button" onClick={skip} className="px-2 py-2.5 text-[13px] font-medium text-muted hover:text-ink">
              +1 min <span className="text-[11px] opacity-70">(demo)</span>
            </button>
          </div>

          <div className="mt-8 grid grid-cols-2 gap-px overflow-hidden rounded-[13px] border border-line bg-line" style={{ boxShadow: "var(--lift-sm)" }}>
            <div className="bg-panel p-4">
              <p className="eyebrow">{mode === "pomodoro" ? "Mode" : "Mode"}</p>
              <p className="display mt-2 text-[22px] leading-tight">
                {mode === "pomodoro" ? "25 minute block" : "Count-up flow"}
              </p>
              <p className="mt-1 text-[12.5px] text-muted">
                {mode === "pomodoro" ? "Phases are configurable in the app." : "No ceiling. Stop when you stop."}
              </p>
            </div>
            <div className="bg-panel p-4">
              <p className="eyebrow">Break budget</p>
              <p className="font-mono tnum mt-2 text-[20px] leading-tight" style={{ color: mode === "flow" ? "var(--ember)" : "var(--muted)" }}>
                {mode === "flow" ? fmt(budget) : "—"}
              </p>
              <p className="mt-1 text-[12.5px] text-muted">
                {mode === "flow" ? "Earned while you stay in flow." : "Flow mode earns it."}
              </p>
            </div>
          </div>

          <ul className="mt-6 space-y-2 text-[13.5px] text-muted">
            <li className="flex gap-3 border-t border-line-soft pt-2.5">
              <span className="font-mono text-[11px] leading-[22px]">01</span>
              Every session is kept in Room: phase, planned, actual, completed.
            </li>
            <li className="flex gap-3 border-t border-line-soft pt-2.5">
              <span className="font-mono text-[11px] leading-[22px]">02</span>
              Custom study profiles: work, short break, long break, sessions before the long one.
            </li>
          </ul>
        </div>
      </div>
    </section>
  );
}

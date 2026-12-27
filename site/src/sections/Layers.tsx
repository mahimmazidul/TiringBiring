import { useEffect, useRef, useState } from "react";
import LayeredPhone, { LAYERS } from "../components/LayeredPhone";
import { clamp, ease, useFit } from "../lib/useFit";
import { useTheme } from "../lib/theme";

const INTRO = 0.24;

export default function Layers() {
  const secRef = useRef<HTMLElement>(null);
  const rigRef = useRef<HTMLDivElement>(null);
  const [fitRef, scale] = useFit<HTMLDivElement>(780, 900, 1.1);
  const [active, setActive] = useState(-1);
  const [progress, setProgress] = useState(0);
  const theme = useTheme();

  useEffect(() => {
    const sec = secRef.current;
    const rig = rigRef.current;
    if (!sec || !rig) return;
    let raf = 0;
    let lastActive = -2;
    let lastProg = -1;

    const update = () => {
      raf = 0;
      const r = sec.getBoundingClientRect();
      const total = r.height - window.innerHeight;
      const p = clamp(-r.top / total);
      const e = ease(clamp(p / INTRO));
      const drift = clamp((p - INTRO) / (1 - INTRO));
      rig.style.setProperty("--spread", `${6 + e * 70}px`);
      rig.style.setProperty("--rx", String(14 + e * 44 - drift * 4));
      rig.style.setProperty("--ry", String(-12 + e * 12));
      rig.style.setProperty("--rz", String(-e * 36 - drift * 16));
      rig.style.setProperty("--tag", String(clamp((e - 0.55) / 0.45)));
      rig.style.setProperty("--ty", `${e * 70}px`);

      const step = p < INTRO * 0.8 ? -1 : Math.min(LAYERS.length - 1, Math.floor(((p - INTRO * 0.8) / (1 - INTRO * 0.8)) * LAYERS.length));
      if (step !== lastActive) {
        lastActive = step;
        setActive(step);
      }
      const rp = Math.round(p * 100);
      if (rp !== lastProg) {
        lastProg = rp;
        setProgress(rp / 100);
      }
    };
    const onScroll = () => {
      if (!raf) raf = requestAnimationFrame(update);
    };
    update();
    window.addEventListener("scroll", onScroll, { passive: true });
    window.addEventListener("resize", onScroll);
    return () => {
      if (raf) cancelAnimationFrame(raf);
      window.removeEventListener("scroll", onScroll);
      window.removeEventListener("resize", onScroll);
    };
  }, []);

  const cur = active >= 0 ? LAYERS[active] : null;

  return (
    <section id="layers" ref={secRef} className="relative z-10" style={{ height: "var(--layers-h, 640vh)" }}>
      <div className="sticky top-0 flex h-[100svh] items-center overflow-hidden">
        <div className="mx-auto grid h-full w-full max-w-[1240px] grid-rows-[auto_1fr_auto] gap-0 px-5 pb-4 pt-20 sm:px-8 lg:grid-cols-[minmax(0,440px)_1fr] lg:grid-rows-1 lg:gap-6 lg:pb-10 lg:pt-28">
          {/* copy */}
          <div className="flex flex-col justify-center">
            <p className="eyebrow">01 — Layers</p>
            <h2 className="display mt-3 text-[clamp(2rem,3.5vw,3.05rem)] leading-[1.02] tracking-[-0.04em]">
              Pull the screen apart.
              <br />
              <span className="italic text-muted">Depth is drawn, not blurred.</span>
            </h2>
            <p className="mt-4 max-w-[30rem] text-[15px] leading-relaxed text-muted max-sm:hidden [@media(max-height:800px)]:hidden">
              Cards are cut out of the paper: a warm fill, a hairline in ink, and — where a shape has to sit on
              top — the same shape drawn again in ink, offset three pixels. A hard shadow, never a blur. Scroll,
              and each step comes forward in the order you would sink through them.
            </p>

            <ol className="mt-6 hidden border-t border-line lg:block">
              {LAYERS.map((l, i) => {
                const on = active === i;
                return (
                  <li key={l.token} className="border-b border-line-soft">
                    <div
                      className="grid grid-cols-[28px_1fr_auto] items-center gap-3 py-2.5 transition-opacity duration-500"
                      style={{ opacity: active < 0 || on ? 1 : 0.38 }}
                    >
                      <span className="font-mono text-[11px] text-muted">0{i}</span>
                      <span className="flex items-baseline gap-3">
                        <span className="display text-[19px] leading-none tracking-[-0.02em]" style={{ color: on ? "var(--hi)" : undefined }}>
                          {l.title}
                        </span>
                        <span className="font-mono text-[11px] text-muted">{l.token}</span>
                      </span>
                      <span className="flex items-center gap-2 font-mono text-[11px] text-muted">
                        {l.token !== "device" && l.hex[theme]}
                        <span
                          className="size-3 rounded-[4px]"
                          style={{ background: l.hex[theme], boxShadow: "0 0 0 1px rgba(128,128,128,.45)" }}
                        />
                      </span>
                    </div>
                    <div
                      className="grid transition-[grid-template-rows] duration-500 ease-out"
                      style={{ gridTemplateRows: on ? "1fr" : "0fr" }}
                    >
                      <p className="overflow-hidden pl-[40px] pr-6 text-[13.5px] leading-relaxed text-muted">
                        <span className="block pb-3">{l.line}</span>
                      </p>
                    </div>
                  </li>
                );
              })}
            </ol>
          </div>

          {/* stage */}
          <div
            ref={fitRef}
            className="relative min-h-0 w-full"
            style={{ perspective: 2200, perspectiveOrigin: "50% 40%" }}
          >
            <div className="preserve absolute left-1/2 top-1/2" style={{ width: 0, height: 0, transform: `scale(${scale})` }}>
              <div ref={rigRef} className="preserve absolute" style={{ left: -200, top: -300, width: 320, height: 640, marginTop: "var(--ty, 0px)" }}>
                <LayeredPhone active={active} tags />
              </div>
            </div>
            <div
              className="pointer-events-none absolute bottom-2 left-0 right-0 hidden items-center justify-center gap-3 lg:flex"
              aria-hidden
            >
              <span className="eyebrow">Scroll</span>
              <span className="relative h-px w-40 bg-line">
                <span className="absolute inset-y-0 left-0 bg-accent" style={{ width: `${progress * 100}%`, height: 1 }} />
              </span>
            </div>
          </div>

          {/* mobile caption */}
          <div className="min-h-[88px] lg:hidden">
            {cur ? (
              <>
                <p className="font-mono text-[11px] text-muted">
                  0{active} · {cur.token}
                </p>
                <p className="display mt-1 text-[22px] leading-tight text-hi">{cur.title}</p>
                <p className="mt-1 text-[13.5px] leading-snug text-muted">{cur.line}</p>
              </>
            ) : (
              <p className="text-[13.5px] text-muted">Keep scrolling.</p>
            )}
          </div>
        </div>
      </div>
    </section>
  );
}

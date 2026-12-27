import { useState } from "react";
import { useFit } from "../lib/useFit";
import Reveal from "../components/Reveal";

const W = 480;
const H = 330;
const GAP = 118;

type Stratum = {
  id: string;
  name: string;
  tag: string;
  h: number;
  tiles: string[];
  cols: number;
  body: string;
};

const STRATA: Stratum[] = [
  {
    id: "app",
    name: ":app",
    tag: "Surface",
    h: 76,
    tiles: [":app"],
    cols: 1,
    body: "One NavHost with type-safe destinations, and a SharedTransitionLayout around the whole graph so list-to-detail flights can cross module boundaries.",
  },
  {
    id: "feature",
    name: ":feature:*",
    tag: "Six rooms",
    h: 138,
    tiles: [":dashboard", ":tasks", ":timers", ":people", ":quotes", ":reminders"],
    cols: 3,
    body: "Dashboard, tasks, timers, people, quotes, reminders. They never depend on each other. When one has to show another\u2019s data, it goes through read-only domain models and use cases.",
  },
  {
    id: "core",
    name: ":core:ui  \u00B7  :core:data",
    tag: "Shared",
    h: 92,
    tiles: [":core:ui", ":core:data"],
    cols: 2,
    body: "ui renders models and knows nothing else. data holds Room, the repository implementations and the DI wiring, reached only through interfaces.",
  },
  {
    id: "domain",
    name: ":core:domain",
    tag: "Bedrock",
    h: 76,
    tiles: [":core:domain"],
    cols: 1,
    body: "Pure Kotlin. No project dependencies. Models, use cases and contracts. Everything above leans on it; it leans on nothing.",
  },
];

const TECH = [
  "Kotlin",
  "Jetpack Compose",
  "MVI + clean layers",
  "Hilt",
  "Room",
  "DataStore",
  "Coroutines / Flow",
  "WorkManager + AlarmManager",
  "Glance widgets",
];

const DECISIONS = [
  ["Fractional sort index", "A drag between two neighbours writes one row instead of rewriting the list."],
  ["Missed is a query", "Not a table. One source of truth, so there is no state to fall out of sync."],
  ["Gesture type, not mode", "Swipe is horizontal; reorder starts after a long press. Neither steals the other."],
  [
    "Fonts are bundled",
    "Three OFL families ship in the APK, so a headline never reflows while a font downloads and nothing calls out to a font service.",
  ],
  [
    "The timer pays the task",
    "A focus session books its minutes onto the task you chose, in the same transaction that writes the history. Breaks book nothing.",
  ],
  [
    "Speech is an intent",
    "Dictation hands off to the system recogniser instead of bundling a model: no download, no extra APK weight, and the button is not drawn when the phone has no recogniser.",
  ],
];

export default function Bedrock() {
  const [active, setActive] = useState(3);
  const [fitRef, scale] = useFit<HTMLDivElement>(560, 470, 1.25);

  return (
    <section id="bedrock" className="relative z-10 overflow-x-clip py-28 sm:py-36">
      <div className="mx-auto max-w-[1240px] px-5 sm:px-8">
        <p className="eyebrow">04 — Bedrock</p>
        <div className="mt-4 grid gap-6 lg:grid-cols-[1.1fr_0.9fr] lg:items-end">
          <h2 className="display text-[clamp(2.2rem,4.8vw,4.2rem)] leading-[1] tracking-[-0.04em]">
            Eleven modules.
            <br />
            <span className="italic text-muted">Dependencies only point down.</span>
          </h2>
          <p className="max-w-[28rem] text-[15px] leading-relaxed text-muted sm:text-[15.5px]">
            The direction is enforced by the Gradle module graph, not by convention. A feature that reaches sideways
            simply does not compile.
          </p>
        </div>

        <div className="mt-10 grid items-center gap-10 lg:mt-14 lg:grid-cols-[1.2fr_0.8fr] lg:gap-10">
          {/* strata */}
          <div
            ref={fitRef}
            aria-hidden="true"
            className="relative mx-auto hidden aspect-[1/0.82] w-full max-w-[740px] lg:block"
            style={{ perspective: 2000, perspectiveOrigin: "50% 35%" }}
          >
            <div className="preserve absolute left-1/2 top-1/2" style={{ width: 0, height: 0, transform: `scale(${scale})` }}>
              <div
                className="preserve absolute"
                style={{ left: -W / 2, top: -H / 2 + 125, width: W, height: H, transform: "rotateX(55deg) rotateZ(-18deg)" }}
              >
                {STRATA.map((s, k) => {
                  const on = active === k;
                  const z = (STRATA.length - 1 - k) * GAP + (on ? 26 : 0);
                  const top = (H - s.h) / 2;
                  return (
                    <div
                      key={s.id}
                      className="preserve"
                      onPointerEnter={() => setActive(k)}
                      onClick={() => setActive(k)}
                      style={{
                        position: "absolute",
                        left: 0,
                        top,
                        width: W,
                        height: s.h,
                        transform: `translateZ(${z}px)`,
                        transition: "transform .7s cubic-bezier(.2,.75,.2,1)",
                        cursor: "pointer",
                      }}
                    >
                      {k < STRATA.length - 1 &&
                        [40, W - 40].map((x) => (
                          <span
                            key={x}
                            style={{
                              position: "absolute",
                              left: x,
                              top: s.h / 2,
                              width: 0,
                              height: GAP + (on ? 26 : 0),
                              borderLeft: "1px dashed var(--muted)",
                              opacity: 0.55,
                              transformOrigin: "0 0",
                              transform: "rotateX(-90deg)",
                              transition: "height .7s cubic-bezier(.2,.75,.2,1)",
                            }}
                          />
                        ))}
                      <div
                        style={{
                          position: "absolute",
                          inset: 0,
                          borderRadius: 14,
                          background: on ? "var(--panel)" : "var(--sidebar)",
                          border: `1px solid ${on ? "var(--hi)" : "var(--border)"}`,
                          boxShadow: on
                            ? "var(--lift), 0 0 34px color-mix(in srgb, var(--hi) 12%, transparent)"
                            : "var(--lift-sm)",
                          padding: 10,
                          display: "grid",
                          gridTemplateColumns: `repeat(${s.cols}, 1fr)`,
                          gap: 8,
                          alignContent: "stretch",
                          transition: "background .5s, border-color .5s, box-shadow .5s",
                        }}
                      >
                        {s.tiles.map((t) => (
                          <div
                            key={t}
                            style={{
                              borderRadius: 8,
                              background: "var(--raised)",
                              boxShadow: "inset 0 0 0 1px var(--border-subtle)",
                              display: "flex",
                              alignItems: "center",
                              justifyContent: "center",
                              fontFamily: "var(--font-mono)",
                              fontSize: 14,
                              color: on ? "var(--ink)" : "var(--muted)",
                              transition: "color .5s",
                            }}
                          >
                            {t}
                          </div>
                        ))}
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>
          </div>

          {/* list */}
          <div>
            <ol className="border-t border-line">
              {STRATA.map((s, k) => {
                const on = active === k;
                return (
                  <li key={s.id} className="border-b border-line-soft">
                    <button
                      type="button"
                      onClick={() => setActive(k)}
                      onPointerEnter={() => setActive(k)}
                      className="block min-h-12 w-full py-4 text-left"
                      aria-expanded={on}
                    >
                      <span className="flex items-baseline justify-between gap-4">
                        <span className="flex items-baseline gap-3">
                          <span className="font-mono text-[11px] text-muted">0{k}</span>
                          <span className="display text-[22px] leading-none tracking-[-0.02em] transition-colors" style={{ color: on ? "var(--hi)" : undefined }}>
                            {s.tag}
                          </span>
                        </span>
                        <span className="font-mono text-[12px] text-muted">{s.name}</span>
                      </span>
                      <span
                        className="grid transition-[grid-template-rows] duration-500 ease-out"
                        style={{ gridTemplateRows: on ? "1fr" : "0fr" }}
                      >
                        <span className="overflow-hidden">
                          <span className="block pb-1 pl-[34px] pt-3 text-[14px] leading-relaxed text-muted">{s.body}</span>
                          <span className="mt-2 flex flex-wrap gap-1.5 pl-[34px] lg:hidden">
                            {s.tiles.map((t) => (
                              <span
                                key={t}
                                className="rounded-[6px] border border-line bg-panel px-1.5 py-0.5 font-mono text-[10.5px] text-muted"
                              >
                                {t}
                              </span>
                            ))}
                          </span>
                        </span>
                      </span>
                    </button>
                  </li>
                );
              })}
            </ol>
          </div>
        </div>

        <Reveal className="mt-20">
          <p className="eyebrow">Decisions that shaped it</p>
          <dl className="mt-5 grid gap-x-8 gap-y-6 border-t border-line pt-6 sm:grid-cols-2 lg:grid-cols-4">
            {DECISIONS.map(([t, d]) => (
              <div key={t}>
                <dt className="text-[14px] font-semibold">{t}</dt>
                <dd className="mt-1.5 text-[13px] leading-relaxed text-muted">{d}</dd>
              </div>
            ))}
          </dl>
          <div className="mt-10 flex flex-wrap gap-2">
            {TECH.map((t) => (
              <span
                key={t}
                className="rounded-[8px] border border-line bg-panel px-3 py-1.5 font-mono text-[12px] text-muted"
                style={{ boxShadow: "var(--lift-sm)" }}
              >
                {t}
              </span>
            ))}
          </div>
        </Reveal>
      </div>
    </section>
  );
}

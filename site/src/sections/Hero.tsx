import { useEffect, useRef } from "react";
import LayeredPhone from "../components/LayeredPhone";
import { Arrow, GithubMark, RoomIcon } from "../components/Icons";
import { RELEASES, REPO } from "../components/Nav";
import { clamp, useFit } from "../lib/useFit";

const FACTS = [
  ["Local-first", "A Room database on the phone holds the whole app."],
  ["Open it and start", "The first screen is your day, already filled in."],
  ["Yours to take", "Export the lot as a JSON file whenever you want."],
  ["Built on Android", "Kotlin, Compose, Room and Hilt, from the platform itself."],
];

// The two floating cards are decoration: the same facts are in the page copy, so screen
// readers skip them and they never enter the tab order.
function FloatingNote() {
  return (
    <div
      aria-hidden="true"
      style={{
        position: "absolute",
        left: -46,
        top: 478,
        width: 238,
        transform: "translateZ(150px)",
        borderRadius: 14,
        padding: "11px 13px",
        background: "var(--panel)",
        border: "1px solid var(--border)",
        boxShadow: "var(--lift)",
        display: "flex",
        gap: 10,
        alignItems: "flex-start",
      }}
    >
      <span
        style={{
          width: 28,
          height: 28,
          borderRadius: 9,
          flex: "none",
          display: "grid",
          placeItems: "center",
          background: "color-mix(in srgb, var(--lavender) 22%, var(--panel))",
          color: "var(--lavender)",
        }}
      >
        <RoomIcon name="people" size={16} />
      </span>
      <span style={{ display: "block", lineHeight: 1.35 }}>
        <span className="eyebrow" style={{ fontSize: 8.5, display: "block" }}>
          People · now
        </span>
        <span style={{ display: "block", fontSize: 12.5, fontWeight: 600, marginTop: 3 }}>Amma&rsquo;s birthday is today</span>
        <span style={{ display: "block", fontSize: 11.5, color: "var(--muted)", marginTop: 1 }}>Her favourite flower: jasmine.</span>
      </span>
    </div>
  );
}

function FloatingFocus() {
  return (
    <div
      aria-hidden="true"
      style={{
        position: "absolute",
        left: 236,
        top: 232,
        transform: "translateZ(110px)",
        borderRadius: 999,
        padding: "8px 14px 8px 10px",
        background: "var(--raised)",
        border: "1px solid var(--border)",
        boxShadow: "var(--lift)",
        display: "flex",
        alignItems: "center",
        gap: 9,
        whiteSpace: "nowrap",
      }}
    >
      <span
        className="breathing"
        style={{
          width: 10,
          height: 10,
          borderRadius: 99,
          background: "var(--ember)",
          animation: "breathe 5s ease-in-out infinite",
          ["--grow" as string]: 1.5,
        }}
      />
      <span style={{ fontSize: 12, fontWeight: 600 }}>
        Draft the Q1 plan{" "}
        <span className="tnum" style={{ color: "var(--muted)", fontWeight: 500, marginLeft: 4 }}>
          17:42
        </span>
      </span>
    </div>
  );
}

export default function Hero() {
  const sectionRef = useRef<HTMLElement>(null);
  const stageRef = useRef<HTMLDivElement>(null);
  const rigRef = useRef<HTMLDivElement>(null);
  const [fitRef, scale] = useFit<HTMLDivElement>(520, 760, 1.15);

  useEffect(() => {
    const rig = rigRef.current;
    if (!rig) return;
    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let tx = 0;
    let ty = 0;
    let cx = 0;
    let cy = 0;
    let raf = 0;

    const onMove = (e: PointerEvent) => {
      tx = (e.clientX / window.innerWidth - 0.5) * 2;
      ty = (e.clientY / window.innerHeight - 0.5) * 2;
    };

    const frame = (t: number) => {
      raf = requestAnimationFrame(frame);
      cx += (tx - cx) * 0.06;
      cy += (ty - cy) * 0.06;
      const sc = clamp(window.scrollY / (window.innerHeight * 0.9));
      const idle = reduce ? 0 : Math.sin(t / 2600);
      rig.style.setProperty("--ry", String(-18 + cx * 15 + idle * 2.2));
      rig.style.setProperty("--rx", String(9 - cy * 9 + sc * 26));
      rig.style.setProperty("--rz", String(sc * -14));
      rig.style.setProperty("--spread", `${8 + sc * 52 + (reduce ? 0 : (idle + 1) * 1.5)}px`);
    };
    raf = requestAnimationFrame(frame);
    window.addEventListener("pointermove", onMove, { passive: true });
    return () => {
      cancelAnimationFrame(raf);
      window.removeEventListener("pointermove", onMove);
    };
  }, []);

  return (
    <section
      id="top"
      ref={sectionRef}
      className="relative z-10 mx-auto grid min-h-[100svh] max-w-[1240px] grid-cols-1 items-center gap-2 overflow-x-clip px-4 pb-10 pt-24 sm:gap-6 sm:px-8 sm:pt-28 lg:grid-cols-[1.08fr_0.92fr] lg:gap-4 lg:pt-24"
    >
      <div className="relative z-10">
        <div className="rise flex flex-wrap items-center gap-x-3 gap-y-2" style={{ animationDelay: "0.05s" }}>
          <span className="eyebrow">Android · Kotlin · Jetpack Compose</span>
          <span className="inline-flex items-center gap-1.5 rounded-full border border-line px-2.5 py-1 text-[11px] font-semibold text-sage">
            <span className="size-1.5 rounded-full bg-sage" />
            v0.22.0 · shipped
          </span>
        </div>

        <h1
          className="display rise mt-6 text-[clamp(2.6rem,7.4vw,6.9rem)] leading-[0.94] tracking-[-0.045em]"
          style={{ animationDelay: "0.12s" }}
        >
          A companion
          <br />
          that <em className="font-normal text-hi">notices.</em>
        </h1>

        <p
          className="rise mt-5 max-w-[34rem] text-[16px] leading-[1.6] text-muted sm:mt-7 sm:text-[18px]"
          style={{ animationDelay: "0.22s" }}
        >
          Tasks, focus timers, the people you care about, and a daily quote, in one calm, animated place. Speak the
          task and the words arrive typed, add a voice note when a thought will not sit still, and let the timer
          book its minutes against the thing you were actually working on. It remembers your mother&rsquo;s
          favourite flower when her birthday arrives, and hands you a timer that breathes with you.
        </p>

        <div className="rise mt-7 flex flex-col items-stretch gap-3 sm:mt-9 sm:flex-row sm:flex-wrap sm:items-center" style={{ animationDelay: "0.3s" }}>
          <a
            href={RELEASES}
            target="_blank"
            rel="noreferrer"
            className="group inline-flex min-h-12 items-center justify-center gap-2.5 rounded-[11px] bg-accent px-5 py-3 text-[14.5px] font-semibold text-accent-ink transition-transform hover:-translate-y-0.5"
            style={{ boxShadow: "var(--lift-sm)" }}
          >
            Get the APK
            <Arrow size={16} className="transition-transform group-hover:translate-x-0.5" />
          </a>
          <a
            href={REPO}
            target="_blank"
            rel="noreferrer"
            className="inline-flex min-h-12 items-center justify-center gap-2.5 rounded-[11px] border border-line bg-panel px-5 py-3 text-[14.5px] font-semibold transition-transform hover:-translate-y-0.5"
            style={{ boxShadow: "var(--lift-sm)" }}
          >
            <GithubMark size={16} />
            Read the source
          </a>
          <span className="w-full text-[12.5px] text-muted sm:ml-1 sm:w-auto">
            GPL-3.0 · minSdk 26 · signed releases, straight from here
          </span>
        </div>

        <dl className="rise mt-10 grid grid-cols-2 gap-x-5 gap-y-5 border-t border-line pt-5 sm:mt-14 sm:grid-cols-4 sm:gap-x-6" style={{ animationDelay: "0.4s" }}>
          {FACTS.map(([t, d]) => (
            <div key={t}>
              <dt className="text-[13.5px] font-semibold">{t}</dt>
              <dd className="mt-1 text-[12.5px] leading-snug text-muted">{d}</dd>
            </div>
          ))}
        </dl>
      </div>

      <div
        ref={fitRef}
        className="relative h-[430px] w-full min-[420px]:h-[520px] sm:h-[680px] lg:h-[780px]"
        style={{ perspective: 1900, perspectiveOrigin: "50% 42%" }}
      >
        <div
          ref={stageRef}
          className="preserve absolute left-1/2 top-1/2"
          style={{ width: 0, height: 0, transform: `scale(${scale})` }}
        >
          <div
            ref={rigRef}
            className="preserve absolute"
            style={{ left: -160, top: -320, width: 320, height: 640 }}
          >
            <LayeredPhone extras={<><FloatingNote /><FloatingFocus /></>} />
          </div>
        </div>
      </div>
    </section>
  );
}

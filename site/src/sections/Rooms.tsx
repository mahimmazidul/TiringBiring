import { useEffect, useRef, useState, type ComponentType } from "react";
import { Arrow, RoomIcon, Tick, type RoomKey } from "../components/Icons";
import { FocusScreen, PeopleScreen, QuotesScreen, RemindersScreen, TasksScreen, TodayScreen } from "../components/Screens";

type Room = {
  name: string;
  short: string;
  blurb: string;
  status: "Shipped" | "In build";
  shipped: string[];
  next: string[];
  Screen: ComponentType;
};

const ROOMS: Room[] = [
  {
    name: "Overview",
    short: "Today",
    blurb:
      "The screen you open first: a greeting that knows the hour, the day\u2019s ring, today\u2019s quote, a quick add and whatever is already running.",
    status: "Shipped",
    shipped: [
      "Greeting and day-phase badge",
      "The ring of what is done today",
      "Today\u2019s quote, keyed to the date",
      "The quick-add dial, and a running session in the shell pill",
    ],
    next: ["A week view behind the ring", "Habits and streaks"],
    Screen: TodayScreen,
  },
  {
    name: "Tasks & intentions",
    short: "Tasks",
    blurb:
      "One ordered list you drag into shape. Priorities High to None, due dates that start naming the year once it turns over, undo after delete, and a missed sweep that lists what slipped. A task repeats every day, every few days, on the weekdays you pick, or in an on/off cycle, and a month view shows what is coming.",
    status: "Shipped",
    shipped: [
      "Create, complete and delete, with undo",
      "Swipe to complete or delete, long-press to reorder",
      "Dictation: speak the task and the words arrive typed",
      "Voice notes recorded on the task itself",
      "Time tracked against the task itself",
      "Due dates on a month grid, with the fortnight ahead",
      "Repeats: daily, every N days, chosen weekdays, on/off cycles",
      "A done history, struck through and dated",
    ],
    next: ["A week view", "Attachments on a task"],
    Screen: TasksScreen,
  },
  {
    name: "Focus room",
    short: "Focus",
    blurb:
      "Three saved profiles (25/5, 50/10, 90/20) and a flow mode that counts up and pays out break time. Pick the task you are on and every focus session books itself against it.",
    status: "Shipped",
    shipped: [
      "Pomodoro engine, with tests",
      "Flow timer that earns break budget",
      "Session history in Room",
      "A running session follows you as a pill in the shell",
      "Minutes land on the task you chose",
    ],
    next: ["Pause and skip from the notification", "A session that survives process death"],
    Screen: FocusScreen,
  },
  {
    name: "My people",
    short: "People",
    blurb:
      "A personal CRM that remembers birthdays, how often you meant to reach out, and the last time you actually talked \u2014 with a photo, or a hand-cut blob monogram when there is none.",
    status: "Shipped",
    shipped: [
      "Photo from the picker, or a blob tinted by name",
      "Birthdays ahead, with the day count",
      "Contact cadence, and how long it has been",
      "A timeline of small moments per person",
      "Reach out, which schedules a real reminder",
    ],
    next: ["Anniversaries, and favourite things", "Photo attachments on a moment"],
    Screen: PeopleScreen,
  },
  {
    name: "A little inspiration",
    short: "Quotes",
    blurb:
      "520 lines in a local database, across seven categories. The daily card follows the date, so the same day hands you the same line, and anything can be shared as a rendered image.",
    status: "Shipped",
    shipped: ["520 quotes bundled", "A daily card keyed to the date", "The library, searchable", "Share as an image", "Favourites"],
    next: ["Import your own lines"],
    Screen: QuotesScreen,
  },
  {
    name: "Reminders",
    short: "Reminders",
    blurb:
      "Say \u2014 or type \u2014 \u201Ccall mum tomorrow at 6pm\u201D and it becomes a reminder with a time on it. Exact alarms that survive reboot, Doze and a timezone change.",
    status: "Shipped",
    shipped: [
      "Plain-language input, said or typed",
      "Exact alarms that survive reboot",
      "A daily missed sweep, with a notification",
      "Snooze for ten minutes, measured from when you find it",
    ],
    next: ["Actions in the notification shade", "Reminders that follow a place"],
    Screen: RemindersScreen,
  },
];

export default function Rooms() {
  const [idx, setIdx] = useState(0);
  const [w, setW] = useState(1200);
  const boxRef = useRef<HTMLDivElement>(null);
  const drag = useRef<{ x: number; moved: boolean } | null>(null);

  useEffect(() => {
    const el = boxRef.current;
    if (!el) return;
    const ro = new ResizeObserver(() => setW(el.getBoundingClientRect().width));
    ro.observe(el);
    setW(el.getBoundingClientRect().width);
    return () => ro.disconnect();
  }, []);

  const go = (n: number) => setIdx(Math.max(0, Math.min(ROOMS.length - 1, n)));
  // Phones get a smaller stage and a tighter fan, so the neighbours peek without crowding the
  // centre screen off a 320px display.
  const s = w < 380 ? 0.56 : w < 520 ? 0.68 : w < 900 ? 0.84 : 0.98;
  const dx = w < 380 ? 108 : w < 520 ? 128 : w < 900 ? 218 : 292;
  const room = ROOMS[idx];

  return (
    <section id="rooms" className="relative z-10 overflow-x-clip py-28 sm:py-36">
      <div className="mx-auto max-w-[1240px] px-5 sm:px-8">
        <p className="eyebrow">02 — Rooms</p>
        <div className="mt-4 grid gap-6 lg:grid-cols-[1.1fr_0.9fr] lg:items-end">
          <h2 className="display text-[clamp(2.2rem,4.8vw,4.2rem)] leading-[1] tracking-[-0.04em]">
            Six rooms.
            <br />
            <span className="text-muted">Same order, any screen.</span>
          </h2>
          <p className="max-w-[28rem] text-[15.5px] leading-relaxed text-muted">
            A bottom bar on compact widths, a navigation rail and a capped content column on larger ones. One
            destination list, one navigation graph. Drag, or pick a room.
          </p>
        </div>
      </div>

      {/* coverflow */}
      <div
        ref={boxRef}
        tabIndex={0}
        aria-label="Rooms carousel. Use the left and right arrow keys."
        onKeyDown={(e) => {
          if (e.key === "ArrowRight") go(idx + 1);
          if (e.key === "ArrowLeft") go(idx - 1);
        }}
        onPointerDown={(e) => {
          drag.current = { x: e.clientX, moved: false };
        }}
        onPointerMove={(e) => {
          if (drag.current && Math.abs(e.clientX - drag.current.x) > 8) drag.current.moved = true;
        }}
        onPointerUp={(e) => {
          const d = drag.current;
          drag.current = null;
          if (!d) return;
          const delta = e.clientX - d.x;
          if (Math.abs(delta) > 45) go(idx + (delta < 0 ? 1 : -1));
        }}
        onPointerCancel={() => (drag.current = null)}
        className="relative mx-auto mt-10 w-full max-w-[1400px] cursor-grab touch-pan-y select-none outline-none active:cursor-grabbing"
        // A 320x640 screen scaled about its centre moves down by 640 * (1 - s) / 2, so the box has
        // to be (8 top + that + 640 * s) tall plus a little air for the hard shadow beneath it.
        style={{ height: 356 + 320 * s, perspective: 1900, perspectiveOrigin: "50% 45%" }}
      >
        {/* the floor the screens stand on */}
        <div
          className="pointer-events-none absolute left-1/2 -translate-x-1/2 rounded-[100%]"
          style={{
            bottom: 6,
            width: Math.min(w - 40, 980),
            height: 46,
            background: "radial-gradient(closest-side, rgba(0,0,0,.5), transparent)",
            opacity: 0.8,
          }}
        />
        <div className="preserve absolute inset-0">
          {ROOMS.map((r, i) => {
            const d = i - idx;
            const a = Math.abs(d);
            return (
              <div
                key={r.short}
                onClick={() => {
                  if (drag.current?.moved) return;
                  if (d !== 0) go(i);
                }}
                aria-hidden={d !== 0}
                style={{
                  position: "absolute",
                  left: "50%",
                  top: 8,
                  marginLeft: -160,
                  width: 320,
                  height: 640,
                  transform: `translateX(${d * dx}px) translateZ(${-a * 170}px) rotateY(${-d * 30}deg) scale(${s})`,
                  transition:
                    "transform .8s cubic-bezier(.2,.75,.2,1), opacity .6s ease, filter .6s ease",
                  filter: `blur(${Math.min(a, 3) * 1.6}px) brightness(${1 - Math.min(a, 3) * 0.16})`,
                  opacity: a > 2 ? 0 : 1,
                  visibility: a > 2 ? "hidden" : "visible",
                  zIndex: 10 - a,
                  cursor: d === 0 ? "inherit" : "pointer",
                  pointerEvents: a > 2 ? "none" : "auto",
                }}
              >
                <r.Screen />
              </div>
            );
          })}
        </div>
      </div>

      <div className="mx-auto mt-4 flex max-w-[1240px] items-center justify-center gap-2 px-4 sm:px-5">
        <button
          type="button"
          onClick={() => go(idx - 1)}
          disabled={idx === 0}
          aria-label="Previous room"
          className="hidden size-11 shrink-0 place-items-center rounded-[10px] border border-line bg-panel transition-opacity disabled:opacity-30 sm:grid"
          style={{ boxShadow: "var(--lift-sm)" }}
        >
          <Arrow size={15} className="rotate-180" />
        </button>
        <div
          className="flex min-w-0 flex-1 items-center gap-0.5 overflow-x-auto rounded-[12px] border border-line bg-panel p-1 [scrollbar-width:none] sm:flex-none sm:justify-center sm:gap-1 sm:overflow-visible [&::-webkit-scrollbar]:hidden"
          style={{ boxShadow: "var(--lift-sm)" }}
          role="tablist"
          aria-label="Rooms"
        >
          {ROOMS.map((r, i) => (
            <button
              key={r.short}
              type="button"
              role="tab"
              aria-selected={i === idx}
              aria-controls="room-detail"
              aria-label={r.short}
              id={`room-tab-${r.short.toLowerCase()}`}
              onClick={() => go(i)}
              className="flex min-h-11 min-w-11 shrink-0 items-center justify-center rounded-[8px] px-3 text-[12px] font-semibold transition-colors sm:px-3.5 sm:text-[12.5px]"
              style={{
                background: i === idx ? "var(--accent)" : "transparent",
                color: i === idx ? "var(--accent-ink)" : "var(--muted)",
              }}
            >
              {/* Icon only on a phone: six words do not fit across 350px, and the icons are the
                  ones the app itself uses for these six sections. */}
              <RoomIcon name={r.short.toLowerCase() as RoomKey} size={17} className="sm:hidden" />
              <span className="hidden sm:inline">{r.short}</span>
            </button>
          ))}
        </div>
        <button
          type="button"
          onClick={() => go(idx + 1)}
          disabled={idx === ROOMS.length - 1}
          aria-label="Next room"
          className="hidden size-11 shrink-0 place-items-center rounded-[10px] border border-line bg-panel transition-opacity disabled:opacity-30 sm:grid"
          style={{ boxShadow: "var(--lift-sm)" }}
        >
          <Arrow size={15} />
        </button>
      </div>

      {/* detail */}
      <div className="mx-auto mt-14 max-w-[1240px] px-5 sm:px-8">
        <div
          key={idx}
          id="room-detail"
          role="tabpanel"
          aria-labelledby={`room-tab-${room.short.toLowerCase()}`}
          aria-live="polite"
          className="rise grid gap-6 border-t border-line pt-6 sm:gap-8 sm:pt-8 lg:grid-cols-[1.1fr_0.95fr_0.95fr] lg:gap-10"
        >
          <div>
            <div className="flex items-center gap-3">
              <span className="font-mono text-[11px] text-muted">
                0{idx + 1} / 0{ROOMS.length}
              </span>
              <span
                className="inline-flex items-center gap-1.5 rounded-full border border-line px-2.5 py-1 text-[11px] font-semibold"
                style={{ color: room.status === "Shipped" ? "var(--sage)" : "var(--amber)" }}
              >
                <span className="size-1.5 rounded-full" style={{ background: "currentColor" }} />
                {room.status}
              </span>
            </div>
            <h3 className="display mt-3 text-[clamp(1.9rem,3.2vw,2.7rem)] leading-[1.05] tracking-[-0.035em]">{room.name}</h3>
            <p className="mt-3 max-w-[30rem] text-[15px] leading-relaxed text-muted">{room.blurb}</p>
          </div>
          <div>
            <p className="eyebrow">What is in it</p>
            <ul className="mt-3 space-y-2.5">
              {room.shipped.map((t) => (
                <li key={t} className="flex gap-2.5 text-[14px] leading-snug">
                  <Tick size={14} className="mt-[3px] shrink-0 text-sage" />
                  {t}
                </li>
              ))}
            </ul>
          </div>
          <div>
            <p className="eyebrow">Not yet</p>
            <ul className="mt-3 space-y-2.5">
              {room.next.map((t) => (
                <li key={t} className="flex gap-2.5 text-[14px] leading-snug text-muted">
                  <span className="mt-[7px] size-[9px] shrink-0 rounded-full border border-muted/60" />
                  {t}
                </li>
              ))}
            </ul>
          </div>
        </div>
        <p className="mt-10 text-[12px] leading-relaxed text-muted">
          Interface previews are rendered from the app&rsquo;s design tokens.
        </p>
      </div>
    </section>
  );
}

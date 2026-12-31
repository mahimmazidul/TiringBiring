import Reveal from "../components/Reveal";

type State = "done" | "building" | "next" | "later";

const ROWS: { area: string; state: State; detail: string }[] = [
  {
    area: "Build system",
    state: "done",
    detail:
      "Gradle 9.6, AGP 9.5.3, Kotlin 2.4.21, KSP, version catalog and convention plugins in build-logic. detekt and Android lint both run at zero issues, and CI builds every push.",
  },
  {
    area: "Design system",
    state: "done",
    detail:
      "Paper and sage in light and dark, plus monochrome \u2014 a hue-free twin of each, on its own switch, so a reader can run hue-free at either lightness. Sage is the one accent, ember is only for what is live, and tomato, sun, rose, lake and leaf label data. Roboto, Roboto Mono and Hind Siliguri bundled, the last of them so Bengali and Latin can share a heading. Radii 8 to 28, edges at 1.5dp.",
  },
  {
    area: "Component library",
    state: "done",
    detail:
      "PageIntro, PaperCard, PillButton, PillChip, SegmentedPills, PaperTextField, PaperSwitchRow, StepperPair, IconAction, ProgressRing, BlobAvatar, AnimatedCheckbox, MiniTimer, GrainOverlay. Every button, chip and text field on screen comes from that set.",
  },
  {
    area: "Responsive layout",
    state: "done",
    detail: "Window-size classes. Bottom bar on phones, navigation rail and a capped content width on tablets.",
  },
  {
    area: "Dashboard",
    state: "done",
    detail:
      "Greeting, day-phase badge, the ring of what is done today, today\u2019s quote and the quick-add dial. A running session rides along in the shell pill.",
  },
  {
    area: "Tasks",
    state: "done",
    detail:
      "Create, complete and delete with undo; swipe and drag-reorder on a fractional sort index; shared-element detail; due dates on a month grid; four kinds of repeat; a done history that keeps the day and the hour; the missed sweep; a tracked-time chip.",
  },
  {
    area: "Focus and time tracking",
    state: "done",
    detail:
      "Pomodoro with three profiles, flow mode, history, the shell pill, and schema 7: a focus session books its minutes onto the task you chose.",
  },
  {
    area: "People diary",
    state: "done",
    detail:
      "The grid, photos or blob monograms, birthdays ahead, cadence, when you last talked, the moment timeline and a reach-out reminder.",
  },
  {
    area: "Quotes engine",
    state: "done",
    detail: "520 quotes in Room across seven categories, a daily card keyed to the date, favourites, and share-as-image.",
  },
  {
    area: "Reminders and missed engine",
    state: "done",
    detail:
      "Plain-language input said or typed, exact alarms that survive reboot and timezone changes, a daily missed sweep and a snooze that counts from when you find it.",
  },
  {
    area: "Voice and photos",
    state: "done",
    detail:
      "Dictation through the system recogniser, voice notes recorded onto a task with play and delete, and the photo picker handing back one image for a person.",
  },
  {
    area: "Onboarding and settings",
    state: "done",
    detail: "First run, day phases, timer profiles, reduced motion honouring the system setting.",
  },
  {
    area: "Widgets (Glance)",
    state: "done",
    detail: "Today\u2019s open tasks on the home screen, refreshed every thirty minutes, tapping through to the app.",
  },
  {
    area: "Export and import",
    state: "done",
    detail: "A JSON backup written through the document picker, and an import that merges by id, so the file is yours to keep, move or read.",
  },
  {
    area: "Tags, projects, subtasks, recurrence",
    state: "done",
    detail:
      "A project is a box a few tasks live in, and the board opens with the one the day is about. Tags filter; subtasks sit inside their parent's surface and are counted; a task can repeat on the days you name, or every N days, or on an on/off cycle. Schema 10.",
  },
  {
    area: "Habits and streaks",
    state: "done",
    detail:
      "Seven dots a habit, filled where it was kept, a streak beside it, and a tap on the row ticks today. A habit can be renamed, moved up or down the week, put away without losing a tick, or given the days it asks for \u2014 a day off the schedule is drawn as a rest, and the streak walks only its own days. The streak forgives today: an unticked habit counts until the day ends.",
  },
  {
    area: "Anniversaries",
    state: "done",
    detail:
      "Today carries the next one: the years as one upright number in sage, both names, and \u201c12 March \u00b7 34 years married\u201d beneath. A day already gone this year rolls to next year.",
  },
  {
    area: "Cloud sync",
    state: "later",
    detail: "Local-first is the product. The phone holds everything, and the JSON export carries it to the next one.",
  },
];

const LABEL: Record<State, string> = { done: "Done", building: "In build", next: "Next", later: "Later" };
const TONE: Record<State, string> = {
  done: "var(--sage)",
  building: "var(--amber)",
  next: "var(--muted)",
  later: "var(--border)",
};

const count = (s: State) => ROWS.filter((r) => r.state === s).length;

export default function Status() {
  return (
    <section id="status" className="relative z-10 py-28 sm:py-36">
      <div className="mx-auto max-w-[1240px] px-5 sm:px-8">
        <p className="eyebrow">05 — Status</p>
        <div className="mt-4 grid gap-6 lg:grid-cols-[1.1fr_0.9fr] lg:items-end">
          <h2 className="display text-[clamp(2.2rem,4.8vw,4.2rem)] leading-[1] tracking-[-0.04em]">
            Where it stands,
            <br />
            <span className="text-muted">without the polish.</span>
          </h2>
          <p className="max-w-[28rem] text-[15.5px] leading-relaxed text-muted">
            {count("done")} of {ROWS.length} areas are shipped as of v1.0.2. The rest are listed as they are: {count("next")} in the
            queue, and one area that stays local by design.
          </p>
        </div>

        <Reveal className="mt-12">
          <div className="flex items-end gap-1.5 sm:gap-2" role="img" aria-label={`${count("done")} of ${ROWS.length} areas done`}>
            {ROWS.map((r, i) => (
              <div key={r.area} className="group relative flex-1">
                <div
                  className="relative w-full overflow-hidden rounded-[7px] border border-line transition-transform duration-500 group-hover:-translate-y-1"
                  style={{
                    height: r.state === "done" ? 64 : r.state === "building" ? 48 : r.state === "next" ? 34 : 22,
                    background: "var(--panel)",
                    boxShadow: "var(--lift-sm)",
                    transitionDelay: `${i * 20}ms`,
                  }}
                >
                  <span
                    className="absolute inset-x-0 bottom-0"
                    style={{
                      height: r.state === "done" ? "100%" : r.state === "building" ? "58%" : r.state === "next" ? "18%" : "0%",
                      background: TONE[r.state],
                      opacity: r.state === "next" ? 0.55 : 0.9,
                    }}
                  />
                </div>
              </div>
            ))}
          </div>
          <div className="mt-4 flex flex-wrap gap-x-6 gap-y-2 text-[12.5px] text-muted">
            {(["done", "building", "next", "later"] as State[]).filter((s) => count(s) > 0).map((s) => (
              <span key={s} className="flex items-center gap-2">
                <span className="size-2.5 rounded-[3px]" style={{ background: TONE[s], opacity: s === "next" ? 0.55 : 1, boxShadow: s === "later" ? "inset 0 0 0 1px var(--muted)" : undefined }} />
                {LABEL[s]} · {count(s)}
              </span>
            ))}
          </div>
        </Reveal>

        <Reveal className="mt-12">
          <ul className="border-t border-line">
            {ROWS.map((r) => (
              <li
                key={r.area}
                className="grid items-baseline gap-x-6 gap-y-1 border-b border-line-soft py-4 transition-colors hover:bg-panel/60 md:grid-cols-[230px_110px_1fr]"
              >
                <span className="display text-[20px] leading-tight tracking-[-0.02em]">{r.area}</span>
                <span className="flex items-center gap-2 text-[12.5px] font-semibold" style={{ color: r.state === "later" ? "var(--muted)" : TONE[r.state] }}>
                  <span className="size-2 rounded-full" style={{ background: r.state === "later" ? "transparent" : TONE[r.state], boxShadow: r.state === "later" ? "inset 0 0 0 1px var(--muted)" : undefined, opacity: r.state === "next" ? 0.7 : 1 }} />
                  {LABEL[r.state]}
                </span>
                <span className="text-[14px] leading-relaxed text-muted">{r.detail}</span>
              </li>
            ))}
          </ul>
        </Reveal>
      </div>
    </section>
  );
}

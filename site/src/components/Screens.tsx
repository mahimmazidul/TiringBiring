import type { CSSProperties, ReactNode } from "react";
import { RoomIcon, type RoomKey } from "./Icons";
import LayeredPhone from "./LayeredPhone";

/* ---------- shared pieces ---------- */

export function PhoneFrame({ children }: { children: ReactNode }) {
  return (
    <div
      style={{
        width: 320,
        height: 640,
        borderRadius: 46,
        padding: 10,
        background: "var(--device)",
        boxShadow:
          "0 0 0 1px var(--border), inset 0 0 0 1px rgba(255,255,255,.05), 0 50px 80px -30px rgba(0,0,0,.65), 0 20px 30px -20px rgba(0,0,0,.5)",
      }}
    >
      <div
        style={{
          position: "relative",
          width: 300,
          height: 620,
          borderRadius: 36,
          overflow: "hidden",
          background: "radial-gradient(120% 46% at 50% 0%, rgba(219,227,173,0.07), transparent 70%), var(--bg)",
          boxShadow: "inset 0 0 0 1px var(--border-subtle)",
          color: "var(--ink)",
        }}
      >
        {children}
      </div>
    </div>
  );
}

const NAV: { key: RoomKey; label: string }[] = [
  { key: "today", label: "Today" },
  { key: "tasks", label: "Tasks" },
  { key: "focus", label: "Focus" },
  { key: "people", label: "People" },
  { key: "quotes", label: "Quotes" },
  { key: "reminders", label: "Reminders" },
];

const lbl: CSSProperties = {
  fontSize: 7.5,
  fontWeight: 700,
  letterSpacing: "0.16em",
  color: "var(--muted)",
  textTransform: "uppercase",
};

function Shell({
  active,
  eyebrow,
  title,
  children,
}: {
  active: RoomKey;
  eyebrow: string;
  title: string;
  children: ReactNode;
}) {
  return (
    <PhoneFrame>
      <div style={{ position: "absolute", inset: 0, display: "flex", flexDirection: "column" }}>
        <div style={{ height: 34, flex: "none", position: "relative", fontSize: 10.5, fontWeight: 700, letterSpacing: 0 }}>
          <span style={{ position: "absolute", left: 22, top: 11 }}>9:41</span>
          <span style={{ position: "absolute", left: 144, top: 10, width: 12, height: 12, borderRadius: 99, background: "var(--device)", boxShadow: "0 0 0 1px var(--border)" }} />
          <span style={{ position: "absolute", right: 22, top: 12, width: 18, height: 9, borderRadius: 3, boxShadow: "inset 0 0 0 1px var(--ink)" }}>
            <span style={{ position: "absolute", left: 2, top: 2, right: 5, bottom: 2, borderRadius: 1, background: "var(--ink)" }} />
          </span>
        </div>
        <div style={{ padding: "6px 20px 0", flex: "none" }}>
          <div style={lbl}>{eyebrow}</div>
          <div className="display" style={{ fontSize: 25, lineHeight: 1.08, marginTop: 5, letterSpacing: "-0.03em" }}>
            {title}
          </div>
        </div>
        <div style={{ flex: 1, minHeight: 0, position: "relative", padding: "14px 16px 0" }}>{children}</div>
        <div
          style={{
            height: 64,
            flex: "none",
            background: "var(--sidebar)",
            borderTop: "1px solid var(--border-subtle)",
            display: "grid",
            gridTemplateColumns: "repeat(6, 1fr)",
            paddingTop: 8,
          }}
        >
          {NAV.map((n) => {
            const on = n.key === active;
            return (
              <div key={n.key} style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 3 }}>
                <span
                  style={{
                    width: 40,
                    height: 26,
                    borderRadius: 13,
                    display: "grid",
                    placeItems: "center",
                    background: on ? "var(--raised)" : "transparent",
                    color: on ? "var(--accent)" : "var(--muted)",
                    boxShadow: on ? "var(--lift-sm)" : "none",
                  }}
                >
                  <RoomIcon name={n.key} size={17} stroke={on ? 1.8 : 1.6} />
                </span>
                <span style={{ fontSize: 7, fontWeight: on ? 700 : 500, color: on ? "var(--ink)" : "var(--muted)", letterSpacing: 0 }}>
                  {n.label}
                </span>
              </div>
            );
          })}
        </div>
      </div>
    </PhoneFrame>
  );
}

const panel: CSSProperties = {
  background: "var(--panel)",
  border: "1px solid var(--border)",
  borderRadius: 11,
  boxShadow: "var(--lift-sm)",
};

function Chip({ children, on, tone }: { children: ReactNode; on?: boolean; tone?: string }) {
  return (
    <span
      style={{
        display: "inline-flex",
        alignItems: "center",
        gap: 4,
        height: 22,
        padding: "0 9px",
        borderRadius: 7,
        fontSize: 9.5,
        fontWeight: 600,
        letterSpacing: 0,
        whiteSpace: "nowrap",
        background: on ? "var(--raised)" : "transparent",
        color: tone ?? (on ? "var(--ink)" : "var(--muted)"),
        boxShadow: on ? "var(--lift-sm)" : "inset 0 0 0 1px var(--border-subtle)",
      }}
    >
      {children}
    </span>
  );
}

function Check({ done }: { done?: boolean }) {
  return (
    <span
      style={{
        width: 16,
        height: 16,
        borderRadius: 99,
        flex: "none",
        display: "grid",
        placeItems: "center",
        background: done ? "var(--accent)" : "var(--raised)",
        boxShadow: done ? "none" : "inset 0 0 0 1px var(--border)",
      }}
    >
      {done && (
        <svg width="10" height="10" viewBox="0 0 14 14" fill="none" stroke="var(--accent-ink)" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round">
          <path d="m3.2 7.4 2.5 2.5 5-5.4" />
        </svg>
      )}
    </span>
  );
}

/* ---------- screens ---------- */

export function TodayScreen() {
  return <LayeredPhone />;
}

export function TasksScreen() {
  const rows: { t: string; tag: string; dot: string; done?: boolean; lift?: boolean }[] = [
    { t: "Call Aunt Salma", tag: "High", dot: "var(--accent)", done: true },
    { t: "Send the invoice", tag: "High", dot: "var(--accent)" },
    { t: "Water the plants", tag: "Medium", dot: "var(--amber)", lift: true },
    { t: "Read twenty pages", tag: "Low", dot: "var(--lavender)" },
    { t: "Book the dentist", tag: "None", dot: "var(--muted)" },
  ];
  return (
    <Shell active="tasks" eyebrow="Tasks & intentions" title="What matters today">
      <div style={{ display: "flex", gap: 6, marginBottom: 14 }}>
        <Chip on>All · 5</Chip>
        <Chip>Today · 3</Chip>
        <Chip tone="var(--danger)">High · 1</Chip>
      </div>
      <div style={{ ...lbl, marginBottom: 8 }}>Today</div>
      <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
        {rows.map((r) => (
          <div
            key={r.t}
            style={{
              ...panel,
              height: 42,
              display: "flex",
              alignItems: "center",
              gap: 10,
              padding: "0 12px",
              position: "relative",
              ...(r.lift
                ? {
                    background: "var(--raised)",
                    transform: "translateY(-4px) scale(1.035)",
                    boxShadow: "var(--lift)",
                    zIndex: 2,
                  }
                : null),
            }}
          >
            <Check done={r.done} />
            <span style={{ flex: 1, fontSize: 11, letterSpacing: 0, textDecoration: r.done ? "line-through" : "none", color: r.done ? "var(--muted)" : "var(--ink)" }}>
              {r.t}
            </span>
            <span style={{ fontSize: 8.5, color: "var(--muted)", letterSpacing: 0 }}>#{r.tag}</span>
            <span style={{ width: 6, height: 6, borderRadius: 9, background: r.dot }} />
            {r.lift && (
              <span style={{ position: "absolute", right: -1, top: 0, bottom: 0, width: 0 }} />
            )}
          </div>
        ))}
      </div>
      <div
        style={{
          position: "absolute",
          left: 16,
          bottom: 14,
          width: 206,
          height: 40,
          borderRadius: 11,
          background: "var(--raised)",
          boxShadow: "var(--lift-sm)",
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
          padding: "0 14px",
          fontSize: 10,
          letterSpacing: 0,
        }}
      >
        Moved to done
        <b style={{ color: "var(--accent)" }}>Undo</b>
      </div>
      <div
        style={{
          position: "absolute",
          right: 16,
          bottom: 10,
          width: 48,
          height: 48,
          borderRadius: 16,
          background: "var(--accent)",
          display: "grid",
          placeItems: "center",
          boxShadow: "0 8px 18px -6px rgba(0,0,0,.5)",
        }}
      >
        <svg width="18" height="18" viewBox="0 0 18 18" stroke="var(--accent-ink)" strokeWidth="2" strokeLinecap="round">
          <path d="M9 3v12M3 9h12" />
        </svg>
      </div>
    </Shell>
  );
}

export function FocusScreen() {
  const C = 2 * Math.PI * 80;
  const bars = [38, 62, 44, 80, 58, 30, 70];
  return (
    <Shell active="focus" eyebrow="Focus room" title="Deep work">
      <div style={{ display: "grid", placeItems: "center", marginTop: 2 }}>
        <div style={{ position: "relative", width: 196, height: 196 }}>
          <div
            className="breathing"
            style={{
              position: "absolute",
              inset: -10,
              borderRadius: 999,
              border: "1px solid var(--border)",
              animation: "breathe 6s ease-in-out infinite",
              ["--grow" as string]: 1.05,
            }}
          />
          <svg width="196" height="196" viewBox="0 0 196 196" fill="none" style={{ position: "relative" }}>
            <circle cx="98" cy="98" r="80" stroke="var(--track)" strokeWidth="10" />
            <circle
              cx="98"
              cy="98"
              r="80"
              stroke="var(--accent)"
              strokeWidth="10"
              strokeLinecap="round"
              strokeDasharray={C}
              strokeDashoffset={C * 0.38}
              transform="rotate(-90 98 98)"
            />
          </svg>
          <div style={{ position: "absolute", inset: 0, display: "grid", placeItems: "center", textAlign: "center" }}>
            <div>
              <div className="font-mono tnum" style={{ fontSize: 42, lineHeight: 1, letterSpacing: "-0.04em" }}>17:42</div>
              <div style={{ fontSize: 9, color: "var(--muted)", marginTop: 6, letterSpacing: 0 }}>block 2 of 4</div>
            </div>
          </div>
        </div>
      </div>
      <div style={{ display: "flex", justifyContent: "center", alignItems: "center", gap: 18, marginTop: 18 }}>
        <span style={{ width: 38, height: 38, borderRadius: 99, background: "var(--raised)", boxShadow: "var(--lift-sm)", display: "grid", placeItems: "center" }}>
          <svg width="14" height="14" viewBox="0 0 16 16" fill="none" stroke="var(--muted)" strokeWidth="1.6" strokeLinecap="round">
            <path d="M3 8a5 5 0 1 0 1.6-3.7M3 2.5v3h3" />
          </svg>
        </span>
        <span style={{ width: 58, height: 58, borderRadius: 99, background: "var(--accent)", display: "grid", placeItems: "center", boxShadow: "0 10px 20px -8px rgba(0,0,0,.55)" }}>
          <svg width="18" height="18" viewBox="0 0 18 18" fill="var(--accent-ink)">
            <rect x="4" y="3" width="3.6" height="12" rx="1.2" />
            <rect x="10.4" y="3" width="3.6" height="12" rx="1.2" />
          </svg>
        </span>
        <span style={{ width: 38, height: 38, borderRadius: 99, background: "var(--raised)", boxShadow: "var(--lift-sm)", display: "grid", placeItems: "center" }}>
          <svg width="14" height="14" viewBox="0 0 16 16" fill="var(--muted)" stroke="var(--muted)" strokeWidth="1.2" strokeLinejoin="round">
            <path d="M3 3.5v9l6-4.5zM12.5 3v10" />
          </svg>
        </span>
      </div>
      <div style={{ ...panel, marginTop: 18, padding: "10px 12px", display: "flex", justifyContent: "space-between", alignItems: "flex-end" }}>
        <div>
          <div style={lbl}>Break budget</div>
          <div className="display tnum" style={{ fontSize: 19, marginTop: 3 }}>4:10</div>
        </div>
        <div style={{ display: "flex", alignItems: "flex-end", gap: 4, height: 32 }}>
          {bars.map((b, i) => (
            <span
              key={i}
              style={{
                width: 7,
                height: `${b * 0.4}px`,
                borderRadius: 3,
                background: i === 6 ? "var(--accent)" : "var(--track)",
              }}
            />
          ))}
        </div>
      </div>
      <div style={{ ...lbl, margin: "14px 0 7px" }}>Profile</div>
      <div style={{ display: "flex", gap: 6 }}>
        <Chip on>Deep work</Chip>
        <Chip>Study</Chip>
        <Chip>Light</Chip>
      </div>
    </Shell>
  );
}

function Avatar({ name, tone }: { name: string; tone: string }) {
  return (
    <span
      style={{
        width: 30,
        height: 30,
        borderRadius: 99,
        flex: "none",
        display: "grid",
        placeItems: "center",
        fontSize: 11,
        fontWeight: 700,
        letterSpacing: 0,
        color: tone,
        background: `color-mix(in srgb, ${tone} 20%, var(--panel))`,
        boxShadow: `inset 0 0 0 1px color-mix(in srgb, ${tone} 35%, transparent)`,
      }}
    >
      {name[0]}
    </span>
  );
}

export function PeopleScreen() {
  const people = [
    { n: "Amma", r: "Mother", note: "Birthday in 6 days · likes jasmine", tone: "var(--lavender)" },
    { n: "Rafi", r: "Old flatmate", note: "Last spoke five weeks ago", tone: "var(--amber)", warn: true },
    { n: "Nadia", r: "Sister", note: "Spoke yesterday", tone: "var(--sage)" },
    { n: "Tariq", r: "Friend", note: "Twelve days ago", tone: "var(--danger)" },
    { n: "Mira", r: "Colleague", note: "Last week", tone: "var(--lavender)" },
  ];
  return (
    <Shell active="people" eyebrow="My people" title="Who you care about">
      <div style={{ display: "flex", gap: 6, marginBottom: 12 }}>
        <Chip on>All</Chip>
        <Chip>Family</Chip>
        <Chip>Friends</Chip>
      </div>
      <div
        style={{
          ...panel,
          padding: "10px 12px",
          marginBottom: 12,
          borderColor: "color-mix(in srgb, var(--amber) 45%, var(--border))",
        }}
      >
        <div style={{ ...lbl, color: "var(--amber)" }}>Reconnect</div>
        <div className="display" style={{ fontSize: 13.5, lineHeight: 1.3, marginTop: 4 }}>
          It has been five weeks since you and Rafi spoke.
        </div>
      </div>
      <div style={{ display: "flex", flexDirection: "column", gap: 7 }}>
        {people.map((p) => (
          <div key={p.n} style={{ ...panel, height: 48, display: "flex", alignItems: "center", gap: 10, padding: "0 11px" }}>
            <Avatar name={p.n} tone={p.tone} />
            <span style={{ flex: 1, minWidth: 0 }}>
              <span style={{ display: "block", fontSize: 11.5, fontWeight: 600, letterSpacing: 0 }}>
                {p.n} <span style={{ color: "var(--muted)", fontWeight: 500, fontSize: 9.5 }}>· {p.r}</span>
              </span>
              <span style={{ display: "block", fontSize: 9, color: p.warn ? "var(--amber)" : "var(--muted)", marginTop: 1, letterSpacing: 0, whiteSpace: "nowrap" }}>
                {p.note}
              </span>
            </span>
          </div>
        ))}
        <div
          style={{
            height: 38,
            borderRadius: 11,
            border: "1px dashed var(--border)",
            display: "grid",
            placeItems: "center",
            fontSize: 10,
            color: "var(--muted)",
            letterSpacing: 0,
          }}
        >
          + Add someone
        </div>
      </div>
    </Shell>
  );
}

export function QuotesScreen() {
  const cats: [string, number, boolean?][] = [
    ["Motivation", 185],
    ["Mindfulness", 171],
    ["Love", 47],
    ["Stoicism", 45, true],
    ["Discipline", 11],
    ["Humor", 5],
  ];
  return (
    <Shell active="quotes" eyebrow="A little inspiration" title="Quote of the day">
      <div style={{ ...panel, borderRadius: 13, padding: "14px 14px 12px", position: "relative" }}>
        <div style={{ width: 16, height: 2, background: "var(--accent)", borderRadius: 2 }} />
        <div className="display" style={{ fontSize: 16.5, lineHeight: 1.3, fontStyle: "normal", marginTop: 10, letterSpacing: "-0.015em" }}>
          We suffer more often in imagination than in reality.
        </div>
        <div style={{ ...lbl, marginTop: 12 }}>Seneca · Stoicism</div>
        <div style={{ display: "flex", gap: 7, marginTop: 11 }}>
          <span style={{ height: 24, padding: "0 10px", borderRadius: 8, background: "var(--accent)", color: "var(--accent-ink)", fontSize: 9.5, fontWeight: 700, display: "inline-flex", alignItems: "center", gap: 5 }}>
            <svg width="10" height="10" viewBox="0 0 24 24" fill="currentColor"><path d="M12 21s-7.5-4.6-9.6-9.3C.9 8.2 3 4.5 6.7 4.5c2 0 3.5 1 5.3 3 1.8-2 3.3-3 5.3-3 3.700 0 5.800 3.700 4.300 7.200C19.500 16.400 12 21 12 21z" /></svg>
            Saved
          </span>
          <Chip>Share as image</Chip>
        </div>
      </div>
      <div style={{ ...lbl, margin: "14px 0 7px" }}>520 quotes · seven categories</div>
      <div style={{ display: "flex", flexWrap: "wrap", gap: 6 }}>
        {cats.map(([c, n, on]) => (
          <Chip key={c} on={on}>
            {c} <span style={{ opacity: 0.6, fontWeight: 500 }}>{n}</span>
          </Chip>
        ))}
      </div>
      <div style={{ marginTop: 12, display: "flex", flexDirection: "column", gap: 7 }}>
        {[
          ["The soul becomes dyed with the colour of its thoughts.", "Marcus Aurelius"],
          ["First say to yourself what you would be; then do what you have to do.", "Epictetus"],
        ].map(([q, a]) => (
          <div key={a} style={{ ...panel, padding: "9px 12px" }}>
            <div className="display" style={{ fontSize: 11, fontStyle: "normal", lineHeight: 1.35 }}>{q}</div>
            <div style={{ ...lbl, fontSize: 7, marginTop: 4 }}>{a}</div>
          </div>
        ))}
      </div>
    </Shell>
  );
}

export function RemindersScreen() {
  return (
    <Shell active="reminders" eyebrow="Reminders" title="Say it, and mean it">
      <div style={{ ...panel, borderColor: "color-mix(in srgb, var(--accent) 55%, var(--border))", padding: "10px 12px" }}>
        <div style={{ fontSize: 11.5, letterSpacing: 0 }}>
          call mom tomorrow at 7pm
          <span style={{ display: "inline-block", width: 1, height: 12, background: "var(--accent)", marginLeft: 2, verticalAlign: -2 }} />
        </div>
        <div style={{ display: "flex", gap: 6, marginTop: 8 }}>
          <Chip on tone="var(--accent)">Tomorrow · 7:00 pm</Chip>
          <Chip>Once</Chip>
        </div>
      </div>
      <div style={{ ...lbl, margin: "14px 0 7px" }}>Upcoming</div>
      <div style={{ display: "flex", flexDirection: "column", gap: 7 }}>
        {[
          ["Call Amma", "Tomorrow, 7:00 pm"],
          ["Pay the electricity bill", "Friday, 9:00 am"],
          ["Rafi's birthday", "3 January"],
        ].map(([t, w]) => (
          <div key={t} style={{ ...panel, height: 40, display: "flex", alignItems: "center", gap: 10, padding: "0 11px" }}>
            <span style={{ width: 22, height: 22, borderRadius: 99, background: "var(--raised)", display: "grid", placeItems: "center", color: "var(--muted)" }}>
              <RoomIcon name="reminders" size={12} />
            </span>
            <span style={{ flex: 1, fontSize: 11, letterSpacing: 0 }}>{t}</span>
            <span style={{ fontSize: 8.5, color: "var(--muted)", letterSpacing: 0 }}>{w}</span>
          </div>
        ))}
      </div>
      <div style={{ ...lbl, margin: "14px 0 7px", color: "var(--danger)" }}>Missed</div>
      <div style={{ ...panel, padding: "10px 11px", borderColor: "color-mix(in srgb, var(--danger) 40%, var(--border))" }}>
        <div style={{ display: "flex", justifyContent: "space-between", fontSize: 11, letterSpacing: 0 }}>
          Renew the passport <span style={{ fontSize: 8.5, color: "var(--muted)" }}>Yesterday</span>
        </div>
        <div style={{ display: "flex", gap: 5, marginTop: 8 }}>
          {["10 min", "30 min", "60 min", "Tomorrow"].map((s) => (
            <Chip key={s}>{s}</Chip>
          ))}
        </div>
      </div>
    </Shell>
  );
}

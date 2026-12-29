import type { CSSProperties, ReactNode } from "react";
import { RoomIcon, type RoomKey } from "./Icons";
import { useTheme } from "../lib/theme";

/**
 * The dashboard, built as seven real planes in 3D space.
 * Each plane is one design token from the app's docs/DESIGN.md. At --spread: 0 they collapse into the screen.
 * Everything here is absolutely positioned on a 300x620 screen inside a 320x640 device.
 */

export const LAYERS = [
  {
    token: "device",
    title: "Hardware",
    line: "Glass and bezel. Not a token — just the thing everything else sits on.",
    hex: { dark: "#100e0a", light: "#0b0906" },
  },
  {
    token: "paper",
    title: "The sheet",
    line: "Window background. Warm stock in both themes, and never translucent: nothing floats over anything.",
    hex: { dark: "#14130f", light: "#f1ece0" },
  },
  {
    token: "sunk",
    title: "The well",
    line: "Tracks, dividers, pressed surfaces and the bottom bar, cut a step below the card instead of floating above it.",
    hex: { dark: "#0f0e0b", light: "#e8e2d2" },
  },
  {
    token: "card",
    title: "One step up",
    line: "Cards, sheets, inputs. A paper fill, a one-and-a-half-pixel ink edge, and that is the whole elevation system.",
    hex: { dark: "#1d1b16", light: "#fbf8f1" },
  },
  {
    token: "line",
    title: "The edge",
    line: "Hairlines. Where a shape needs to be deeper, it is drawn again in ink, offset a few pixels — a hard shadow, never a blur.",
    hex: { dark: "#34312a", light: "#dad2bf" },
  },
  {
    token: "sage",
    title: "The one accent",
    line: "The primary action, today's ring, the active tab — the same green in every room. The five hues moved down to label data: a priority, a person, a quote card, a finished session.",
    hex: { dark: "#9dbaaa", light: "#4f6e5e" },
  },
  {
    token: "text",
    title: "The words",
    line: "Newsreader for the half of a headline that should feel written, Bricolage Grotesque for the interface, JetBrains Mono for counts and clocks.",
    hex: { dark: "#f3eee2", light: "#1c1a15" },
  },
] as const;

const A = (x: number, y: number, w: number, h: number, s: CSSProperties = {}): CSSProperties => ({
  position: "absolute",
  left: x + 10,
  top: y + 10,
  width: w,
  height: h,
  ...s,
});

const NAV: { key: RoomKey; label: string }[] = [
  { key: "today", label: "Today" },
  { key: "tasks", label: "Tasks" },
  { key: "focus", label: "Focus" },
  { key: "people", label: "People" },
  { key: "quotes", label: "Quotes" },
  { key: "reminders", label: "Reminders" },
];

const CIRC = 2 * Math.PI * 31.5;

const card: CSSProperties = {
  background: "var(--panel)",
  border: "1px solid var(--border)",
  borderRadius: 13,
  boxShadow: "var(--lift-sm)",
};

function Layer({ i, active, children }: { i: number; active: number; children: ReactNode }) {
  const on = active < 0 || active === i;
  return (
    <div
      style={{
        position: "absolute",
        inset: 0,
        transform: `translateZ(calc(var(--spread, 0px) * ${i}))`,
        opacity: on ? 1 : 0.3,
        transition: "opacity 0.55s ease, filter 0.55s ease",
        filter:
          active >= 0 && active === i
            ? "drop-shadow(0 0 0.7px var(--hi)) drop-shadow(0 0 1px var(--hi)) drop-shadow(0 0 14px color-mix(in srgb, var(--hi) 22%, transparent))"
            : "none",
        pointerEvents: "none",
      }}
    >
      {children}
    </div>
  );
}

/** Tags live outside the layer wrappers so they can stay in the 3D context and face the camera. */
function Tag({ i, hex, active }: { i: number; hex: string; active: number }) {
  const L = LAYERS[i];
  const current = active === i;
  const dim = active < 0 || current ? 1 : 0.45;
  return (
    <div
      className="preserve"
      style={{
        position: "absolute",
        left: 0,
        top: 0,
        width: 320,
        height: 640,
        transform: `translateZ(calc(var(--spread, 0px) * ${i}))`,
        pointerEvents: "none",
      }}
    >
      <div className="preserve" style={{ position: "absolute", left: 316, top: 40, width: 0, height: 0 }}>
        <span
          style={{
            position: "absolute",
            left: 0,
            top: 0,
            width: 44,
            height: 1,
            background: current ? "var(--hi)" : "var(--muted)",
            opacity: `calc(var(--tag, 0) * ${current ? 1 : 0.6})` as unknown as number,
          }}
        />
        <div
          className="preserve"
          style={{
            position: "absolute",
            left: 44,
            top: -14,
            transformOrigin: "0 50%",
            transform:
              "rotateZ(calc(var(--rz, 0) * -1deg)) rotateY(calc(var(--ry, 0) * -1deg)) rotateX(calc(var(--rx, 0) * -1deg))",
          }}
        >
          <span
            style={{
              display: "inline-flex",
              alignItems: "center",
              gap: 8,
              height: 28,
              padding: "0 11px 0 9px",
              borderRadius: 8,
              background: "var(--panel)",
              border: `1px solid ${current ? "var(--hi)" : "var(--border)"}`,
              fontFamily: "var(--font-mono)",
              fontSize: 11.5,
              lineHeight: 1,
              color: "var(--ink)",
              whiteSpace: "nowrap",
              boxShadow: "var(--lift-sm)",
              opacity: `calc(var(--tag, 0) * ${dim})` as unknown as number,
              transition: "border-color .4s",
            }}
          >
            <span style={{ width: 9, height: 9, borderRadius: 3, background: hex, boxShadow: "0 0 0 1px rgba(128,128,128,.45)" }} />
            <span style={{ color: "var(--muted)" }}>0{i}</span>
            <span>{L.token}</span>
            {L.token !== "device" && <span style={{ color: "var(--muted)" }}>{hex}</span>}
          </span>
        </div>
      </div>
    </div>
  );
}

export default function LayeredPhone({
  active = -1,
  tags = false,
  extras,
}: {
  active?: number;
  tags?: boolean;
  extras?: ReactNode;
}) {
  const theme = useTheme();
  const layer = (i: number, children: ReactNode) => (
    <Layer i={i} active={active}>
      {children}
    </Layer>
  );

  return (
    <div
      className="preserve"
      style={{
        position: "relative",
        width: 320,
        height: 640,
        transform:
          "rotateX(calc(var(--rx, 0) * 1deg)) rotateY(calc(var(--ry, 0) * 1deg)) rotateZ(calc(var(--rz, 0) * 1deg))",
        willChange: "transform",
      }}
    >
      {/* 0 — hardware */}
      {layer(
        0,
        <div
          style={{
            position: "absolute",
            inset: 0,
            borderRadius: 46,
            background: "var(--device)",
            boxShadow:
              "0 0 0 1px var(--border), inset 0 0 0 1px rgba(255,255,255,.05), 0 50px 80px -30px rgba(0,0,0,.65), 0 20px 30px -20px rgba(0,0,0,.5)",
          }}
        />,
      )}

      {/* 1 — bg */}
      {layer(
        1,
        <div
          style={{
            ...A(0, 0, 300, 620),
            borderRadius: 36,
            background:
              "radial-gradient(120% 46% at 50% 0%, rgba(219,227,173,0.07), transparent 70%), var(--bg)",
            boxShadow: "inset 0 0 0 1px var(--border-subtle)",
          }}
        />,
      )}

      {/* 2 — sidebar */}
      {layer(
        2,
        <div
          style={{
            ...A(0, 556, 300, 64),
            borderRadius: "0 0 36px 36px",
            background: "var(--sidebar)",
            borderTop: "1px solid var(--border-subtle)",
            boxShadow: "0 -8px 18px -8px rgba(0,0,0,.35)",
          }}
        />,
      )}

      {/* 3 — panel */}
      {layer(
        3,
        <>
          <div style={{ ...A(16, 148, 268, 112), ...card }} />
          <div style={{ ...A(16, 272, 130, 130), ...card }} />
          <div style={{ ...A(154, 272, 130, 130), ...card }} />
          <div style={{ ...A(16, 414, 130, 66), ...card, borderRadius: 11 }} />
          <div style={{ ...A(154, 414, 130, 66), ...card, borderRadius: 11 }} />
        </>,
      )}

      {/* 4 — panel-raised */}
      {layer(
        4,
        <>
          <svg style={A(46, 302, 70, 70)} viewBox="0 0 70 70" fill="none">
            <circle cx="35" cy="35" r="31.5" stroke="var(--track)" strokeWidth="7" />
          </svg>
          <div style={{ ...A(164, 282, 48, 20), background: "var(--raised)", borderRadius: 7, boxShadow: "var(--lift-sm)" }} />
          {[326, 354, 382].map((c) => (
            <div
              key={c}
              style={{
                ...A(166, c - 7, 14, 14),
                borderRadius: 999,
                background: "var(--raised)",
                boxShadow: "inset 0 0 0 1px var(--border)",
              }}
            />
          ))}
          <div style={{ ...A(16, 494, 200, 40), background: "var(--raised)", borderRadius: 11, boxShadow: "var(--lift-sm)" }} />
          <div style={{ ...A(5, 564, 40, 28), background: "var(--raised)", borderRadius: 14, boxShadow: "var(--lift-sm)" }} />
        </>,
      )}

      {/* 5 — accent + the semantic colours */}
      {layer(
        5,
        <>
          <RoomIcon name="today" size={40} stroke={1.25} style={{ ...A(240, 40, 40, 40), color: "var(--accent)" }} />
          <div style={A(30, 166, 16, 2, { background: "var(--accent)", borderRadius: 2 })} />
          <svg style={A(46, 302, 70, 70)} viewBox="0 0 70 70" fill="none">
            <circle
              cx="35"
              cy="35"
              r="31.5"
              stroke="var(--accent)"
              strokeWidth="7"
              strokeLinecap="round"
              strokeDasharray={CIRC}
              strokeDashoffset={CIRC * 0.6}
              transform="rotate(-90 35 35)"
            />
          </svg>
          <div style={{ ...A(166, 319, 14, 14), borderRadius: 999, background: "var(--accent)" }}>
            <svg viewBox="0 0 14 14" width="14" height="14" fill="none" stroke="var(--accent-ink)" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <path d="m3.8 7.2 2.1 2.1 4.3-4.6" />
            </svg>
          </div>
          <div style={A(112, 428, 20, 20, { borderRadius: 999, background: "var(--accent)", opacity: 0.9 })} />
          <div
            style={{
              ...A(252, 428, 20, 20),
              borderRadius: 999,
              background: "var(--accent)",
              display: "grid",
              placeItems: "center",
            }}
          >
            <span
              style={{
                marginLeft: 2,
                width: 0,
                height: 0,
                borderTop: "4px solid transparent",
                borderBottom: "4px solid transparent",
                borderLeft: "6px solid var(--accent-ink)",
              }}
            />
          </div>
          <div style={{ ...A(176, 505, 36, 16), color: "var(--accent)", fontSize: 10, fontWeight: 700, lineHeight: "16px", textAlign: "right" }}>
            Undo
          </div>
          <div
            style={{
              ...A(234, 492, 48, 48),
              borderRadius: 16,
              background: "var(--accent)",
              display: "grid",
              placeItems: "center",
              boxShadow: "0 8px 18px -6px rgba(0,0,0,.5), 0 0 0 1px rgba(255,255,255,.1) inset",
            }}
          >
            <svg width="18" height="18" viewBox="0 0 18 18" stroke="var(--accent-ink)" strokeWidth="2" strokeLinecap="round">
              <path d="M9 3v12M3 9h12" />
            </svg>
          </div>
          <RoomIcon name="today" size={17} stroke={1.8} style={{ ...A(16.5, 569.5, 17, 17), color: "var(--accent)" }} />
        </>,
      )}

      {/* 6 — text */}
      {layer(
        6,
        <>
          <div style={A(22, 11, 40, 12, { fontSize: 10.5, fontWeight: 700, letterSpacing: 0 })}>9:41</div>
          <div style={A(144, 10, 12, 12, { borderRadius: 99, background: "var(--device)", boxShadow: "0 0 0 1px var(--border)" })} />
          <div style={A(236, 12, 12, 9)}>
            {[3, 5, 7, 9].map((h, k) => (
              <span
                key={h}
                style={{ position: "absolute", left: k * 3.2, bottom: 0, width: 2, height: h, borderRadius: 1, background: "var(--ink)" }}
              />
            ))}
          </div>
          <div style={A(254, 12, 18, 9, { borderRadius: 3, boxShadow: "inset 0 0 0 1px var(--ink)", opacity: 0.9 })}>
            <span style={{ position: "absolute", left: 2, top: 2, right: 5, bottom: 2, borderRadius: 1, background: "var(--ink)" }} />
          </div>

          <div style={A(20, 44, 220, 10, { fontSize: 7.5, fontWeight: 700, letterSpacing: "0.16em", color: "var(--muted)" })}>
            MONDAY, 25 DECEMBER
          </div>
          <div
            style={A(20, 56, 220, 62, {
              fontFamily: "var(--font-serif)",
              fontWeight: 400,
              fontSize: 27,
              lineHeight: 1.06,
              letterSpacing: "-0.012em",
              color: "var(--ink)",
            })}
          >
            Good morning,
            <br />
            <span style={{ fontStyle: "normal" }}>Mahim.</span>
          </div>
          <div style={A(20, 122, 240, 14, { fontSize: 10.5, color: "var(--muted)", letterSpacing: 0 })}>
            Three things open today. That is plenty.
          </div>

          <div
            style={A(30, 176, 244, 56, {
              fontFamily: "var(--font-serif)",
              fontWeight: 400,
              fontSize: 12.5,
              lineHeight: 1.38,
              fontStyle: "normal",
              letterSpacing: "-0.005em",
              color: "var(--ink)",
            })}
          >
            The impediment to action advances action. What stands in the way becomes the way.
          </div>
          <div style={A(30, 238, 240, 10, { fontSize: 7, fontWeight: 700, letterSpacing: "0.16em", color: "var(--muted)" })}>
            MARCUS AURELIUS · STOICISM
          </div>

          <div style={A(28, 284, 100, 10, { fontSize: 7, fontWeight: 700, letterSpacing: "0.16em", color: "var(--muted)" })}>YOUR DAY</div>
          <div style={{ ...A(46, 302, 70, 70), display: "grid", placeItems: "center", textAlign: "center" }}>
            <div>
              <div className="display" style={{ fontSize: 20, lineHeight: 1 }}>2/5</div>
              <div style={{ fontSize: 7, color: "var(--muted)", marginTop: 2, letterSpacing: 0 }}>done</div>
            </div>
          </div>
          <div style={A(22, 380, 118, 12, { fontSize: 8.5, color: "var(--muted)", textAlign: "center", letterSpacing: 0 })}>Three still open.</div>

          <div style={A(164, 282, 48, 20, { fontSize: 9, fontWeight: 700, display: "grid", placeItems: "center", letterSpacing: 0 })}>Today</div>
          <div style={A(216, 282, 50, 20, { fontSize: 9, fontWeight: 600, color: "var(--muted)", display: "grid", placeItems: "center", letterSpacing: 0 })}>Missed</div>
          {[
            ["Call Aunt Salma", true],
            ["Send the invoice", false],
            ["Water the plants", false],
          ].map(([t, done], k) => (
            <div
              key={t as string}
              style={A(188, 326 + k * 28 - 7, 92, 14, {
                fontSize: 9.5,
                lineHeight: "14px",
                letterSpacing: 0,
                color: done ? "var(--muted)" : "var(--ink)",
                textDecoration: done ? "line-through" : "none",
                whiteSpace: "nowrap",
              })}
            >
              {t as string}
            </div>
          ))}

          <div style={A(28, 425, 100, 10, { fontSize: 7, fontWeight: 700, letterSpacing: "0.16em", color: "var(--muted)" })}>QUICK ADD</div>
          <div style={A(28, 441, 90, 14, { fontSize: 10, letterSpacing: 0 })}>Speak, or type</div>
          <div style={A(166, 425, 80, 10, { fontSize: 7, fontWeight: 700, letterSpacing: "0.16em", color: "var(--muted)" })}>FOCUS</div>
          <div style={A(166, 441, 90, 14, { fontSize: 10, letterSpacing: 0 })}>No block running</div>

          <div style={A(30, 506, 120, 14, { fontSize: 10, letterSpacing: 0, whiteSpace: "nowrap" })}>Moved to done</div>

          {NAV.map((n, k) => (
            <div key={n.key}>
              {k > 0 && (
                <RoomIcon
                  name={n.key}
                  size={17}
                  stroke={1.6}
                  style={{ ...A(k * 50 + 16.5, 569.5, 17, 17), color: "var(--muted)" }}
                />
              )}
              <div
                style={A(k * 50, 595, 50, 10, {
                  fontSize: 7,
                  fontWeight: k === 0 ? 700 : 500,
                  textAlign: "center",
                  letterSpacing: 0,
                  color: k === 0 ? "var(--ink)" : "var(--muted)",
                })}
              >
                {n.label}
              </div>
            </div>
          ))}
          <div style={A(110, 611, 80, 3, { borderRadius: 2, background: "var(--ink)", opacity: 0.3 })} />
        </>,
      )}
      {tags && LAYERS.map((_, i) => <Tag key={i} i={i} hex={LAYERS[i].hex[theme]} active={active} />)}
      {extras}
    </div>
  );
}

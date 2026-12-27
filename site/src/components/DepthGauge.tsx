import { useEffect, useState } from "react";

const STOPS = [
  { id: "top", label: "Surface" },
  { id: "layers", label: "Layers" },
  { id: "rooms", label: "Rooms" },
  { id: "breath", label: "Breath" },
  { id: "bedrock", label: "Bedrock" },
  { id: "status", label: "Status" },
  { id: "install", label: "Install" },
];

/** A depth gauge on the right edge: you are always told how far down the page you are. */
export default function DepthGauge() {
  const [cur, setCur] = useState(0);
  const [pct, setPct] = useState(0);

  useEffect(() => {
    const on = () => {
      const y = window.scrollY + window.innerHeight * 0.4;
      let c = 0;
      STOPS.forEach((s, i) => {
        const el = document.getElementById(s.id);
        if (el && el.getBoundingClientRect().top + window.scrollY <= y) c = i;
      });
      setCur(c);
      const max = document.documentElement.scrollHeight - window.innerHeight;
      setPct(max > 0 ? window.scrollY / max : 0);
    };
    on();
    window.addEventListener("scroll", on, { passive: true });
    window.addEventListener("resize", on);
    return () => {
      window.removeEventListener("scroll", on);
      window.removeEventListener("resize", on);
    };
  }, []);

  return (
    <nav
      aria-label="Page depth"
      className="fixed right-5 top-1/2 z-40 hidden -translate-y-1/2 xl:block"
    >
      <div className="relative flex flex-col items-end gap-3.5">
        <span className="absolute bottom-1 right-[3px] top-1 w-px bg-line" />
        <span
          className="absolute right-[3px] top-1 w-px bg-hi transition-[height] duration-300"
          style={{ height: `calc((100% - 8px) * ${pct})` }}
        />
        {STOPS.map((s, i) => (
          <a key={s.id} href={`#${s.id}`} className="group relative flex min-h-8 items-center gap-3" aria-label={s.label}>
            <span
              className="font-mono text-[10.5px] transition-all duration-300"
              style={{
                opacity: i === cur ? 1 : 0,
                transform: i === cur ? "none" : "translateX(6px)",
                color: "var(--hi)",
              }}
            >
              {String(i).padStart(2, "0")} {s.label}
            </span>
            <span
              className="relative block size-[7px] rounded-full transition-all duration-300 group-hover:scale-125"
              style={{
                background: i <= cur ? "var(--hi)" : "var(--bg)",
                boxShadow: `0 0 0 1px ${i <= cur ? "var(--hi)" : "var(--muted)"}`,
              }}
            />
          </a>
        ))}
      </div>
    </nav>
  );
}

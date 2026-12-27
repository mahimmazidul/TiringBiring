import { useEffect, useState } from "react";
import { GithubMark, Mark, SunMoon } from "./Icons";
import { setTheme, useTheme } from "../lib/theme";

export const REPO = "https://github.com/mahimmazidul/TiringBiring";
export const RELEASES = "https://github.com/mahimmazidul/TiringBiring/releases";

const LINKS = [
  { id: "layers", label: "Layers" },
  { id: "rooms", label: "Rooms" },
  { id: "breath", label: "Breath" },
  { id: "bedrock", label: "Bedrock" },
  { id: "status", label: "Status" },
  { id: "install", label: "Install" },
];

export default function Nav() {
  const theme = useTheme();
  const [lifted, setLifted] = useState(false);

  useEffect(() => {
    const on = () => setLifted(window.scrollY > 24);
    on();
    window.addEventListener("scroll", on, { passive: true });
    return () => window.removeEventListener("scroll", on);
  }, []);

  return (
    <header className="pointer-events-none fixed inset-x-0 top-0 z-50 flex justify-center px-3 pt-3 sm:px-5 sm:pt-4">
      <nav
        aria-label="Primary"
        className="pointer-events-auto flex w-full max-w-[1120px] items-center justify-between gap-3 rounded-[14px] border border-line py-2 pl-4 pr-2 transition-all duration-500"
        style={{
          background: "var(--panel)",
          boxShadow: lifted ? "var(--lift)" : "var(--lift-sm)",
        }}
      >
        <a href="#top" className="flex items-center gap-2.5" aria-label="TiringBiring, back to top">
          <Mark size={26} />
          <span className="display text-[19px] leading-none tracking-[-0.03em]">TiringBiring</span>
        </a>

        <ul className="hidden items-center gap-0.5 lg:flex">
          {LINKS.map((l) => (
            <li key={l.id}>
              <a
                href={`#${l.id}`}
                className="rounded-lg px-3 py-1.5 text-[13px] font-medium text-muted transition-colors hover:bg-raised hover:text-ink"
              >
                {l.label}
              </a>
            </li>
          ))}
        </ul>

        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
            aria-label={theme === "dark" ? "Switch to the light palette" : "Switch to the dark palette"}
            className="grid size-9 place-items-center rounded-[9px] text-muted transition-colors hover:bg-raised hover:text-ink"
          >
            <SunMoon dark={theme === "dark"} />
          </button>
          <a
            href={REPO}
            target="_blank"
            rel="noreferrer"
            className="flex items-center gap-2 rounded-[9px] bg-accent px-3.5 py-2 text-[13px] font-semibold text-accent-ink transition-transform hover:-translate-y-px active:translate-y-0"
          >
            <GithubMark size={15} />
            <span>Source</span>
          </a>
        </div>
      </nav>
    </header>
  );
}

import { useEffect, useRef, useState } from "react";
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
  const [open, setOpen] = useState(false);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const panelRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const on = () => setLifted(window.scrollY > 24);
    on();
    window.addEventListener("scroll", on, { passive: true });
    return () => window.removeEventListener("scroll", on);
  }, []);

  // Escape closes the menu and puts focus back on the button that opened it; so does a tap
  // anywhere outside, and so does choosing a section.
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        setOpen(false);
        buttonRef.current?.focus();
      }
    };
    const onPointer = (e: PointerEvent) => {
      const t = e.target as Node;
      if (panelRef.current?.contains(t) || buttonRef.current?.contains(t)) return;
      setOpen(false);
    };
    document.addEventListener("keydown", onKey);
    document.addEventListener("pointerdown", onPointer);
    return () => {
      document.removeEventListener("keydown", onKey);
      document.removeEventListener("pointerdown", onPointer);
    };
  }, [open]);

  // A menu that is still open after a resize to desktop would sit on top of the real links.
  useEffect(() => {
    const mq = window.matchMedia("(min-width: 1024px)");
    const onWide = () => mq.matches && setOpen(false);
    mq.addEventListener("change", onWide);
    return () => mq.removeEventListener("change", onWide);
  }, []);

  return (
    <header className="pointer-events-none fixed inset-x-0 top-0 z-50 flex justify-center px-3 pt-3 sm:px-5 sm:pt-4">
      <nav
        aria-label="Primary"
        className="pointer-events-auto relative flex w-full max-w-[1120px] items-center justify-between gap-2 rounded-[14px] border border-line py-2 pl-3 pr-2 transition-all duration-500 sm:pl-4"
        style={{
          background: "var(--panel)",
          boxShadow: lifted ? "var(--lift)" : "var(--lift-sm)",
        }}
      >
        <a
          href="#top"
          className="flex min-h-11 items-center gap-2.5 rounded-lg pr-1"
          aria-label="TiringBiring, back to top"
        >
          <Mark size={26} />
          <span className="display text-[18px] leading-none tracking-[-0.03em] sm:text-[19px]">TiringBiring</span>
        </a>

        <ul className="hidden items-center gap-0.5 lg:flex">
          {LINKS.map((l) => (
            <li key={l.id}>
              <a
                href={`#${l.id}`}
                className="flex min-h-10 items-center rounded-lg px-3 text-[13px] font-medium text-muted transition-colors hover:bg-raised hover:text-ink"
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
            className="grid size-11 place-items-center rounded-[9px] text-muted transition-colors hover:bg-raised hover:text-ink"
          >
            <SunMoon dark={theme === "dark"} />
          </button>

          <a
            href={REPO}
            target="_blank"
            rel="noreferrer"
            className="flex min-h-11 items-center gap-2 rounded-[9px] bg-accent px-3.5 text-[13px] font-semibold text-accent-ink transition-transform hover:-translate-y-px active:translate-y-0 sm:px-3.5"
          >
            <GithubMark size={15} />
            <span className="hidden sm:inline">Source</span>
          </a>

          <button
            ref={buttonRef}
            type="button"
            onClick={() => setOpen((v) => !v)}
            aria-expanded={open}
            aria-controls="site-menu"
            aria-label={open ? "Close the section menu" : "Open the section menu"}
            className="grid size-11 place-items-center rounded-[9px] text-ink transition-colors hover:bg-raised lg:hidden"
          >
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" aria-hidden>
              {open ? <path d="M6 6l12 12M18 6 6 18" /> : <path d="M4 7h16M4 12h16M4 17h16" />}
            </svg>
          </button>
        </div>

        {/* The menu is a sibling of the nav's content, inside the same card, so it inherits the
            paper fill and the hard shadow instead of floating as a second surface. */}
        <div
          ref={panelRef}
          id="site-menu"
          hidden={!open}
          className="absolute inset-x-0 top-[calc(100%+0.5rem)] rounded-[14px] border border-line p-1.5 lg:hidden"
          style={{ background: "var(--panel)", boxShadow: "var(--lift)" }}
        >
          <ul className="grid grid-cols-2 gap-1">
            {LINKS.map((l) => (
              <li key={l.id}>
                <a
                  href={`#${l.id}`}
                  onClick={() => setOpen(false)}
                  className="flex min-h-11 items-center rounded-[9px] px-3 text-[14px] font-medium text-ink transition-colors hover:bg-raised"
                >
                  {l.label}
                </a>
              </li>
            ))}
          </ul>
          <a
            href="#install"
            onClick={() => setOpen(false)}
            className="mt-1 flex min-h-11 items-center justify-center rounded-[9px] bg-accent px-3 text-[14px] font-semibold text-accent-ink"
          >
            Get the APK
          </a>
        </div>
      </nav>
    </header>
  );
}

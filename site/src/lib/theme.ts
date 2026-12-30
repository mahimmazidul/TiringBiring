import { useSyncExternalStore } from "react";

export type Theme = "dark" | "light";

const get = (): Theme =>
  (document.documentElement.getAttribute("data-theme") as Theme) === "light" ? "light" : "dark";

const subscribe = (cb: () => void) => {
  const mo = new MutationObserver(cb);
  mo.observe(document.documentElement, { attributes: true, attributeFilter: ["data-theme"] });
  return () => mo.disconnect();
};

export function useTheme(): Theme {
  return useSyncExternalStore(subscribe, get, () => "dark" as Theme);
}

const PAPER = { dark: "#14130f", light: "#f6f1e6" };

/** Applies a palette. `persist` is false when the OS preference, not the reader, is deciding. */
export function setTheme(t: Theme, persist = true) {
  document.documentElement.setAttribute("data-theme", t);
  // The two theme-color metas carry media queries; keep the un-queried last one in step so
  // browsers that ignore the media attribute still get the current paper colour.
  document.querySelectorAll('meta[name="theme-color"]').forEach((meta) => {
    if (!meta.getAttribute("media")) meta.setAttribute("content", PAPER[t]);
  });
  if (!persist) return;
  try {
    localStorage.setItem("tb-theme", t);
  } catch {
    /* storage can be unavailable; the choice just will not persist */
  }
}

function savedPreference(): Theme | null {
  try {
    const v = localStorage.getItem("tb-theme");
    return v === "light" || v === "dark" ? v : null;
  } catch {
    return null;
  }
}

/**
 * Follows the OS on first visit — the inline script in index.html has already painted the right
 * palette, this keeps the toggle and the meta colours in agreement — and keeps following it until
 * the reader picks a side.
 */
export function initTheme() {
  const saved = savedPreference();
  const media = window.matchMedia("(prefers-color-scheme: light)");
  setTheme(saved ?? (media.matches ? "light" : "dark"), saved !== null);

  const onSystem = (e: MediaQueryListEvent) => {
    if (savedPreference() === null) setTheme(e.matches ? "light" : "dark", false);
  };
  if (media.addEventListener) media.addEventListener("change", onSystem);
  else media.addListener(onSystem);
}

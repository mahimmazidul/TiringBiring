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

export function setTheme(t: Theme) {
  document.documentElement.setAttribute("data-theme", t);
  document
    .querySelector('meta[name="theme-color"]')
    ?.setAttribute("content", t === "dark" ? "#1a1e1b" : "#f4f3eb");
  try {
    localStorage.setItem("tb-theme", t);
  } catch {
    /* storage can be unavailable; the choice just will not persist */
  }
}

export function initTheme() {
  let saved: string | null = null;
  try {
    saved = localStorage.getItem("tb-theme");
  } catch {
    saved = null;
  }
  if (saved === "light" || saved === "dark") setTheme(saved);
}

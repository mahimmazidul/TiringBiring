import { useState } from "react";
import { Arrow, Copy, GithubMark, Mark, Tick } from "../components/Icons";
import { RELEASES, REPO } from "../components/Nav";
import Reveal from "../components/Reveal";

const ABIS = [
  { id: "arm64-v8a", title: "arm64-v8a", note: "Covers almost every phone made since 2016. Start here.", size: "3.3 MB" },
  { id: "armeabi-v7a", title: "armeabi-v7a", note: "The 32-bit fallback for older phones.", size: "3.3 MB" },
  { id: "x86_64", title: "x86_64", note: "Emulators and Intel devices.", size: "3.3 MB" },
  { id: "universal", title: "universal", note: "Every ABI in one file, if you would rather not choose.", size: "3.4 MB" },
];

const CMD = `git clone https://github.com/mahimmazidul/TiringBiring.git
cd TiringBiring && git switch dev
./gradlew assembleDebug`;

const DOCS = [
  ["AGENTS.md", "Operating rules, roles, GitHub workflow"],
  ["BUILD.md", "Feature, UI and animation specification"],
  ["ARCHITECTURE.md", "Module graph, Room schema, DI, contracts"],
  ["ROADMAP.md", "Sprint plan and feature status"],
  ["QA.md", "Test cases, edge cases, manual checklist"],
  ["SETUP.md", "Local development setup"],
  ["docs/DESIGN.md", "The paper-and-ink system: tokens, type, components"],
  ["CHANGELOG.md", "Human-readable history"],
];

export default function Install() {
  const [abi, setAbi] = useState(0);
  const [copied, setCopied] = useState(false);

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(CMD);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      /* clipboard blocked: the text is still selectable */
    }
  };

  return (
    <section id="install" className="relative z-10 pb-10 pt-28 sm:pt-36">
      <div className="mx-auto max-w-[1240px] px-5 sm:px-8">
        <p className="eyebrow">06 — Install</p>
        <div className="mt-4 grid gap-6 lg:grid-cols-[1.1fr_0.9fr] lg:items-end">
          <h2 className="display text-[clamp(1.9rem,4.8vw,4.2rem)] leading-[1] tracking-[-0.04em]">
            Pick the file
            <br />
            <span className="italic text-muted">for your phone&rsquo;s CPU.</span>
          </h2>
          <p className="max-w-[28rem] text-[15.5px] leading-relaxed text-muted">
            Every release is signed with the same key and a higher versionCode, so a new APK installs over the old one
            and keeps your data. No uninstall, no reinstall. The current one is <strong>v0.16.0</strong>, versionCode
            187.
          </p>
        </div>

        <div className="mt-14 grid gap-10 lg:grid-cols-[1.1fr_0.9fr] lg:gap-14">
          <Reveal>
            <div
              className="overflow-hidden rounded-[16px] border border-line bg-panel"
              style={{ boxShadow: "var(--lift)" }}
            >
              <div role="radiogroup" aria-label="APK architecture" className="divide-y divide-line-soft">
                {ABIS.map((a, i) => {
                  const on = abi === i;
                  return (
                    <button
                      key={a.id}
                      type="button"
                      role="radio"
                      aria-checked={on}
                      onClick={() => setAbi(i)}
                      className="grid min-h-14 w-full grid-cols-[22px_1fr_auto] items-center gap-3 px-4 py-4 text-left transition-colors sm:gap-4 sm:px-5"
                      style={{ background: on ? "var(--raised)" : "transparent" }}
                    >
                      <span
                        className="grid size-[18px] place-items-center rounded-full"
                        style={{ boxShadow: `inset 0 0 0 1.5px ${on ? "var(--hi)" : "var(--border)"}` }}
                      >
                        <span className="size-2 rounded-full transition-transform duration-300" style={{ background: "var(--hi)", transform: on ? "scale(1)" : "scale(0)" }} />
                      </span>
                      <span>
                        <span className="block font-mono text-[14px] font-medium">{a.title}</span>
                        <span className="mt-0.5 block text-[13px] text-muted">{a.note}</span>
                      </span>
                      <span className="shrink-0 whitespace-nowrap text-[11.5px] text-muted">{a.size}</span>
                    </button>
                  );
                })}
              </div>
              <div className="flex flex-wrap items-center justify-between gap-4 border-t border-line bg-sidebar px-5 py-4">
                <span className="flex items-center gap-2.5 text-[13px] text-muted">
                  <Mark size={22} />
                  Look for <span className="font-mono text-ink">{ABIS[abi].id}</span> in the release assets.
                </span>
                <a
                  href={RELEASES}
                  target="_blank"
                  rel="noreferrer"
                  className="group inline-flex min-h-11 w-full items-center justify-center gap-2.5 rounded-[11px] bg-accent px-5 py-2.5 text-[14px] font-semibold text-accent-ink transition-transform hover:-translate-y-0.5 sm:w-auto"
                  style={{ boxShadow: "var(--lift-sm)" }}
                >
                  Open releases
                  <Arrow size={15} className="transition-transform group-hover:translate-x-0.5" />
                </a>
              </div>
            </div>
          </Reveal>

          <Reveal delay={0.1} className="min-w-0">
            <p className="eyebrow">Or build it</p>
            <div
              className="relative mt-3 min-w-0 overflow-hidden rounded-[14px] border border-line bg-sidebar"
              style={{ boxShadow: "var(--lift)" }}
            >
              <div className="flex items-center justify-between border-b border-line-soft px-4 py-2.5">
                <span className="font-mono text-[11px] text-muted">bash</span>
                <button
                  type="button"
                  onClick={copy}
                  className="flex min-h-11 items-center gap-1.5 rounded-md px-3 text-[12px] font-medium text-muted transition-colors hover:bg-raised hover:text-ink"
                >
                  {copied ? <Tick size={13} className="text-sage" /> : <Copy size={13} />}
                  {copied ? "Copied" : "Copy"}
                </button>
              </div>
              <pre className="-mx-px overflow-x-auto px-4 py-4 font-mono text-[12px] leading-[1.9] text-ink sm:text-[12.5px]">
                {CMD.split("\n").map((l) => (
                  <div key={l}>
                    <span className="select-none text-muted">$ </span>
                    {l}
                  </div>
                ))}
              </pre>
            </div>
            <p className="mt-3 text-[12.5px] leading-relaxed text-muted">
              Every push runs detekt, Android lint, unit tests, a Paparazzi render of all six screens and a debug APK
            build on GitHub Actions; the DAO tests run on a real emulator.
            </p>
          </Reveal>
        </div>

        <Reveal className="mt-24">
          <p className="eyebrow">Documentation</p>
          <ul className="mt-5 grid border-t border-line sm:grid-cols-2">
            {DOCS.map(([f, d], i) => (
              <li key={f} className={`border-b border-line-soft ${i % 2 === 0 ? "sm:pr-6" : "sm:pl-6"}`}>
                <a
                  href={`${REPO}/blob/dev/${f}`}
                  target="_blank"
                  rel="noreferrer"
                  className="group flex min-h-12 flex-wrap items-baseline justify-between gap-x-4 gap-y-0.5 py-3.5"
                >
                  <span>
                    <span className="font-mono text-[13px] font-medium transition-colors group-hover:text-hi">{f}</span>
                    <span className="ml-3 text-[13px] text-muted">{d}</span>
                  </span>
                  <Arrow size={14} className="shrink-0 -translate-x-1 text-muted opacity-0 transition-all group-hover:translate-x-0 group-hover:opacity-100" />
                </a>
              </li>
            ))}
          </ul>
        </Reveal>
      </div>

      <footer className="relative mx-auto mt-28 max-w-[1240px] px-5 pb-10 sm:px-8">
        <div className="grid gap-10 border-t border-line pt-10 md:grid-cols-[1fr_1.2fr]">
          <div>
            <div className="flex items-center gap-2.5">
              <Mark size={28} />
              <span className="display text-[24px] leading-none tracking-[-0.03em]">TiringBiring</span>
            </div>
            <p className="mt-4 max-w-[22rem] text-[13.5px] leading-relaxed text-muted">
              A personal life companion for Android. Local-first. No account. No cloud. No trackers.
            </p>
            <a
              href={REPO}
              target="_blank"
              rel="noreferrer"
              className="mt-5 inline-flex min-h-11 items-center gap-2 rounded-[10px] border border-line bg-panel px-4 text-[13px] font-semibold transition-transform hover:-translate-y-0.5"
              style={{ boxShadow: "var(--lift-sm)" }}
            >
              <GithubMark size={15} />
              mahimmazidul/TiringBiring
            </a>
          </div>
          <div className="text-[12.5px] leading-relaxed text-muted">
            <p>
              <span className="font-semibold text-ink">GPL-3.0.</span> Third-party license texts are collected in{" "}
              <a className="underline decoration-line underline-offset-4 hover:text-ink" href={`${REPO}/tree/dev/LICENSES`} target="_blank" rel="noreferrer">
                LICENSES/
              </a>
              .
            </p>
            <p className="mt-3">
              TiringBiring re-implements ideas studied from tasks/tasks (GPL-3.0), Goodtime (Apache-2.0), and the
              schema design of Monica (AGPL-3.0). Monica&rsquo;s code is not copied: AGPL-3.0 and GPL-3.0 are not
              compatible in the direction that would allow it.
            </p>
            <p className="mt-3">
              This page wears the app&rsquo;s own tokens and type, both lifted from{" "}
              <a className="underline decoration-line underline-offset-4 hover:text-ink" href={`${REPO}/blob/dev/docs/DESIGN.md`} target="_blank" rel="noreferrer">
                docs/DESIGN.md
              </a>
              ; its source is in{" "}
              <a className="underline decoration-line underline-offset-4 hover:text-ink" href={`${REPO}/tree/dev/site`} target="_blank" rel="noreferrer">
                site/
              </a>
              .
            </p>
          </div>
        </div>
      </footer>
    </section>
  );
}

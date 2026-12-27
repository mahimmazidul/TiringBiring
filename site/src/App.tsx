import Contours from "./components/Contours";
import DepthGauge from "./components/DepthGauge";
import Nav from "./components/Nav";
import Bedrock from "./sections/Bedrock";
import Breath from "./sections/Breath";
import Hero from "./sections/Hero";
import Install from "./sections/Install";
import Layers from "./sections/Layers";
import Rooms from "./sections/Rooms";
import Status from "./sections/Status";

export default function App() {
  return (
    <div className="relative min-h-screen overflow-x-clip">
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:fixed focus:left-3 focus:top-3 focus:z-[60] focus:rounded-[10px] focus:border focus:border-line focus:bg-panel focus:px-4 focus:py-2.5 focus:text-[14px] focus:font-semibold focus:text-ink"
        style={{ boxShadow: "var(--lift-sm)" }}
      >
        Skip to the content
      </a>
      <Contours />
      <Nav />
      <DepthGauge />
      <main id="main" className="relative z-10">
        <Hero />
        <Layers />
        <Rooms />
        <Breath />
        <Bedrock />
        <Status />
        <Install />
      </main>
    </div>
  );
}

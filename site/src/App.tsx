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
      <Contours />
      <Nav />
      <DepthGauge />
      <main className="relative z-10">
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

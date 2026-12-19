import { Link } from 'react-router-dom';

export function AboutPage() {
  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 py-16">
      <p className="text-xs font-medium text-[#4E5A52]">About AgriSync</p>
      <h1 className="mt-3 font-display text-4xl font-semibold tracking-tight text-[#1A211D]">
        Built for accountable rural mechanization and shared logistics.
      </h1>
      <p className="mt-6 text-base leading-relaxed text-[#4E5A52]">
        Small and medium landholders frequently face high mobilization charges when hiring tractors or harvesters individually, and half-empty trips when hauling grain to regulated agricultural markets. AgriSync resolves both bottlenecks with deterministic scheduling and fair cost sharing.
      </p>

      <div className="mt-12 space-y-8 border-t border-[#DDD9CC] pt-10">
        <section>
          <h2 className="font-display text-2xl font-semibold text-[#1A211D]">01. Real road distance only</h2>
          <p className="mt-2 text-sm leading-relaxed text-[#4E5A52]">
            All distance and travel-time calculations run on the backend via OpenRouteService and are cached in MySQL. Disconnected villages are never assumed reachable, and straight-line distance is never substituted for road travel.
          </p>
        </section>

        <section>
          <h2 className="font-display text-2xl font-semibold text-[#1A211D]">02. Earliest Deadline First scheduling</h2>
          <p className="mt-2 text-sm leading-relaxed text-[#4E5A52]">
            Cooperative machinery proposals sort farmer requests by deadline date first, assign non-overlapping working intervals based on acreage divided by hourly capacity, and distribute mobilization costs proportionally.
          </p>
        </section>

        <section>
          <h2 className="font-display text-2xl font-semibold text-[#1A211D]">03. First Fit Decreasing cargo packing</h2>
          <p className="mt-2 text-sm leading-relaxed text-[#4E5A52]">
            Open transport requests sharing a market yard and pickup window are sorted by weight descending and packed onto verified vehicles without exceeding payload capacity. Each farmer&apos;s cost share equals vehicle charge multiplied by weight share divided by total cargo weight.
          </p>
        </section>
      </div>

      <div className="mt-12">
        <Link
          to="/register"
          className="inline-flex items-center px-5 py-2.5 text-sm font-medium rounded bg-[#143D2B] text-white hover:bg-[#1D533B]"
        >
          Join AgriSync
        </Link>
      </div>
    </div>
  );
}

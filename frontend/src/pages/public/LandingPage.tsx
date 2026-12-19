import { Link } from 'react-router-dom';
import { ArrowRight, Tractor, Truck, Users } from 'lucide-react';

const HERO_IMG = '/src/assets/images/hero_farmland_harvest_1797664403641.jpg';
const HARVESTER_IMG = '/src/assets/images/machinery_combine_harvester_1797664403294.jpg';
const TRUCK_IMG = '/src/assets/images/transport_grain_truck_1797664404448.jpg';
const FARMERS_IMG = '/src/assets/images/cooperative_farmers_field_1797664404255.jpg';

export function LandingPage() {
  return (
    <div>
      {/* Hero Section */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 pt-12 pb-16 lg:pt-16 lg:pb-20">
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 items-stretch">
          <div className="lg:col-span-6 flex flex-col justify-center">
            <p className="text-xs font-medium text-[#4E5A52]">
              Andhra Pradesh · Cooperative Agriculture Platform
            </p>
            <h1 className="mt-4 font-display text-[clamp(2.25rem,4vw,3.75rem)] leading-[1.08] font-semibold tracking-tight text-[#1A211D] text-balance">
              Share farm machinery and harvest transport without paying twice.
            </h1>
            <p className="mt-5 text-base leading-relaxed text-[#4E5A52] max-w-xl">
              AgriSync connects nearby farmers, verified machinery owners, and transport operators using real road connectivity, Earliest Deadline First field scheduling, and proportional cargo sharing.
            </p>
            <div className="mt-8 flex flex-wrap items-center gap-4">
              <Link
                to="/register"
                className="inline-flex items-center gap-2 px-6 py-3 text-sm font-medium rounded bg-[#143D2B] text-white hover:bg-[#1D533B] transition-colors whitespace-nowrap"
              >
                Create Account
                <ArrowRight className="w-4 h-4" />
              </Link>
              <Link
                to="/login"
                className="inline-flex items-center gap-2 px-6 py-3 text-sm font-medium rounded border border-[#DDD9CC] bg-white text-[#1A211D] hover:bg-[#EFECE3] transition-colors whitespace-nowrap"
              >
                Sign in to Workspace
              </Link>
            </div>
          </div>

          <div className="lg:col-span-6 relative rounded-lg overflow-hidden border border-[#DDD9CC] bg-[#EFECE3] min-h-[300px]">
            <img
              src={HERO_IMG}
              alt="Green paddy fields in Andhra Pradesh with tractor working along field rows at morning light"
              className="w-full h-full object-cover"
              referrerPolicy="no-referrer"
            />
          </div>
        </div>

        {/* Regional Scope Strip */}
        <div className="mt-12 pt-8 border-t border-[#DDD9CC] grid grid-cols-1 sm:grid-cols-3 gap-6">
          <div>
            <p className="text-xs text-[#4E5A52]">Seeded Districts</p>
            <p className="mt-1 text-sm font-medium text-[#1A211D]">
              Palnadu · Guntur · Kakinada · Konaseema · East Godavari
            </p>
          </div>
          <div>
            <p className="text-xs text-[#4E5A52]">Routing Engine</p>
            <p className="mt-1 text-sm font-medium text-[#1A211D]">
              OpenRouteService road distance within a 30 km sharing radius
            </p>
          </div>
          <div>
            <p className="text-xs text-[#4E5A52]">Booking Safeguards</p>
            <p className="mt-1 text-sm font-medium text-[#1A211D]">
              Server-side approvals, transactional locking, and audit history
            </p>
          </div>
        </div>
      </section>

      {/* Capabilities Asymmetric Grid */}
      <section id="machinery" className="max-w-7xl mx-auto px-4 sm:px-6 py-16 border-t border-[#DDD9CC]">
        <div className="max-w-2xl mb-12">
          <h2 className="font-display text-3xl font-semibold tracking-tight text-[#1A211D]">
            How AgriSync coordinates every season
          </h2>
          <p className="mt-3 text-sm leading-relaxed text-[#4E5A52]">
            Every schedule, route, and cost split is calculated on the backend with exact decimal precision. No estimates from straight-line coordinates and no double-booked equipment.
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <article className="bg-white border border-[#DDD9CC] rounded-lg overflow-hidden flex flex-col">
            <div className="aspect-[4/3] bg-[#EFECE3] overflow-hidden">
              <img
                src={HARVESTER_IMG}
                alt="Combine harvester beside sunlit rice paddy field"
                className="w-full h-full object-cover"
                referrerPolicy="no-referrer"
              />
            </div>
            <div className="p-6 flex-1 flex flex-col">
              <div className="flex items-center gap-2 text-xs text-[#4E5A52]">
                <span>01. Verified Machinery</span>
                <span aria-hidden="true">·</span>
                <span>EDF Scheduling</span>
              </div>
              <h3 className="mt-2 font-display text-xl font-semibold text-[#1A211D]">
                Cooperative Equipment Allocation
              </h3>
              <p className="mt-2 text-sm text-[#4E5A52] leading-relaxed flex-1">
                Match tractors, harvesters, rotavators, seed drills, sprayers, and threshers by crop compatibility, capacity, road access, and availability dates. Orders requests by Earliest Deadline First so farms finish on time.
              </p>
            </div>
          </article>

          <article id="transport" className="bg-white border border-[#DDD9CC] rounded-lg overflow-hidden flex flex-col">
            <div className="aspect-[4/3] bg-[#EFECE3] overflow-hidden">
              <img
                src={TRUCK_IMG}
                alt="Bagged grain cargo prepared beside a rural transport truck"
                className="w-full h-full object-cover"
                referrerPolicy="no-referrer"
              />
            </div>
            <div className="p-6 flex-1 flex flex-col">
              <div className="flex items-center gap-2 text-xs text-[#4E5A52]">
                <span>02. Harvest Transport</span>
                <span aria-hidden="true">·</span>
                <span>FFD Bin Packing</span>
              </div>
              <h3 className="mt-2 font-display text-xl font-semibold text-[#1A211D]">
                Shared Market Yard Trips
              </h3>
              <p className="mt-2 text-sm text-[#4E5A52] leading-relaxed flex-1">
                Group produce headed to the same agricultural market onto verified trucks using First Fit Decreasing packing. Cargo never exceeds payload limits, and each farmer pays strictly by weight share.
              </p>
            </div>
          </article>

          <article className="bg-white border border-[#DDD9CC] rounded-lg overflow-hidden flex flex-col">
            <div className="aspect-[4/3] bg-[#EFECE3] overflow-hidden">
              <img
                src={FARMERS_IMG}
                alt="Farmers inspecting green paddy crops together along a sunlit farm road"
                className="w-full h-full object-cover"
                referrerPolicy="no-referrer"
              />
            </div>
            <div className="p-6 flex-1 flex flex-col">
              <div className="flex items-center gap-2 text-xs text-[#4E5A52]">
                <span>03. Multi-Party Trust</span>
                <span aria-hidden="true">·</span>
                <span>Full Audit Trail</span>
              </div>
              <h3 className="mt-2 font-display text-xl font-semibold text-[#1A211D]">
                Approvals Before Dispatch
              </h3>
              <p className="mt-2 text-sm text-[#4E5A52] leading-relaxed flex-1">
                Every participating farmer and the machinery or vehicle owner submits an independent approval. Bookings confirm only once all approvals arrive, protected by database-level pessimistic locking.
              </p>
            </div>
          </article>
        </div>
      </section>

      {/* Role Cards */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 py-16 border-t border-[#DDD9CC]">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="bg-[#EFECE3] border border-[#DDD9CC] rounded-lg p-6">
            <Users className="w-5 h-5 text-[#143D2B]" />
            <h3 className="mt-4 font-display text-lg font-semibold text-[#1A211D]">For Farmers</h3>
            <p className="mt-2 text-sm text-[#4E5A52] leading-relaxed">
              Manage multiple farms, discover verified equipment, connect with nearby growers within 30 km by road, and track real savings on every cooperative booking.
            </p>
          </div>
          <div className="bg-[#EFECE3] border border-[#DDD9CC] rounded-lg p-6">
            <Tractor className="w-5 h-5 text-[#143D2B]" />
            <h3 className="mt-4 font-display text-lg font-semibold text-[#1A211D]">For Machinery Owners</h3>
            <p className="mt-2 text-sm text-[#4E5A52] leading-relaxed">
              List equipment with crop compatibility and mobilization charges, control open availability windows, approve bookings, and monitor completed earnings and reviews.
            </p>
          </div>
          <div className="bg-[#EFECE3] border border-[#DDD9CC] rounded-lg p-6">
            <Truck className="w-5 h-5 text-[#143D2B]" />
            <h3 className="mt-4 font-display text-lg font-semibold text-[#1A211D]">For Vehicle Owners</h3>
            <p className="mt-2 text-sm text-[#4E5A52] leading-relaxed">
              Register payload capacities and per-trip charges, inspect market-bound transport requests, execute sequenced multi-farm pickups, and track trip earnings.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
}

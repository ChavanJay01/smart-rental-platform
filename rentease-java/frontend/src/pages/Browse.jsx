import React, { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { searchProperties, BACKEND_ORIGIN } from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState } from "../components/ui.jsx";

const SORT_OPTIONS = [
  { value: "newest", label: "Newest" },
  { value: "rent_low", label: "Rent: Low to High" },
  { value: "rent_high", label: "Rent: High to Low" },
];

export default function Browse() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");
  const [page, setPage] = useState(0);

  const [keyword, setKeyword] = useState(searchParams.get("keyword") || "");
  const [city, setCity] = useState(searchParams.get("city") || "");
  const [minRent, setMinRent] = useState("");
  const [maxRent, setMaxRent] = useState("");
  const [bedrooms, setBedrooms] = useState("");
  const [sortBy, setSortBy] = useState("newest");

  const runSearch = (targetPage = 0) => {
    setStatus("loading");
    const params = {
      keyword: keyword || undefined, city: city || undefined,
      minRent: minRent || undefined, maxRent: maxRent || undefined,
      bedrooms: bedrooms || undefined, sortBy, page: targetPage, size: 9,
    };
    searchProperties(params)
      .then((data) => { setResult(data); setPage(targetPage); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(() => { runSearch(0); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  return (
    <div className="mx-auto max-w-7xl px-6 py-10">
      <h1 className="font-display text-3xl font-800 text-secondary">Find your next home</h1>
      <p className="mt-1 text-slate-500">Search verified properties from real owners and managers.</p>

      <form onSubmit={(e) => { e.preventDefault(); runSearch(0); }} className="card mt-6 grid gap-4 p-5 md:grid-cols-6">
        <input className="input-field md:col-span-2" placeholder="Search by name or address" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
        <input className="input-field" placeholder="City" value={city} onChange={(e) => setCity(e.target.value)} />
        <input className="input-field" type="number" placeholder="Min rent ₹" value={minRent} onChange={(e) => setMinRent(e.target.value)} />
        <input className="input-field" type="number" placeholder="Max rent ₹" value={maxRent} onChange={(e) => setMaxRent(e.target.value)} />
        <select className="input-field" value={bedrooms} onChange={(e) => setBedrooms(e.target.value)}>
          <option value="">Any bedrooms</option>
          {[1, 2, 3, 4, 5].map((n) => <option key={n} value={n}>{n} BHK</option>)}
        </select>
        <div className="flex gap-2 md:col-span-6">
          <select className="input-field max-w-xs" value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
            {SORT_OPTIONS.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
          </select>
          <button type="submit" className="btn-primary">Search</button>
        </div>
      </form>

      <div className="mt-8">
        {status === "loading" && <LoadingSpinner label="Finding properties…" />}
        {status === "error" && <ErrorState message="Couldn't load properties." onRetry={() => runSearch(page)} />}
        {status === "ready" && result.content.length === 0 && (
          <EmptyState title="No properties found" description="Try adjusting your search or filters." />
        )}
        {status === "ready" && result.content.length > 0 && (
          <>
            <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {result.content.map((p) => {
                const primary = p.images?.find((img) => img.primary) || p.images?.[0];
                return (
                  <Link key={p.id} to={`/properties/view/${p.id}`} className="card overflow-hidden transition hover:-translate-y-1 hover:shadow-lg">
                    <div className="h-44 bg-slate-100">
                      {primary ? (
                        <img src={`${BACKEND_ORIGIN}${primary.url}`} alt={p.name} className="h-full w-full object-cover" />
                      ) : (
                        <div className="grid h-full place-items-center text-4xl text-slate-300">🏠</div>
                      )}
                    </div>
                    <div className="p-5">
                      <div className="flex items-start justify-between gap-2">
                        <h3 className="font-display font-700 text-secondary">{p.name}</h3>
                        <span className={`rounded-full px-2.5 py-0.5 text-[11px] font-bold ${p.available ? "bg-emerald-100 text-emerald-700" : "bg-slate-100 text-slate-500"}`}>
                          {p.available ? "Available" : "Occupied"}
                        </span>
                      </div>
                      <div className="mt-1 text-sm text-slate-500">{p.city}, {p.state}</div>
                      <div className="mt-2 flex gap-3 text-xs text-slate-400">
                        <span>{p.bedrooms} BHK</span><span>{p.bathrooms} Bath</span>{p.area && <span>{p.area} sqft</span>}
                      </div>
                      <div className="mt-3 font-display text-lg font-800 text-primary">₹{p.monthlyRent}/mo</div>
                    </div>
                  </Link>
                );
              })}
            </div>
            {result.totalPages > 1 && (
              <div className="mt-8 flex items-center justify-center gap-3">
                <button disabled={page === 0} onClick={() => runSearch(page - 1)} className="btn-secondary !px-4 !py-2 text-sm disabled:opacity-40">← Previous</button>
                <span className="text-sm text-slate-500">Page {page + 1} of {result.totalPages}</span>
                <button disabled={result.last} onClick={() => runSearch(page + 1)} className="btn-secondary !px-4 !py-2 text-sm disabled:opacity-40">Next →</button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}

import React from "react";
import { Link } from "react-router-dom";

export default function Landing() {
  return (
    <div>
      <section className="relative overflow-hidden bg-gradient-to-b from-primary/5 via-transparent to-transparent">
        <div className="blob float-blob h-72 w-72 bg-primary" style={{ top: "-40px", left: "-60px" }} />
        <div className="blob float-blob h-64 w-64 bg-cyanGlow" style={{ top: "60px", right: "-40px", animationDelay: "1.5s" }} />
        <div className="blob float-blob h-56 w-56 bg-accentGreen" style={{ bottom: "-60px", left: "35%", animationDelay: "3s" }} />
        <div className="relative z-10 mx-auto max-w-7xl px-6 py-24 text-center">
          <span className="mb-4 inline-flex items-center gap-2 rounded-full bg-primary/10 px-4 py-1.5 text-xs font-semibold text-primary">
            Rental management, done right
          </span>
          <h1 className="font-display text-4xl font-800 text-secondary md:text-5xl">
            Find, lease, and manage rental properties — all in one place
          </h1>
          <p className="mx-auto mt-5 max-w-xl text-lg text-slate-500">
            RentEase connects tenants, owners, and property managers with a single professional
            platform for applications, leases, billing, and maintenance.
          </p>
          <div className="mt-8 flex flex-wrap justify-center gap-4">
            <Link to="/browse" className="btn-primary">Find a Home</Link>
            <Link to="/register" className="btn-secondary">Create an account</Link>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-6 py-16">
        <div className="grid gap-6 sm:grid-cols-3">
          {[
            ["🏠", "Verified listings", "Every property is managed by a real owner or manager, with real photos."],
            ["📄", "Digital leases", "Apply, get approved, and sign — with lease documents generated automatically."],
            ["💳", "Simple billing", "Rent, utilities, and maintenance charges — all tracked and payable in one place."],
          ].map(([icon, title, text]) => (
            <div key={title} className="card p-6">
              <div className="text-2xl">{icon}</div>
              <h3 className="mt-3 font-display font-700 text-secondary">{title}</h3>
              <p className="mt-2 text-sm text-slate-500">{text}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

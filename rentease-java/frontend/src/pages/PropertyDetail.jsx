import React, { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { getPropertyById, applyForProperty, extractErrorMessage, BACKEND_ORIGIN } from "../api/index.js";
import { LoadingSpinner, ErrorState, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function PropertyDetail() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const showToast = useToast();

  const [property, setProperty] = useState(null);
  const [status, setStatus] = useState("loading");
  const [activeImage, setActiveImage] = useState(0);
  const [lightboxOpen, setLightboxOpen] = useState(false);
  const [applying, setApplying] = useState(false);
  const [moveInDate, setMoveInDate] = useState("");
  const [notes, setNotes] = useState("");
  const [error, setError] = useState("");

  const load = () => {
    setStatus("loading");
    getPropertyById(id)
      .then((data) => { setProperty(data); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(load, [id]);

  if (status === "loading") return <LoadingSpinner label="Loading property…" />;
  if (status === "error" || !property) return <ErrorState message="This property could not be found." onRetry={load} />;

  const images = property.images?.length ? [...property.images].sort((a, b) => a.sortOrder - b.sortOrder) : [];
  const amenityList = property.amenities ? property.amenities.split(",").map((a) => a.trim()).filter(Boolean) : [];

  const handleApply = async (e) => {
    e.preventDefault();
    if (!user) {
      navigate("/login", { state: { from: `/properties/view/${id}` } });
      return;
    }
    setApplying(true);
    setError("");
    try {
      await applyForProperty({ propertyId: property.id, moveInDate, notes });
      showToast("Application submitted! Track its status under My Applications.");
      navigate("/applications");
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setApplying(false);
    }
  };

  return (
    <div className="mx-auto max-w-5xl px-6 py-10">
      {/* Gallery */}
      <div>
        <div className="relative h-96 overflow-hidden rounded-2xl bg-slate-100">
          {images.length > 0 ? (
            <img
              src={`${BACKEND_ORIGIN}${images[activeImage]?.url}`}
              alt={property.name}
              className="h-full w-full cursor-zoom-in object-cover"
              onClick={() => setLightboxOpen(true)}
            />
          ) : (
            <div className="grid h-full place-items-center text-6xl text-slate-300">🏠</div>
          )}
          {images.length > 1 && (
            <>
              <button
                onClick={() => setActiveImage((i) => (i - 1 + images.length) % images.length)}
                className="absolute left-3 top-1/2 grid h-9 w-9 -translate-y-1/2 place-items-center rounded-full bg-white/80 text-lg shadow hover:bg-white"
              >‹</button>
              <button
                onClick={() => setActiveImage((i) => (i + 1) % images.length)}
                className="absolute right-3 top-1/2 grid h-9 w-9 -translate-y-1/2 place-items-center rounded-full bg-white/80 text-lg shadow hover:bg-white"
              >›</button>
              <span className="absolute bottom-3 right-3 rounded-full bg-black/50 px-3 py-1 text-xs font-semibold text-white">
                {activeImage + 1} / {images.length}
              </span>
            </>
          )}
        </div>
        {images.length > 1 && (
          <div className="mt-3 flex gap-2 overflow-x-auto">
            {images.map((img, i) => (
              <button
                key={img.id}
                onClick={() => setActiveImage(i)}
                className={`h-16 w-24 shrink-0 overflow-hidden rounded-lg border-2 ${i === activeImage ? "border-primary" : "border-transparent"}`}
              >
                <img src={`${BACKEND_ORIGIN}${img.url}`} alt="" className="h-full w-full object-cover" />
              </button>
            ))}
          </div>
        )}
      </div>

      {lightboxOpen && images.length > 0 && (
        <div className="fixed inset-0 z-[999] flex items-center justify-center bg-black/90 p-6" onClick={() => setLightboxOpen(false)}>
          <img src={`${BACKEND_ORIGIN}${images[activeImage]?.url}`} alt="" className="max-h-[85vh] max-w-full object-contain" />
          <button className="absolute right-6 top-6 text-3xl text-white" onClick={() => setLightboxOpen(false)}>✕</button>
        </div>
      )}

      {/* Info */}
      <div className="mt-8 grid gap-8 md:grid-cols-3">
        <div className="md:col-span-2">
          <div className="flex items-start justify-between gap-3">
            <div>
              <h1 className="font-display text-2xl font-800 text-secondary">{property.name}</h1>
              <p className="text-sm text-slate-500">{property.address}, {property.city}, {property.state} {property.pincode}</p>
            </div>
            <span className={`shrink-0 rounded-full px-3 py-1 text-xs font-bold ${property.available ? "bg-emerald-100 text-emerald-700" : "bg-slate-100 text-slate-500"}`}>
              {property.available ? "Available" : "Occupied"}
            </span>
          </div>

          <div className="mt-4 flex flex-wrap gap-3 text-sm text-slate-600">
            <span className="rounded-full bg-slate-100 px-3 py-1">{property.propertyType}</span>
            <span className="rounded-full bg-slate-100 px-3 py-1">{property.bedrooms} Bedrooms</span>
            <span className="rounded-full bg-slate-100 px-3 py-1">{property.bathrooms} Bathrooms</span>
            {property.area && <span className="rounded-full bg-slate-100 px-3 py-1">{property.area} sqft</span>}
            {property.furnishing && <span className="rounded-full bg-slate-100 px-3 py-1">{property.furnishing}</span>}
            {property.parking && <span className="rounded-full bg-slate-100 px-3 py-1">🅿️ Parking</span>}
          </div>

          <h2 className="mt-6 font-display font-700 text-secondary">Description</h2>
          <p className="mt-2 text-sm text-slate-600">{property.description || "No description provided."}</p>

          {amenityList.length > 0 && (
            <>
              <h2 className="mt-6 font-display font-700 text-secondary">Amenities</h2>
              <div className="mt-2 flex flex-wrap gap-2">
                {amenityList.map((a) => <span key={a} className="rounded-full bg-primary/10 px-3 py-1 text-xs font-semibold text-primary">{a}</span>)}
              </div>
            </>
          )}

          <h2 className="mt-6 font-display font-700 text-secondary">Managed by</h2>
          <p className="mt-2 text-sm text-slate-600">
            Owner: {property.ownerName || "—"} {property.managerName && `· Manager: ${property.managerName}`}
          </p>
        </div>

        {/* Apply card */}
        <div className="card h-fit p-6">
          <div className="text-sm text-slate-500">Monthly rent</div>
          <div className="font-display text-3xl font-800 text-secondary">₹{property.monthlyRent}</div>
          <div className="mt-2 text-sm text-slate-500">Security deposit: ₹{property.securityDeposit}</div>

          {property.available ? (
            user?.role === "TENANT" || !user ? (
              <form onSubmit={handleApply} className="mt-5 space-y-3">
                {error && <div className="rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
                <div>
                  <label className="mb-1 block text-xs font-semibold text-slate-600">Move-in date</label>
                  <input type="date" required min={new Date().toISOString().split("T")[0]} className="input-field" value={moveInDate} onChange={(e) => setMoveInDate(e.target.value)} />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-semibold text-slate-600">Notes (optional)</label>
                  <textarea className="input-field" rows={2} value={notes} onChange={(e) => setNotes(e.target.value)} />
                </div>
                <button type="submit" disabled={applying} className="btn-primary w-full disabled:opacity-50">
                  {applying ? "Submitting…" : "Apply / Book This Property"}
                </button>
              </form>
            ) : (
              <p className="mt-5 text-xs text-slate-400">Only tenant accounts can apply for a property.</p>
            )
          ) : (
            <p className="mt-5 rounded-xl bg-slate-50 px-3 py-3 text-sm font-semibold text-slate-500">This property is currently occupied.</p>
          )}
        </div>
      </div>
    </div>
  );
}

import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  searchProperties, createProperty, updateProperty, deleteProperty, setPropertyAvailability,
  uploadPropertyImages, deletePropertyImage, setPrimaryImage, reorderImages,
  extractErrorMessage, BACKEND_ORIGIN,
} from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

const PROPERTY_TYPES = ["APARTMENT", "VILLA", "HOUSE", "PG", "STUDIO", "COMMERCIAL", "OTHER"];

const EMPTY_FORM = {
  name: "", description: "", propertyType: "APARTMENT", address: "", city: "", state: "",
  pincode: "", monthlyRent: "", securityDeposit: "", bedrooms: "", bathrooms: "", area: "",
  amenities: "", furnishing: "", parking: false,
};

export default function Properties() {
  const { user } = useAuth();
  const showToast = useToast();
  const [properties, setProperties] = useState([]);
  const [status, setStatus] = useState("loading");
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState(null);
  const [managingImages, setManagingImages] = useState(null);

  const load = () => {
    setStatus("loading");
    const scopeParam = user.role === "PROPERTY_OWNER" ? { ownerId: user.id }
      : user.role === "PROPERTY_MANAGER" ? { managerId: user.id } : {};
    searchProperties({ ...scopeParam, size: 100, sortBy: "newest" })
      .then((data) => { setProperties(data.content || []); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(load, [user.id]); // eslint-disable-line react-hooks/exhaustive-deps

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this property permanently?")) return;
    try {
      await deleteProperty(id);
      showToast("Property deleted");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  const handleToggleAvailability = async (p) => {
    try {
      await setPropertyAvailability(p.id, !p.available);
      showToast(p.available ? "Marked as occupied" : "Marked as available");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-800 text-secondary">
            {user.role === "PROPERTY_OWNER" ? "My Properties" : "Properties"}
          </h1>
          <p className="mt-1 text-slate-500">Manage listings, images, and availability.</p>
        </div>
        <button onClick={() => { setEditing(null); setShowForm(true); }} className="btn-primary !px-4 !py-2.5 text-sm">
          + Add Property
        </button>
      </div>

      <div className="mt-6">
        {status === "loading" && <LoadingSpinner label="Loading properties…" />}
        {status === "error" && <ErrorState message="Couldn't load properties." onRetry={load} />}
        {status === "ready" && properties.length === 0 && (
          <EmptyState title="No properties yet" description="Add your first property to get started." />
        )}
        {status === "ready" && properties.length > 0 && (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {properties.map((p) => {
              const primary = p.images?.find((img) => img.primary) || p.images?.[0];
              return (
                <div key={p.id} className="card overflow-hidden">
                  <div className="h-40 bg-slate-100">
                    {primary ? (
                      <img src={`${BACKEND_ORIGIN}${primary.url}`} alt={p.name} className="h-full w-full object-cover" />
                    ) : (
                      <div className="grid h-full place-items-center text-3xl text-slate-300">🏠</div>
                    )}
                  </div>
                  <div className="p-5">
                    <div className="flex items-start justify-between gap-2">
                      <h3 className="font-display font-700 text-secondary">{p.name}</h3>
                      <span className={`shrink-0 rounded-full px-2.5 py-0.5 text-[11px] font-bold ${p.available ? "bg-emerald-100 text-emerald-700" : "bg-slate-100 text-slate-500"}`}>
                        {p.available ? "Available" : "Occupied"}
                      </span>
                    </div>
                    <div className="mt-1 text-xs text-slate-500">{p.city}, {p.state}</div>
                    <div className="mt-2 font-display font-700 text-primary">₹{p.monthlyRent}/mo</div>
                    <div className="mt-1 text-xs text-slate-400">{p.images?.length || 0} image(s)</div>
                    <div className="mt-4 flex flex-wrap gap-2">
                      <Link to={`/properties/view/${p.id}`} className="btn-secondary !px-3 !py-1.5 text-xs">View</Link>
                      <button onClick={() => setManagingImages(p)} className="btn-secondary !px-3 !py-1.5 text-xs">Images</button>
                      <button onClick={() => { setEditing(p); setShowForm(true); }} className="btn-secondary !px-3 !py-1.5 text-xs">Edit</button>
                      <button onClick={() => handleToggleAvailability(p)} className="rounded-full bg-amber-50 px-3 py-1.5 text-xs font-semibold text-amber-600 hover:bg-amber-100">
                        {p.available ? "Mark Occupied" : "Mark Available"}
                      </button>
                      {user.role !== "PROPERTY_MANAGER" && (
                        <button onClick={() => handleDelete(p.id)} className="rounded-full bg-rose-50 px-3 py-1.5 text-xs font-semibold text-rose-600 hover:bg-rose-100">Delete</button>
                      )}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {showForm && (
        <PropertyFormModal
          property={editing}
          onClose={() => setShowForm(false)}
          onSaved={() => { setShowForm(false); showToast(editing ? "Property updated" : "Property created"); load(); }}
        />
      )}

      {managingImages && (
        <ImageManagerModal
          property={managingImages}
          onClose={() => setManagingImages(null)}
          onChanged={(updatedImages) => {
            setManagingImages((prev) => prev && { ...prev, images: updatedImages });
            load();
          }}
        />
      )}
    </div>
  );
}

function PropertyFormModal({ property, onClose, onSaved }) {
  const [form, setForm] = useState(property ? {
    name: property.name, description: property.description || "", propertyType: property.propertyType,
    address: property.address, city: property.city, state: property.state, pincode: property.pincode || "",
    monthlyRent: property.monthlyRent, securityDeposit: property.securityDeposit,
    bedrooms: property.bedrooms || "", bathrooms: property.bathrooms || "", area: property.area || "",
    amenities: property.amenities || "", furnishing: property.furnishing || "", parking: property.parking,
  } : EMPTY_FORM);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      const payload = {
        ...form,
        monthlyRent: Number(form.monthlyRent),
        securityDeposit: Number(form.securityDeposit),
        bedrooms: form.bedrooms ? Number(form.bedrooms) : null,
        bathrooms: form.bathrooms ? Number(form.bathrooms) : null,
        area: form.area ? Number(form.area) : null,
      };
      if (property) await updateProperty(property.id, payload);
      else await createProperty(payload);
      onSaved();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-6">
      <form onSubmit={submit} className="max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-2xl bg-white p-6 shadow-xl">
        <h3 className="font-display font-700 text-secondary">{property ? "Edit property" : "Add a property"}</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        <div className="mt-4 grid gap-3 sm:grid-cols-2">
          <input required className="input-field sm:col-span-2" placeholder="Property name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          <textarea className="input-field sm:col-span-2" rows={2} placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <select className="input-field" value={form.propertyType} onChange={(e) => setForm({ ...form, propertyType: e.target.value })}>
            {PROPERTY_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
          </select>
          <input className="input-field" placeholder="Pincode" value={form.pincode} onChange={(e) => setForm({ ...form, pincode: e.target.value })} />
          <input required className="input-field sm:col-span-2" placeholder="Address" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
          <input required className="input-field" placeholder="City" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
          <input required className="input-field" placeholder="State" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} />
          <input required type="number" min="1" className="input-field" placeholder="Monthly rent (₹)" value={form.monthlyRent} onChange={(e) => setForm({ ...form, monthlyRent: e.target.value })} />
          <input required type="number" min="0" className="input-field" placeholder="Security deposit (₹)" value={form.securityDeposit} onChange={(e) => setForm({ ...form, securityDeposit: e.target.value })} />
          <input type="number" min="0" className="input-field" placeholder="Bedrooms" value={form.bedrooms} onChange={(e) => setForm({ ...form, bedrooms: e.target.value })} />
          <input type="number" min="0" className="input-field" placeholder="Bathrooms" value={form.bathrooms} onChange={(e) => setForm({ ...form, bathrooms: e.target.value })} />
          <input type="number" min="0" className="input-field" placeholder="Area (sqft)" value={form.area} onChange={(e) => setForm({ ...form, area: e.target.value })} />
          <input className="input-field" placeholder="Furnishing (e.g. Semi-furnished)" value={form.furnishing} onChange={(e) => setForm({ ...form, furnishing: e.target.value })} />
          <input className="input-field sm:col-span-2" placeholder="Amenities (comma-separated)" value={form.amenities} onChange={(e) => setForm({ ...form, amenities: e.target.value })} />
          <label className="flex items-center gap-2 text-sm font-semibold text-slate-600 sm:col-span-2">
            <input type="checkbox" checked={form.parking} onChange={(e) => setForm({ ...form, parking: e.target.checked })} />
            Parking available
          </label>
        </div>
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Saving…" : "Save property"}</button>
        </div>
      </form>
    </div>
  );
}

function ImageManagerModal({ property, onClose, onChanged }) {
  const showToast = useToast();
  const [images, setImages] = useState(property.images || []);
  const [selectedFiles, setSelectedFiles] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  const sortedImages = [...images].sort((a, b) => a.sortOrder - b.sortOrder);

  const handleFileSelect = (e) => {
    setSelectedFiles(Array.from(e.target.files || []));
  };

  const removeSelected = (index) => {
    setSelectedFiles((prev) => prev.filter((_, i) => i !== index));
  };

  const handleUpload = async () => {
    if (selectedFiles.length === 0) return;
    setUploading(true);
    setError("");
    try {
      const formData = new FormData();
      selectedFiles.forEach((f) => formData.append("images", f));
      const uploaded = await uploadPropertyImages(property.id, formData);
      const next = [...images, ...uploaded];
      setImages(next);
      onChanged(next);
      setSelectedFiles([]);
      showToast(`${uploaded.length} image(s) uploaded`);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setUploading(false);
    }
  };

  const handleDeleteImage = async (imageId) => {
    try {
      await deletePropertyImage(property.id, imageId);
      const next = images.filter((img) => img.id !== imageId);
      setImages(next);
      onChanged(next);
      showToast("Image removed");
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  const handleSetPrimary = async (imageId) => {
    try {
      await setPrimaryImage(property.id, imageId);
      const next = images.map((img) => ({ ...img, primary: img.id === imageId }));
      setImages(next);
      onChanged(next);
      showToast("Primary image updated");
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  const moveImage = async (index, direction) => {
    const targetIndex = index + direction;
    if (targetIndex < 0 || targetIndex >= sortedImages.length) return;
    const reordered = [...sortedImages];
    [reordered[index], reordered[targetIndex]] = [reordered[targetIndex], reordered[index]];
    const orderedIds = reordered.map((img) => img.id);
    try {
      await reorderImages(property.id, orderedIds);
      const next = reordered.map((img, i) => ({ ...img, sortOrder: i }));
      setImages(next);
      onChanged(next);
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-6">
      <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-2xl bg-white p-6 shadow-xl">
        <div className="flex items-center justify-between">
          <h3 className="font-display font-700 text-secondary">Manage images — {property.name}</h3>
          <button onClick={onClose} className="text-xl text-slate-400 hover:text-slate-600">✕</button>
        </div>

        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}

        <div className="mt-4">
          <label className="mb-2 block text-sm font-semibold text-slate-600">Upload new images (JPG/PNG/WebP, up to 5MB each)</label>
          <input type="file" multiple accept="image/png,image/jpeg,image/webp" onChange={handleFileSelect} className="text-sm" />
          {selectedFiles.length > 0 && (
            <div className="mt-3 flex flex-wrap gap-2">
              {selectedFiles.map((f, i) => (
                <div key={i} className="flex items-center gap-2 rounded-lg bg-slate-100 px-3 py-1.5 text-xs">
                  <span>{f.name}</span>
                  <button onClick={() => removeSelected(i)} className="font-bold text-rose-500">✕</button>
                </div>
              ))}
            </div>
          )}
          <button onClick={handleUpload} disabled={uploading || selectedFiles.length === 0} className="btn-primary mt-3 !px-4 !py-2 text-sm disabled:opacity-50">
            {uploading ? "Uploading…" : `Upload ${selectedFiles.length || ""} image(s)`}
          </button>
        </div>

        <div className="mt-6">
          <label className="mb-2 block text-sm font-semibold text-slate-600">Current images ({sortedImages.length})</label>
          {sortedImages.length === 0 ? (
            <p className="text-sm text-slate-400">No images uploaded yet.</p>
          ) : (
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
              {sortedImages.map((img, i) => (
                <div key={img.id} className="relative overflow-hidden rounded-xl border border-slate-100">
                  <img src={`${BACKEND_ORIGIN}${img.url}`} alt="" className="h-28 w-full object-cover" />
                  {img.primary && <span className="absolute left-1.5 top-1.5 rounded-full bg-primary px-2 py-0.5 text-[10px] font-bold text-white">Primary</span>}
                  <div className="flex items-center justify-between gap-1 bg-white p-1.5">
                    <button onClick={() => moveImage(i, -1)} disabled={i === 0} className="text-xs text-slate-400 hover:text-primary disabled:opacity-30">◀</button>
                    {!img.primary && <button onClick={() => handleSetPrimary(img.id)} className="text-[10px] font-semibold text-primary hover:underline">Set primary</button>}
                    <button onClick={() => moveImage(i, 1)} disabled={i === sortedImages.length - 1} className="text-xs text-slate-400 hover:text-primary disabled:opacity-30">▶</button>
                    <button onClick={() => handleDeleteImage(img.id)} className="text-xs font-bold text-rose-500">✕</button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

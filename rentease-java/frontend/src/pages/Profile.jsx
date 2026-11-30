import React, { useEffect, useState } from "react";
import { getMyProfile, updateMyProfile, extractErrorMessage } from "../api/index.js";
import { LoadingSpinner, ErrorState, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Profile() {
  const { refreshUser } = useAuth();
  const showToast = useToast();
  const [profile, setProfile] = useState(null);
  const [status, setStatus] = useState("loading");
  const [form, setForm] = useState({ name: "", phone: "" });
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const load = () => {
    setStatus("loading");
    getMyProfile()
      .then((data) => { setProfile(data); setForm({ name: data.name || "", phone: data.phone || "" }); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(load, []);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      const updated = await updateMyProfile(form);
      setProfile(updated);
      refreshUser(updated);
      showToast("Profile updated");
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading profile…" />;
  if (status === "error" || !profile) return <ErrorState message="Unable to load your profile." onRetry={load} />;

  return (
    <div className="mx-auto max-w-xl px-6 py-10">
      <h1 className="font-display text-2xl font-800 text-secondary">My Profile</h1>
      <div className="card mt-6 p-8">
        <div className="flex items-center gap-4">
          <div className="grid h-16 w-16 place-items-center rounded-2xl bg-gradient-to-br from-primary to-accentGreen font-display text-xl font-800 text-white">
            {profile.name?.[0]}
          </div>
          <div>
            <div className="font-display font-700 text-secondary">{profile.name}</div>
            <span className="rounded-full bg-primary/10 px-3 py-1 text-xs font-semibold text-primary">{profile.role.replace("_", " ")}</span>
          </div>
        </div>

        {error && <div className="mt-5 rounded-xl bg-rose-50 px-4 py-3 text-sm font-medium text-rose-600">{error}</div>}

        <form onSubmit={submit} className="mt-6 space-y-4">
          <div>
            <label className="mb-1.5 block text-sm font-semibold text-slate-700">Full name</label>
            <input required className="input-field" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          </div>
          <div>
            <label className="mb-1.5 block text-sm font-semibold text-slate-700">Phone</label>
            <input required className="input-field" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          </div>
          <div>
            <label className="mb-1.5 block text-sm font-semibold text-slate-700">Email</label>
            <input disabled className="input-field bg-slate-50 text-slate-400" value={profile.email} />
          </div>
          <button type="submit" disabled={saving} className="btn-primary disabled:opacity-50">{saving ? "Saving…" : "Save changes"}</button>
        </form>
      </div>
    </div>
  );
}

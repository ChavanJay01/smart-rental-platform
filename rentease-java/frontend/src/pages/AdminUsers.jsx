import React, { useEffect, useState } from "react";
import { getAdminUsers, createUserByAdmin, enableUser, disableUser, assignUserRole, extractErrorMessage } from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, useToast } from "../components/ui.jsx";

const ROLES = ["ADMIN", "PROPERTY_MANAGER", "PROPERTY_OWNER", "TENANT"];

export default function AdminUsers() {
  const showToast = useToast();
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");
  const [roleFilter, setRoleFilter] = useState("");
  const [search, setSearch] = useState("");
  const [showCreate, setShowCreate] = useState(false);

  const load = (role = roleFilter, keyword = search) => {
    setStatus("loading");
    getAdminUsers({ role: role || undefined, search: keyword || undefined, page: 0, size: 50 })
      .then((data) => { setResult(data); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(load, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handleToggle = async (u) => {
    try {
      await (u.enabled ? disableUser(u.id) : enableUser(u.id));
      showToast(u.enabled ? "User disabled" : "User enabled");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  const handleRoleChange = async (u, role) => {
    try {
      await assignUserRole(u.id, role);
      showToast("Role updated");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading users…" />;
  if (status === "error") return <ErrorState message="Couldn't load users." onRetry={() => load()} />;

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-display text-2xl font-800 text-secondary">Users</h1>
        <button onClick={() => setShowCreate(true)} className="btn-primary !px-4 !py-2.5 text-sm">+ Create User</button>
      </div>

      <div className="mt-6 flex flex-wrap gap-2">
        <input className="input-field !w-56" placeholder="Search name or email…" value={search} onChange={(e) => setSearch(e.target.value)} onKeyDown={(e) => e.key === "Enter" && load(roleFilter, search)} />
        <button onClick={() => load(roleFilter, search)} className="btn-secondary !px-4 !py-2 text-sm">Search</button>
        {["", ...ROLES].map((r) => (
          <button key={r || "ALL"} onClick={() => { setRoleFilter(r); load(r, search); }}
            className={`rounded-full px-4 py-2 text-xs font-semibold transition ${roleFilter === r ? "bg-primary text-white" : "bg-slate-100 text-slate-500 hover:bg-slate-200"}`}>
            {r || "ALL"}
          </button>
        ))}
      </div>

      <div className="mt-6">
        {result.content.length === 0 ? (
          <EmptyState title="No users found" description="Try a different search or filter." />
        ) : (
          <div className="overflow-x-auto card">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-left text-slate-400">
                  <th className="px-5 py-3 font-medium">Name</th>
                  <th className="px-5 py-3 font-medium">Email</th>
                  <th className="px-5 py-3 font-medium">Phone</th>
                  <th className="px-5 py-3 font-medium">Role</th>
                  <th className="px-5 py-3 font-medium">Status</th>
                  <th className="px-5 py-3 font-medium"></th>
                </tr>
              </thead>
              <tbody>
                {result.content.map((u) => (
                  <tr key={u.id} className="border-b border-slate-50 last:border-0">
                    <td className="px-5 py-3 font-semibold text-slate-800">{u.name}</td>
                    <td className="px-5 py-3 text-slate-500">{u.email}</td>
                    <td className="px-5 py-3 text-slate-500">{u.phone}</td>
                    <td className="px-5 py-3">
                      <select value={u.role} onChange={(e) => handleRoleChange(u, e.target.value)} className="rounded-lg border border-slate-200 px-2 py-1 text-xs">
                        {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
                      </select>
                    </td>
                    <td className="px-5 py-3">
                      <span className={`rounded-full px-3 py-1 text-xs font-semibold ${u.enabled ? "bg-emerald-100 text-emerald-700" : "bg-rose-100 text-rose-600"}`}>
                        {u.enabled ? "Active" : "Disabled"}
                      </span>
                    </td>
                    <td className="px-5 py-3">
                      <button onClick={() => handleToggle(u)} className={`rounded-full px-3 py-1.5 text-xs font-semibold ${u.enabled ? "bg-rose-50 text-rose-600 hover:bg-rose-100" : "bg-emerald-50 text-emerald-600 hover:bg-emerald-100"}`}>
                        {u.enabled ? "Disable" : "Enable"}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {showCreate && (
        <CreateUserModal onClose={() => setShowCreate(false)} onCreated={() => { setShowCreate(false); showToast("User created"); load(); }} />
      )}
    </div>
  );
}

function CreateUserModal({ onClose, onCreated }) {
  const [form, setForm] = useState({ name: "", email: "", phone: "", password: "", role: "PROPERTY_MANAGER" });
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      await createUserByAdmin(form);
      onCreated();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-6">
      <form onSubmit={submit} className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl">
        <h3 className="font-display font-700 text-secondary">Create user</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        <div className="mt-4 space-y-3">
          <input required className="input-field" placeholder="Full name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          <input required type="email" className="input-field" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <input required className="input-field" placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <input required type="password" minLength={6} className="input-field" placeholder="Temporary password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
          <select className="input-field" value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
            {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
          </select>
        </div>
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Creating…" : "Create"}</button>
        </div>
      </form>
    </div>
  );
}

import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  getMyApplications, getManagedApplications, approveApplication, rejectApplication, cancelApplication,
  createLease, extractErrorMessage,
} from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, StatusBadge, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Applications() {
  const { user } = useAuth();
  const showToast = useToast();
  const isTenant = user.role === "TENANT";
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");
  const [leaseModalFor, setLeaseModalFor] = useState(null);

  const load = () => {
    setStatus("loading");
    const fetcher = isTenant ? getMyApplications({ page: 0, size: 50 }) : getManagedApplications({ page: 0, size: 50 });
    fetcher.then((data) => { setResult(data); setStatus("ready"); }).catch(() => setStatus("error"));
  };

  useEffect(load, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handleAction = async (fn, id, msg) => {
    try {
      await fn(id);
      showToast(msg);
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading applications…" />;
  if (status === "error") return <ErrorState message="Couldn't load applications." onRetry={load} />;

  return (
    <div className="mx-auto max-w-5xl px-6 py-10">
      <h1 className="font-display text-2xl font-800 text-secondary">{isTenant ? "My Applications" : "Booking Applications"}</h1>
      <p className="mt-1 text-slate-500">{isTenant ? "Track the status of properties you've applied for." : "Review and act on tenant applications for your properties."}</p>

      <div className="mt-6">
        {result.content.length === 0 ? (
          <EmptyState title="No applications yet" description={isTenant ? "Browse properties and apply for one." : "No applications have been submitted yet."} action={
            isTenant && <Link to="/browse" className="btn-primary mt-4">Find a Home</Link>
          } />
        ) : (
          <div className="space-y-4">
            {result.content.map((a) => (
              <div key={a.id} className="card p-5">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="font-display font-700 text-secondary">{a.propertyName}</div>
                    {!isTenant && <div className="text-sm text-slate-500">Applicant: {a.tenantName}</div>}
                    <div className="mt-1 text-xs text-slate-400">Move-in: {a.moveInDate} · Applied {new Date(a.createdAt).toLocaleDateString()}</div>
                    {a.notes && <div className="mt-1 text-xs text-slate-400">Notes: {a.notes}</div>}
                  </div>
                  <StatusBadge status={a.status} />
                </div>
                <div className="mt-4 flex flex-wrap gap-2">
                  {isTenant && a.status === "PENDING" && (
                    <button onClick={() => handleAction(cancelApplication, a.id, "Application cancelled")} className="rounded-full bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-600 hover:bg-rose-100">
                      Cancel
                    </button>
                  )}
                  {!isTenant && a.status === "PENDING" && (
                    <>
                      <button onClick={() => handleAction(approveApplication, a.id, "Application approved")} className="rounded-full bg-emerald-50 px-4 py-2 text-xs font-semibold text-emerald-600 hover:bg-emerald-100">
                        Approve
                      </button>
                      <button onClick={() => handleAction(rejectApplication, a.id, "Application rejected")} className="rounded-full bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-600 hover:bg-rose-100">
                        Reject
                      </button>
                    </>
                  )}
                  {!isTenant && a.status === "APPROVED" && (
                    <button onClick={() => setLeaseModalFor(a)} className="btn-secondary !px-4 !py-2 text-xs">Create Lease</button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {leaseModalFor && (
        <CreateLeaseModal
          application={leaseModalFor}
          onClose={() => setLeaseModalFor(null)}
          onCreated={() => { setLeaseModalFor(null); showToast("Lease created"); load(); }}
        />
      )}
    </div>
  );
}

function CreateLeaseModal({ application, onClose, onCreated }) {
  const [startDate, setStartDate] = useState(application.moveInDate);
  const [endDate, setEndDate] = useState("");
  const [terms, setTerms] = useState("Standard 11-month lease agreement.");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      await createLease({ bookingId: application.id, startDate, endDate, terms });
      onCreated();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-6">
      <form onSubmit={submit} className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
        <h3 className="font-display font-700 text-secondary">Create lease — {application.propertyName}</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        <div className="mt-4 space-y-3">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-600">Start date</label>
            <input required type="date" className="input-field" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-600">End date</label>
            <input required type="date" className="input-field" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-600">Terms</label>
            <textarea className="input-field" rows={3} value={terms} onChange={(e) => setTerms(e.target.value)} />
          </div>
        </div>
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Creating…" : "Create Lease"}</button>
        </div>
      </form>
    </div>
  );
}

import React, { useEffect, useState } from "react";
import { getMyLeases, getManagedLeases, terminateLease, renewLease, settleDeposit, downloadLeasePdf, extractErrorMessage } from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, StatusBadge, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Leases() {
  const { user } = useAuth();
  const showToast = useToast();
  const isTenant = user.role === "TENANT";
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");
  const [renewingId, setRenewingId] = useState(null);
  const [settlingId, setSettlingId] = useState(null);

  const load = () => {
    setStatus("loading");
    const fetcher = isTenant ? getMyLeases({ page: 0, size: 50 }) : getManagedLeases({ page: 0, size: 50 });
    fetcher.then((data) => { setResult(data); setStatus("ready"); }).catch(() => setStatus("error"));
  };

  useEffect(load, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handleTerminate = async (id) => {
    if (!window.confirm("Terminate this lease? This can't be undone.")) return;
    try {
      await terminateLease(id);
      showToast("Lease terminated");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  const handleDownload = async (id) => {
    try {
      await downloadLeasePdf(id);
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading leases…" />;
  if (status === "error") return <ErrorState message="Couldn't load leases." onRetry={load} />;

  return (
    <div className="mx-auto max-w-5xl px-6 py-10">
      <h1 className="font-display text-2xl font-800 text-secondary">{isTenant ? "My Lease" : "Leases"}</h1>
      <p className="mt-1 text-slate-500">{isTenant ? "Your lease agreement and history." : "Manage active and past leases."}</p>

      <div className="mt-6">
        {result.content.length === 0 ? (
          <EmptyState title="No leases yet" description={isTenant ? "Once your application is approved, your lease will appear here." : "Approved applications can be turned into leases."} />
        ) : (
          <div className="space-y-4">
            {result.content.map((l) => (
              <div key={l.id} className="card p-5">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="font-display font-700 text-secondary">{l.propertyName}</div>
                    {!isTenant && <div className="text-sm text-slate-500">Tenant: {l.tenantName}</div>}
                    <div className="mt-1 text-xs text-slate-400">{l.startDate} → {l.endDate}</div>
                    <div className="mt-1 text-xs text-slate-400">Rent ₹{l.monthlyRent}/mo · Deposit ₹{l.securityDeposit}</div>
                  </div>
                  <StatusBadge status={l.status} />
                </div>
                {l.terms && <p className="mt-2 text-xs text-slate-500">{l.terms}</p>}
                {l.depositRefundAmount != null && (
                  <div className="mt-2 rounded-lg bg-slate-50 px-3 py-2 text-xs text-slate-600">
                    Deposit settled: deductions ₹{l.depositDeductions} · refund ₹{l.depositRefundAmount} on {l.depositRefundDate}
                  </div>
                )}
                <div className="mt-4 flex flex-wrap gap-2">
                  <button onClick={() => handleDownload(l.id)} className="btn-secondary !px-4 !py-2 text-xs">📄 Download Lease PDF</button>
                  {!isTenant && l.status === "ACTIVE" && (
                    <>
                      <button onClick={() => setRenewingId(l.id)} className="btn-secondary !px-4 !py-2 text-xs">Renew</button>
                      <button onClick={() => handleTerminate(l.id)} className="rounded-full bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-600 hover:bg-rose-100">Terminate</button>
                      <button onClick={() => setSettlingId(l.id)} className="rounded-full bg-amber-50 px-4 py-2 text-xs font-semibold text-amber-600 hover:bg-amber-100">Settle Deposit</button>
                    </>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {renewingId && (
        <RenewModal leaseId={renewingId} onClose={() => setRenewingId(null)} onDone={() => { setRenewingId(null); showToast("Lease renewed"); load(); }} />
      )}
      {settlingId && (
        <SettleModal leaseId={settlingId} onClose={() => setSettlingId(null)} onDone={() => { setSettlingId(null); showToast("Deposit settled"); load(); }} />
      )}
    </div>
  );
}

function RenewModal({ leaseId, onClose, onDone }) {
  const [newEndDate, setNewEndDate] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      await renewLease(leaseId, newEndDate);
      onDone();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-6">
      <form onSubmit={submit} className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl">
        <h3 className="font-display font-700 text-secondary">Renew lease</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        <label className="mb-1 mt-4 block text-xs font-semibold text-slate-600">New end date</label>
        <input required type="date" className="input-field" value={newEndDate} onChange={(e) => setNewEndDate(e.target.value)} />
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Saving…" : "Renew"}</button>
        </div>
      </form>
    </div>
  );
}

function SettleModal({ leaseId, onClose, onDone }) {
  const [deductions, setDeductions] = useState("0");
  const [reason, setReason] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      await settleDeposit(leaseId, { deductions: Number(deductions), reason });
      onDone();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-6">
      <form onSubmit={submit} className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl">
        <h3 className="font-display font-700 text-secondary">Settle security deposit</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        <label className="mb-1 mt-4 block text-xs font-semibold text-slate-600">Deductions (₹)</label>
        <input required type="number" min="0" className="input-field" value={deductions} onChange={(e) => setDeductions(e.target.value)} />
        <label className="mb-1 mt-3 block text-xs font-semibold text-slate-600">Reason (e.g. cleaning, damages)</label>
        <textarea className="input-field" rows={2} value={reason} onChange={(e) => setReason(e.target.value)} />
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Settling…" : "Settle"}</button>
        </div>
      </form>
    </div>
  );
}

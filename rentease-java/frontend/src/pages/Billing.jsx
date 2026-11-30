import React, { useEffect, useState } from "react";
import { getMyBills, getManagedBills, payBill, createBill, downloadReceiptPdf, getManagedLeases, extractErrorMessage } from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, StatusBadge, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

const BILL_TYPES = ["RENT", "ELECTRICITY", "WATER", "MAINTENANCE", "TAX", "OTHER"];

export default function Billing() {
  const { user } = useAuth();
  const showToast = useToast();
  const isTenant = user.role === "TENANT";
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");
  const [showCreate, setShowCreate] = useState(false);
  const [payingId, setPayingId] = useState(null);

  const load = () => {
    setStatus("loading");
    const fetcher = isTenant ? getMyBills({ page: 0, size: 50 }) : getManagedBills({ page: 0, size: 50 });
    fetcher.then((data) => { setResult(data); setStatus("ready"); }).catch(() => setStatus("error"));
  };

  useEffect(load, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handlePay = async (bill) => {
    setPayingId(bill.id);
    try {
      await payBill(bill.id);
      showToast("Payment successful");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    } finally {
      setPayingId(null);
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading bills…" />;
  if (status === "error") return <ErrorState message="Couldn't load bills." onRetry={load} />;

  return (
    <div className="mx-auto max-w-5xl px-6 py-10">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-800 text-secondary">{isTenant ? "Bills & Payments" : "Billing"}</h1>
          <p className="mt-1 text-slate-500">{isTenant ? "Pay rent and utility bills, download receipts." : "Create and track bills across your leases."}</p>
        </div>
        {!isTenant && <button onClick={() => setShowCreate(true)} className="btn-primary !px-4 !py-2.5 text-sm">+ Create Bill</button>}
      </div>

      <div className="mt-6">
        {result.content.length === 0 ? (
          <EmptyState title="No bills yet" description={isTenant ? "Bills will appear here once your manager issues one." : "Create a bill against an active lease."} />
        ) : (
          <div className="overflow-x-auto card">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-left text-slate-400">
                  <th className="px-5 py-3 font-medium">Property</th>
                  {!isTenant && <th className="px-5 py-3 font-medium">Tenant</th>}
                  <th className="px-5 py-3 font-medium">Type</th>
                  <th className="px-5 py-3 font-medium">Period</th>
                  <th className="px-5 py-3 font-medium">Total</th>
                  <th className="px-5 py-3 font-medium">Due</th>
                  <th className="px-5 py-3 font-medium">Status</th>
                  <th className="px-5 py-3 font-medium"></th>
                </tr>
              </thead>
              <tbody>
                {result.content.map((b) => (
                  <tr key={b.id} className="border-b border-slate-50 last:border-0">
                    <td className="px-5 py-3 font-semibold text-slate-800">{b.propertyName}</td>
                    {!isTenant && <td className="px-5 py-3 text-slate-500">{b.tenantName}</td>}
                    <td className="px-5 py-3 text-slate-500">{b.billType}</td>
                    <td className="px-5 py-3 text-slate-500">{b.period}</td>
                    <td className="px-5 py-3 font-semibold text-slate-800">
                      ₹{b.totalAmount}
                      {(b.discount > 0 || b.lateFee > 0) && (
                        <div className="text-[10px] font-normal text-slate-400">
                          {b.discount > 0 && `-₹${b.discount} discount `}{b.lateFee > 0 && `+₹${b.lateFee} late fee`}
                        </div>
                      )}
                    </td>
                    <td className="px-5 py-3 text-slate-400">{b.dueDate}</td>
                    <td className="px-5 py-3"><StatusBadge status={b.status} /></td>
                    <td className="px-5 py-3">
                      {isTenant && b.status !== "PAID" && (
                        <button onClick={() => handlePay(b)} disabled={payingId === b.id} className="btn-primary !px-3 !py-1.5 text-xs disabled:opacity-50">
                          {payingId === b.id ? "Paying…" : "Pay Now"}
                        </button>
                      )}
                      {b.status === "PAID" && (
                        <button onClick={() => downloadReceiptPdf(b.paymentId).catch((err) => showToast(extractErrorMessage(err), "error"))} className="btn-secondary !px-3 !py-1.5 text-xs">
                          📄 Receipt
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {showCreate && (
        <CreateBillModal onClose={() => setShowCreate(false)} onCreated={() => { setShowCreate(false); showToast("Bill created"); load(); }} />
      )}
    </div>
  );
}

function CreateBillModal({ onClose, onCreated }) {
  const showToast = useToast();
  const [leases, setLeases] = useState([]);
  const [form, setForm] = useState({ leaseId: "", billType: "RENT", amount: "", dueDate: "", period: "", discount: "0" });
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    getManagedLeases({ page: 0, size: 100 })
      .then((data) => {
        const active = (data.content || []).filter((l) => l.status === "ACTIVE");
        setLeases(active);
        if (active.length > 0) setForm((f) => ({ ...f, leaseId: active[0].id, amount: active[0].monthlyRent }));
      })
      .catch(() => showToast("Couldn't load active leases", "error"));
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      await createBill({ ...form, leaseId: Number(form.leaseId), amount: Number(form.amount), discount: Number(form.discount) || 0 });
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
        <h3 className="font-display font-700 text-secondary">Create a bill</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        {leases.length === 0 ? (
          <p className="mt-4 text-sm text-slate-500">No active leases available to bill.</p>
        ) : (
          <div className="mt-4 space-y-3">
            <select className="input-field" value={form.leaseId} onChange={(e) => setForm({ ...form, leaseId: e.target.value })}>
              {leases.map((l) => <option key={l.id} value={l.id}>{l.propertyName} — {l.tenantName}</option>)}
            </select>
            <select className="input-field" value={form.billType} onChange={(e) => setForm({ ...form, billType: e.target.value })}>
              {BILL_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
            </select>
            <input required type="number" min="1" className="input-field" placeholder="Amount (₹)" value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} />
            <input required type="number" min="0" className="input-field" placeholder="Discount (₹, optional)" value={form.discount} onChange={(e) => setForm({ ...form, discount: e.target.value })} />
            <input required type="date" className="input-field" value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} />
            <input required className="input-field" placeholder="Period (e.g. October 2026)" value={form.period} onChange={(e) => setForm({ ...form, period: e.target.value })} />
          </div>
        )}
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving || leases.length === 0} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Creating…" : "Create Bill"}</button>
        </div>
      </form>
    </div>
  );
}

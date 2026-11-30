import React, { useEffect, useState } from "react";
import {
  getMyMaintenanceTickets, getManagedMaintenanceTickets, createMaintenanceTicket, updateMaintenanceStatus,
  getMyLeases, getMaintenanceComments, addMaintenanceComment, extractErrorMessage,
} from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, StatusBadge, useToast } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

const PRIORITIES = ["LOW", "MEDIUM", "HIGH", "URGENT", "EMERGENCY"];
const NEXT_STATUS = { PENDING: "ASSIGNED", ASSIGNED: "IN_PROGRESS", IN_PROGRESS: "RESOLVED" };
const NEXT_LABEL = { PENDING: "Assign", ASSIGNED: "Start Progress", IN_PROGRESS: "Mark Resolved" };

export default function Maintenance() {
  const { user } = useAuth();
  const showToast = useToast();
  const isTenant = user.role === "TENANT";
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");
  const [showCreate, setShowCreate] = useState(false);
  const [openThreadId, setOpenThreadId] = useState(null);

  const load = () => {
    setStatus("loading");
    const fetcher = isTenant ? getMyMaintenanceTickets({ page: 0, size: 50 }) : getManagedMaintenanceTickets({ page: 0, size: 50 });
    fetcher.then((data) => { setResult(data); setStatus("ready"); }).catch(() => setStatus("error"));
  };

  useEffect(load, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handleAdvance = async (ticket) => {
    const nextStatus = NEXT_STATUS[ticket.status];
    if (!nextStatus) return;
    try {
      await updateMaintenanceStatus(ticket.id, { status: nextStatus });
      showToast(`Ticket moved to ${nextStatus.replace("_", " ")}`);
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading maintenance tickets…" />;
  if (status === "error") return <ErrorState message="Couldn't load maintenance tickets." onRetry={load} />;

  return (
    <div className="mx-auto max-w-5xl px-6 py-10">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-800 text-secondary">Maintenance</h1>
          <p className="mt-1 text-slate-500">{isTenant ? "Report issues and track repair status." : "Manage and progress maintenance tickets."}</p>
        </div>
        {isTenant && <button onClick={() => setShowCreate(true)} className="btn-primary !px-4 !py-2.5 text-sm">+ New Ticket</button>}
      </div>

      <div className="mt-6">
        {result.content.length === 0 ? (
          <EmptyState title="No maintenance tickets" description={isTenant ? "Report an issue and we'll track it here." : "No tickets have been raised yet."} />
        ) : (
          <div className="space-y-4">
            {result.content.map((t) => (
              <div key={t.id} className={`card p-5 ${t.overdue ? "ring-2 ring-rose-300" : ""}`}>
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="font-display font-700 text-secondary">{t.title}</div>
                    <div className="text-sm text-slate-500">{t.propertyName} {!isTenant && `· ${t.tenantName}`}</div>
                    <div className="mt-1 flex gap-2 text-xs text-slate-400">
                      <span className="rounded-full bg-slate-100 px-2 py-0.5">{t.priority}</span>
                      {t.category && <span className="rounded-full bg-slate-100 px-2 py-0.5">{t.category}</span>}
                      {t.overdue && <span className="rounded-full bg-rose-100 px-2 py-0.5 font-semibold text-rose-600">Overdue</span>}
                    </div>
                  </div>
                  <StatusBadge status={t.status} />
                </div>
                <p className="mt-2 text-sm text-slate-600">{t.description}</p>
                {t.assignedToName && <p className="mt-1 text-xs text-slate-400">Assigned to: {t.assignedToName}</p>}
                <div className="mt-4 flex flex-wrap gap-2">
                  {!isTenant && NEXT_STATUS[t.status] && (
                    <button onClick={() => handleAdvance(t)} className="btn-secondary !px-4 !py-2 text-xs">{NEXT_LABEL[t.status]}</button>
                  )}
                  <button onClick={() => setOpenThreadId(openThreadId === t.id ? null : t.id)} className="btn-secondary !px-4 !py-2 text-xs">
                    💬 {openThreadId === t.id ? "Hide messages" : "Message"}
                  </button>
                </div>
                {openThreadId === t.id && <TicketChatThread ticketId={t.id} currentUserId={user.id} />}
              </div>
            ))}
          </div>
        )}
      </div>

      {showCreate && (
        <CreateTicketModal onClose={() => setShowCreate(false)} onCreated={() => { setShowCreate(false); showToast("Ticket submitted"); load(); }} />
      )}
    </div>
  );
}

function TicketChatThread({ ticketId, currentUserId }) {
  const showToast = useToast();
  const [comments, setComments] = useState(null);
  const [status, setStatus] = useState("loading");
  const [message, setMessage] = useState("");
  const [sending, setSending] = useState(false);

  const load = () => {
    setStatus("loading");
    getMaintenanceComments(ticketId)
      .then((data) => { setComments(data); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(load, [ticketId]); // eslint-disable-line react-hooks/exhaustive-deps

  const handleSend = async (e) => {
    e.preventDefault();
    if (!message.trim()) return;
    setSending(true);
    try {
      await addMaintenanceComment(ticketId, message.trim());
      setMessage("");
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="mt-4 rounded-xl border border-slate-100 bg-slate-50 p-4">
      {status === "loading" && <p className="text-xs text-slate-400">Loading messages…</p>}
      {status === "error" && <p className="text-xs text-rose-500">Couldn't load messages.</p>}
      {status === "ready" && (
        <>
          {comments.length === 0 ? (
            <p className="text-xs text-slate-400">No messages yet — say hello to get things moving.</p>
          ) : (
            <div className="max-h-64 space-y-2 overflow-y-auto pr-1">
              {comments.map((c) => {
                const isMine = c.authorId === currentUserId;
                return (
                  <div key={c.id} className={`flex ${isMine ? "justify-end" : "justify-start"}`}>
                    <div className={`max-w-[75%] rounded-2xl px-3.5 py-2 text-sm ${isMine ? "bg-primary text-white" : "bg-white text-slate-700 shadow-sm"}`}>
                      {!isMine && <div className="text-[10px] font-bold uppercase tracking-wide opacity-70">{c.authorName} · {c.authorRole.replace("_", " ")}</div>}
                      <div>{c.message}</div>
                      <div className={`mt-1 text-[10px] ${isMine ? "text-white/70" : "text-slate-400"}`}>{new Date(c.createdAt).toLocaleString()}</div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
          <form onSubmit={handleSend} className="mt-3 flex gap-2">
            <input
              className="input-field !py-2 text-sm"
              placeholder="Type a message…"
              value={message}
              onChange={(e) => setMessage(e.target.value)}
            />
            <button type="submit" disabled={sending || !message.trim()} className="btn-primary !px-4 !py-2 text-xs disabled:opacity-50">
              {sending ? "…" : "Send"}
            </button>
          </form>
        </>
      )}
    </div>
  );
}

function CreateTicketModal({ onClose, onCreated }) {
  const [myProperties, setMyProperties] = useState([]);
  const [form, setForm] = useState({ propertyId: "", title: "", category: "", description: "", priority: "MEDIUM" });
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    // A tenant can only raise tickets against a property they actively lease -
    // the backend enforces this too, so the dropdown is scoped the same way.
    getMyLeases({ page: 0, size: 50 })
      .then((data) => {
        const activeProperties = (data.content || [])
          .filter((l) => l.status === "ACTIVE")
          .map((l) => ({ id: l.propertyId, name: l.propertyName }));
        setMyProperties(activeProperties);
        if (activeProperties.length > 0) setForm((f) => ({ ...f, propertyId: activeProperties[0].id }));
      })
      .catch(() => {});
  }, []);

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    try {
      await createMaintenanceTicket({ ...form, propertyId: Number(form.propertyId) });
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
        <h3 className="font-display font-700 text-secondary">Report an issue</h3>
        {error && <div className="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-medium text-rose-600">{error}</div>}
        <div className="mt-4 space-y-3">
          {myProperties.length === 0 && (
            <p className="rounded-xl bg-amber-50 px-3 py-2 text-xs font-medium text-amber-700">
              You need an active lease before you can raise a maintenance ticket.
            </p>
          )}
          <select required disabled={myProperties.length === 0} className="input-field" value={form.propertyId} onChange={(e) => setForm({ ...form, propertyId: e.target.value })}>
            <option value="">Select property</option>
            {myProperties.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
          </select>
          <input required className="input-field" placeholder="Title (e.g. Leaking tap)" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <input className="input-field" placeholder="Category (e.g. Plumbing)" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} />
          <textarea required className="input-field" rows={3} placeholder="Describe the issue" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <select className="input-field" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}>
            {PRIORITIES.map((p) => <option key={p} value={p}>{p}</option>)}
          </select>
        </div>
        <div className="mt-5 flex gap-3">
          <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary flex-1 disabled:opacity-50">{saving ? "Submitting…" : "Submit Ticket"}</button>
        </div>
      </form>
    </div>
  );
}

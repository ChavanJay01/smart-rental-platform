import React, { useEffect, useState } from "react";
import { getMyNotifications, markNotificationRead, markAllNotificationsRead, extractErrorMessage } from "../api/index.js";
import { LoadingSpinner, ErrorState, EmptyState, useToast } from "../components/ui.jsx";

export default function Notifications() {
  const showToast = useToast();
  const [result, setResult] = useState(null);
  const [status, setStatus] = useState("loading");

  const load = () => {
    setStatus("loading");
    getMyNotifications({ page: 0, size: 50 }).then((data) => { setResult(data); setStatus("ready"); }).catch(() => setStatus("error"));
  };

  useEffect(load, []);

  const handleMarkAll = async () => {
    try {
      await markAllNotificationsRead();
      load();
    } catch (err) {
      showToast(extractErrorMessage(err), "error");
    }
  };

  if (status === "loading") return <LoadingSpinner label="Loading notifications…" />;
  if (status === "error") return <ErrorState message="Couldn't load notifications." onRetry={load} />;

  return (
    <div className="mx-auto max-w-2xl px-6 py-10">
      <div className="flex items-center justify-between">
        <h1 className="font-display text-2xl font-800 text-secondary">Notifications</h1>
        {result.content.some((n) => !n.isRead) && (
          <button onClick={handleMarkAll} className="text-sm font-semibold text-primary hover:underline">Mark all as read</button>
        )}
      </div>

      <div className="mt-6">
        {result.content.length === 0 ? (
          <EmptyState title="No notifications" description="You're all caught up." />
        ) : (
          <div className="space-y-3">
            {result.content.map((n) => (
              <div
                key={n.id}
                onClick={() => !n.isRead && markNotificationRead(n.id).then(load)}
                className={`card cursor-pointer p-4 ${!n.isRead ? "ring-2 ring-primary/20" : ""}`}
              >
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-slate-800">{n.title}</span>
                  {!n.isRead && <span className="h-2 w-2 rounded-full bg-primary" />}
                </div>
                <p className="mt-1 text-sm text-slate-500">{n.message}</p>
                <p className="mt-1 text-xs text-slate-400">{new Date(n.createdAt).toLocaleString()}</p>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

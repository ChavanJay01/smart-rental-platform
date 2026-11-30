import React, { createContext, useCallback, useContext, useEffect, useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import { getUnreadNotificationCount } from "../api/index.js";

/* ---------------- Toast system ---------------- */
const ToastContext = createContext(null);

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);

  const showToast = useCallback((message, variant = "success") => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, message, variant }]);
    setTimeout(() => setToasts((prev) => prev.filter((t) => t.id !== id)), 4000);
  }, []);

  return (
    <ToastContext.Provider value={showToast}>
      {children}
      <div className="fixed bottom-6 right-6 z-[999] flex flex-col gap-2">
        {toasts.map((t) => (
          <div
            key={t.id}
            className={`fade-in rounded-xl px-5 py-3 text-sm font-semibold text-white shadow-lg ${
              t.variant === "error" ? "bg-rose-500" : "bg-emerald-500"
            }`}
          >
            {t.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  return useContext(ToastContext);
}

/* ---------------- Navbar ---------------- */
const NAV_LINKS = {
  ADMIN: [
    ["/dashboard", "Dashboard"],
    ["/properties", "Properties"],
    ["/applications", "Applications"],
    ["/leases", "Leases"],
    ["/billing", "Billing"],
    ["/maintenance", "Maintenance"],
    ["/admin/users", "Users"],
  ],
  PROPERTY_MANAGER: [
    ["/dashboard", "Dashboard"],
    ["/properties", "Properties"],
    ["/applications", "Applications"],
    ["/leases", "Leases"],
    ["/billing", "Billing"],
    ["/maintenance", "Maintenance"],
  ],
  PROPERTY_OWNER: [
    ["/dashboard", "Dashboard"],
    ["/properties", "My Properties"],
    ["/applications", "Applications"],
    ["/leases", "Leases"],
    ["/billing", "Billing"],
  ],
  TENANT: [
    ["/dashboard", "Dashboard"],
    ["/browse", "Find a Home"],
    ["/applications", "My Applications"],
    ["/leases", "My Lease"],
    ["/billing", "Bills & Payments"],
    ["/maintenance", "Maintenance"],
  ],
};

export function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  const links = user ? NAV_LINKS[user.role] || [] : [];

  useEffect(() => {
    if (!user) return;
    let cancelled = false;
    const poll = () => getUnreadNotificationCount().then((c) => { if (!cancelled) setUnreadCount(c || 0); }).catch(() => {});
    poll();
    const interval = setInterval(poll, 30000);
    return () => { cancelled = true; clearInterval(interval); };
  }, [user, location.pathname]);

  useEffect(() => { setMobileOpen(false); }, [location.pathname]);

  return (
    <header className="sticky top-0 z-50 border-b border-slate-100 bg-white/90 backdrop-blur-md">
      <nav className="mx-auto flex max-w-7xl items-center justify-between px-6 py-4">
        <Link to={user ? "/dashboard" : "/"} className="flex items-center gap-2 font-display text-xl font-800 text-secondary">
          <span className="grid h-9 w-9 place-items-center rounded-xl bg-gradient-to-br from-primary to-accentGreen text-white shadow-md">🏠</span>
          RentEase
        </Link>

        <div className="hidden items-center gap-6 text-sm font-semibold text-slate-600 md:flex">
          {user ? (
            links.map(([href, label]) => (
              <Link key={label} to={href} className="relative hover:text-primary">
                {label}
                {label === "Dashboard" && unreadCount > 0 && (
                  <span className="absolute -right-3 -top-2 grid h-4 w-4 place-items-center rounded-full bg-rose-500 text-[10px] font-bold text-white">
                    {unreadCount > 9 ? "9+" : unreadCount}
                  </span>
                )}
              </Link>
            ))
          ) : (
            <Link to="/browse" className="hover:text-primary">Browse Properties</Link>
          )}
          {user && (
            <Link to="/notifications" className="relative hover:text-primary">
              🔔
              {unreadCount > 0 && (
                <span className="absolute -right-2 -top-2 grid h-4 w-4 place-items-center rounded-full bg-rose-500 text-[10px] font-bold text-white">
                  {unreadCount > 9 ? "9+" : unreadCount}
                </span>
              )}
            </Link>
          )}
        </div>

        <div className="hidden items-center gap-3 md:flex">
          {user ? (
            <>
              <Link to="/profile" className="text-sm font-semibold text-slate-500 hover:text-primary">Hi, {user.name?.split(" ")[0]}</Link>
              <button onClick={() => { logout(); navigate("/"); }} className="rounded-full px-4 py-2 text-sm font-semibold text-slate-500 hover:text-rose-500">
                Log out
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="rounded-full px-4 py-2 text-sm font-semibold text-slate-600 hover:text-primary">Log in</Link>
              <Link to="/register" className="btn-primary !px-5 !py-2.5 text-sm">Get started</Link>
            </>
          )}
        </div>

        <button onClick={() => setMobileOpen((v) => !v)} className="grid h-10 w-10 place-items-center rounded-xl border border-slate-200 text-slate-600 md:hidden">
          {mobileOpen ? "✕" : "☰"}
        </button>
      </nav>

      {mobileOpen && (
        <div className="border-t border-slate-100 bg-white px-6 py-4 md:hidden">
          <div className="flex flex-col gap-1">
            {user ? (
              <>
                {links.map(([href, label]) => (
                  <Link key={label} to={href} className="rounded-lg px-3 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50">{label}</Link>
                ))}
                <Link to="/notifications" className="rounded-lg px-3 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50">Notifications {unreadCount > 0 && `(${unreadCount})`}</Link>
                <Link to="/profile" className="rounded-lg px-3 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50">Profile</Link>
                <button onClick={() => { logout(); navigate("/"); }} className="mt-2 rounded-lg px-3 py-2.5 text-left text-sm font-semibold text-rose-500 hover:bg-rose-50">Log out</button>
              </>
            ) : (
              <>
                <Link to="/browse" className="rounded-lg px-3 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50">Browse Properties</Link>
                <Link to="/login" className="rounded-lg px-3 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50">Log in</Link>
                <Link to="/register" className="btn-primary mt-2 text-center text-sm">Get started</Link>
              </>
            )}
          </div>
        </div>
      )}
    </header>
  );
}

export function Footer() {
  return (
    <footer className="border-t border-slate-100 bg-white py-8 text-center text-sm text-slate-400">
      © {new Date().getFullYear()} RentEase. All rights reserved.
    </footer>
  );
}

/* ---------------- States ---------------- */
export function LoadingSpinner({ label = "Loading…" }) {
  return (
    <div className="flex min-h-[40vh] flex-col items-center justify-center gap-3 text-slate-400">
      <div className="h-8 w-8 animate-spin rounded-full border-4 border-slate-200 border-t-primary" />
      <span className="text-sm font-semibold">{label}</span>
    </div>
  );
}

export function ErrorState({ message, onRetry }) {
  return (
    <div className="mx-auto flex min-h-[40vh] max-w-md flex-col items-center justify-center gap-3 px-6 text-center">
      <div className="text-3xl">⚠️</div>
      <p className="text-sm font-semibold text-rose-600">{message}</p>
      {onRetry && <button onClick={onRetry} className="btn-secondary !px-5 !py-2 text-sm">Try again</button>}
    </div>
  );
}

export function EmptyState({ title, description, action }) {
  return (
    <div className="fade-in flex flex-col items-center justify-center gap-2 rounded-2xl border border-dashed border-slate-200 px-6 py-16 text-center">
      <div className="text-3xl">📭</div>
      <h3 className="font-display font-700 text-slate-800">{title}</h3>
      {description && <p className="max-w-sm text-sm text-slate-500">{description}</p>}
      {action}
    </div>
  );
}

/* ---------------- Badges & stat cards ---------------- */
const STATUS_STYLES = {
  PENDING: "bg-amber-100 text-amber-700",
  APPROVED: "bg-emerald-100 text-emerald-700",
  REJECTED: "bg-rose-100 text-rose-700",
  CANCELLED: "bg-slate-100 text-slate-500",
  DRAFT: "bg-slate-100 text-slate-500",
  ACTIVE: "bg-emerald-100 text-emerald-700",
  EXPIRED: "bg-slate-100 text-slate-500",
  TERMINATED: "bg-rose-100 text-rose-700",
  UNPAID: "bg-amber-100 text-amber-700",
  PAID: "bg-emerald-100 text-emerald-700",
  OVERDUE: "bg-rose-100 text-rose-700",
  PARTIALLY_PAID: "bg-sky-100 text-sky-700",
  ASSIGNED: "bg-sky-100 text-sky-700",
  IN_PROGRESS: "bg-violet-100 text-violet-700",
  RESOLVED: "bg-emerald-100 text-emerald-700",
  SUCCESS: "bg-emerald-100 text-emerald-700",
  FAILED: "bg-rose-100 text-rose-700",
};

export function StatusBadge({ status }) {
  return (
    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${STATUS_STYLES[status] || "bg-slate-100 text-slate-600"}`}>
      {status?.replace(/_/g, " ")}
    </span>
  );
}

export function StatCard({ label, value, accent = "primary" }) {
  const colors = {
    primary: "bg-primary/10 text-primary",
    green: "bg-emerald-100 text-emerald-600",
    orange: "bg-amber-100 text-amber-600",
    cyan: "bg-sky-100 text-sky-600",
    pink: "bg-rose-100 text-rose-600",
  };
  return (
    <div className="card p-5">
      <div className={`mb-3 inline-flex rounded-xl px-3 py-1 text-xs font-bold ${colors[accent] || colors.primary}`}>{label}</div>
      <div className="font-display text-2xl font-800 text-secondary">{value}</div>
    </div>
  );
}

export function Stars({ rating = 0 }) {
  const rounded = Math.round(rating || 0);
  return (
    <span className="text-amber-400 text-sm">
      {"★".repeat(rounded)}<span className="text-slate-200">{"★".repeat(5 - rounded)}</span>
    </span>
  );
}

/* ---------------- Route guards ---------------- */
export function ProtectedRoute({ children, roles }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to="/dashboard" replace />;
  return children;
}

/* ---------------- Error boundary ---------------- */
export class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { error: null };
  }

  static getDerivedStateFromError(error) {
    return { error };
  }

  componentDidCatch(error, info) {
    console.error("RentEase crashed:", error, info);
  }

  render() {
    if (this.state.error) {
      return (
        <div className="mx-auto flex min-h-[60vh] max-w-lg flex-col items-center justify-center px-6 text-center">
          <div className="text-4xl">⚠️</div>
          <h1 className="mt-4 font-display text-xl font-800 text-secondary">Something went wrong on this page</h1>
          <p className="mt-2 text-sm text-slate-500">{this.state.error.message}</p>
          <button onClick={() => { this.setState({ error: null }); window.location.href = "/"; }} className="btn-primary mt-6">
            Back to home
          </button>
        </div>
      );
    }
    return this.props.children;
  }
}

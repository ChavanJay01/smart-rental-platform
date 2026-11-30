import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getDashboard } from "../api/index.js";
import { LoadingSpinner, ErrorState, StatCard } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Dashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [status, setStatus] = useState("loading");

  const load = () => {
    setStatus("loading");
    getDashboard()
      .then((data) => { setStats(data); setStatus("ready"); })
      .catch(() => setStatus("error"));
  };

  useEffect(load, []);

  if (status === "loading") return <LoadingSpinner label="Loading your dashboard…" />;
  if (status === "error" || !stats) return <ErrorState message="Couldn't load your dashboard." onRetry={load} />;

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <h1 className="font-display text-2xl font-800 text-secondary">Welcome back, {user?.name?.split(" ")[0]} 👋</h1>
      <p className="mt-1 text-slate-500">Here's what's happening with your account.</p>

      <div className="mt-6 grid grid-cols-2 gap-4 md:grid-cols-4">
        {user?.role === "ADMIN" && (
          <>
            <StatCard label="Total Users" value={stats.totalUsers} accent="primary" />
            <StatCard label="Total Properties" value={stats.totalProperties} accent="cyan" />
            <StatCard label="Occupied Properties" value={stats.occupiedProperties} accent="green" />
            <StatCard label="Pending Applications" value={stats.pendingBookings} accent="orange" />
            <StatCard label="Active Leases" value={stats.activeLeases} accent="green" />
            <StatCard label="Open Maintenance" value={stats.pendingMaintenanceTickets} accent="orange" />
            <StatCard label="Revenue Collected" value={`₹${stats.totalRevenueCollected}`} accent="primary" />
            <StatCard label="Tenants / Owners / Managers" value={`${stats.totalTenants} / ${stats.totalOwners} / ${stats.totalManagers}`} accent="pink" />
          </>
        )}
        {(user?.role === "PROPERTY_MANAGER" || user?.role === "PROPERTY_OWNER") && (
          <>
            <StatCard label={user.role === "PROPERTY_OWNER" ? "My Properties" : "Managed Properties"} value={stats.myProperties} accent="primary" />
            <StatCard label="Pending Applications" value={stats.pendingApplications} accent="orange" />
            <StatCard label="Active Leases" value={stats.activeLeases} accent="green" />
            <StatCard label="Open Maintenance" value={stats.openMaintenanceTickets} accent="orange" />
            {stats.canViewFinancials ? (
              <StatCard label="Revenue Collected" value={`₹${stats.totalRevenueCollected}`} accent="cyan" />
            ) : (
              <div className="card flex flex-col items-center justify-center p-5 text-center">
                <span className="text-xs font-semibold text-slate-400">🔒 Financial reports are visible to the property owner only</span>
              </div>
            )}
          </>
        )}
        {user?.role === "TENANT" && (
          <>
            <StatCard label="Active Lease" value={stats.hasActiveLease ? "Yes" : "No"} accent="green" />
            <StatCard label="Pending Applications" value={stats.pendingApplications} accent="orange" />
            <StatCard label="Unpaid Bills" value={stats.unpaidBills} accent="orange" />
            <StatCard label="Total Due" value={`₹${stats.totalDue}`} accent="pink" />
            <StatCard label="Open Maintenance" value={stats.openMaintenanceTickets} accent="cyan" />
          </>
        )}
      </div>

      <div className="mt-8 flex flex-wrap gap-3">
        {user?.role === "TENANT" && (
          <>
            <Link to="/browse" className="btn-primary">Find a Home</Link>
            <Link to="/applications" className="btn-secondary">My Applications</Link>
            <Link to="/billing" className="btn-secondary">Bills & Payments</Link>
          </>
        )}
        {(user?.role === "ADMIN" || user?.role === "PROPERTY_MANAGER" || user?.role === "PROPERTY_OWNER") && (
          <>
            <Link to="/properties" className="btn-primary">Manage Properties</Link>
            <Link to="/applications" className="btn-secondary">Review Applications</Link>
            <Link to="/leases" className="btn-secondary">Leases</Link>
            <Link to="/maintenance" className="btn-secondary">Maintenance</Link>
          </>
        )}
      </div>
    </div>
  );
}

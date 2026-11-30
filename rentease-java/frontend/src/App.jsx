import React from "react";
import { Routes, Route } from "react-router-dom";
import { Navbar, Footer, ProtectedRoute, ErrorBoundary } from "./components/ui.jsx";

import Landing from "./pages/Landing.jsx";
import Login from "./pages/Login.jsx";
import Register from "./pages/Register.jsx";
import Browse from "./pages/Browse.jsx";
import PropertyDetail from "./pages/PropertyDetail.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import Properties from "./pages/Properties.jsx";
import Applications from "./pages/Applications.jsx";
import Leases from "./pages/Leases.jsx";
import Billing from "./pages/Billing.jsx";
import Maintenance from "./pages/Maintenance.jsx";
import Notifications from "./pages/Notifications.jsx";
import AdminUsers from "./pages/AdminUsers.jsx";
import Profile from "./pages/Profile.jsx";
import NotFound from "./pages/NotFound.jsx";

const STAFF_ROLES = ["ADMIN", "PROPERTY_MANAGER", "PROPERTY_OWNER"];
const ALL_ROLES = ["ADMIN", "PROPERTY_MANAGER", "PROPERTY_OWNER", "TENANT"];

export default function App() {
  return (
    <div className="flex min-h-screen flex-col bg-slate-50">
      <Navbar />
      <main className="flex-1">
        <ErrorBoundary>
          <Routes>
            <Route path="/" element={<Landing />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/browse" element={<Browse />} />
            <Route path="/properties/view/:id" element={<PropertyDetail />} />

            <Route path="/dashboard" element={<ProtectedRoute roles={ALL_ROLES}><Dashboard /></ProtectedRoute>} />
            <Route path="/properties" element={<ProtectedRoute roles={STAFF_ROLES}><Properties /></ProtectedRoute>} />
            <Route path="/applications" element={<ProtectedRoute roles={ALL_ROLES}><Applications /></ProtectedRoute>} />
            <Route path="/leases" element={<ProtectedRoute roles={ALL_ROLES}><Leases /></ProtectedRoute>} />
            <Route path="/billing" element={<ProtectedRoute roles={ALL_ROLES}><Billing /></ProtectedRoute>} />
            <Route path="/maintenance" element={<ProtectedRoute roles={ALL_ROLES}><Maintenance /></ProtectedRoute>} />
            <Route path="/notifications" element={<ProtectedRoute roles={ALL_ROLES}><Notifications /></ProtectedRoute>} />
            <Route path="/profile" element={<ProtectedRoute roles={ALL_ROLES}><Profile /></ProtectedRoute>} />
            <Route path="/admin/users" element={<ProtectedRoute roles={["ADMIN"]}><AdminUsers /></ProtectedRoute>} />

            <Route path="*" element={<NotFound />} />
          </Routes>
        </ErrorBoundary>
      </main>
      <Footer />
    </div>
  );
}

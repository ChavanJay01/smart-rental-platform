import client from "./client.js";
export { extractErrorMessage, BACKEND_ORIGIN } from "./client.js";

// ---- Auth ----
export const registerUser = (payload) => client.post("/auth/register", payload).then((r) => r.data);
export const loginUser = (payload) => client.post("/auth/login", payload).then((r) => r.data);

// ---- Users ----
export const getMyProfile = () => client.get("/users/me").then((r) => r.data);
export const updateMyProfile = (payload) => client.put("/users/me", payload).then((r) => r.data);
export const getAdminUsers = (params) => client.get("/admin/users", { params }).then((r) => r.data);
export const createUserByAdmin = (payload) => client.post("/admin/users", payload).then((r) => r.data);
export const enableUser = (id) => client.put(`/admin/users/${id}/enable`).then((r) => r.data);
export const disableUser = (id) => client.put(`/admin/users/${id}/disable`).then((r) => r.data);
export const assignUserRole = (id, role) => client.put(`/admin/users/${id}/role`, { role }).then((r) => r.data);

// ---- Properties ----
export const searchProperties = (params) => client.get("/properties", { params }).then((r) => r.data);
export const getPropertyById = (id) => client.get(`/properties/${id}`).then((r) => r.data);
export const createProperty = (payload) => client.post("/properties", payload).then((r) => r.data);
export const updateProperty = (id, payload) => client.put(`/properties/${id}`, payload).then((r) => r.data);
export const setPropertyAvailability = (id, available) => client.put(`/properties/${id}/availability`, { available }).then((r) => r.data);
export const deleteProperty = (id) => client.delete(`/properties/${id}`).then((r) => r.data);
export const uploadPropertyImages = (id, formData) =>
  client.post(`/properties/${id}/images`, formData, { headers: { "Content-Type": "multipart/form-data" } }).then((r) => r.data);
export const deletePropertyImage = (id, imageId) => client.delete(`/properties/${id}/images/${imageId}`).then((r) => r.data);
export const setPrimaryImage = (id, imageId) => client.put(`/properties/${id}/images/${imageId}/primary`).then((r) => r.data);
export const reorderImages = (id, orderedImageIds) => client.put(`/properties/${id}/images/reorder`, orderedImageIds).then((r) => r.data);

// ---- Bookings / Applications ----
export const applyForProperty = (payload) => client.post("/bookings", payload).then((r) => r.data);
export const getMyApplications = (params) => client.get("/bookings/my", { params }).then((r) => r.data);
export const getManagedApplications = (params) => client.get("/bookings", { params }).then((r) => r.data);
export const approveApplication = (id) => client.put(`/bookings/${id}/approve`).then((r) => r.data);
export const rejectApplication = (id) => client.put(`/bookings/${id}/reject`).then((r) => r.data);
export const cancelApplication = (id) => client.put(`/bookings/${id}/cancel`).then((r) => r.data);

// ---- Leases ----
export const createLease = (payload) => client.post("/leases", payload).then((r) => r.data);
export const getMyLeases = (params) => client.get("/leases/my", { params }).then((r) => r.data);
export const getManagedLeases = (params) => client.get("/leases", { params }).then((r) => r.data);
export const getLeaseById = (id) => client.get(`/leases/${id}`).then((r) => r.data);
export const terminateLease = (id) => client.put(`/leases/${id}/terminate`).then((r) => r.data);
export const renewLease = (id, newEndDate) => client.put(`/leases/${id}/renew`, { newEndDate }).then((r) => r.data);
export const settleDeposit = (id, payload) => client.put(`/leases/${id}/settle-deposit`, payload).then((r) => r.data);

// ---- Billing / Payments ----
export const createBill = (payload) => client.post("/bills", payload).then((r) => r.data);
export const getMyBills = (params) => client.get("/bills/my", { params }).then((r) => r.data);
export const getManagedBills = (params) => client.get("/bills", { params }).then((r) => r.data);
export const getBillById = (id) => client.get(`/bills/${id}`).then((r) => r.data);
export const payBill = (billId) => client.post(`/payments/${billId}/pay`).then((r) => r.data);
export const getMyPayments = (params) => client.get("/payments/my", { params }).then((r) => r.data);

// ---- Maintenance ----
export const createMaintenanceTicket = (payload) => client.post("/maintenance", payload).then((r) => r.data);
export const getMyMaintenanceTickets = (params) => client.get("/maintenance/my", { params }).then((r) => r.data);
export const getManagedMaintenanceTickets = (params) => client.get("/maintenance", { params }).then((r) => r.data);
export const updateMaintenanceStatus = (id, payload) => client.put(`/maintenance/${id}/status`, payload).then((r) => r.data);
export const getMaintenanceComments = (id) => client.get(`/maintenance/${id}/comments`).then((r) => r.data);
export const addMaintenanceComment = (id, message) => client.post(`/maintenance/${id}/comments`, { message }).then((r) => r.data);

// ---- Notifications ----
export const getMyNotifications = (params) => client.get("/notifications", { params }).then((r) => r.data);
export const getUnreadNotificationCount = () => client.get("/notifications/unread-count").then((r) => r.data);
export const markNotificationRead = (id) => client.put(`/notifications/${id}/read`).then((r) => r.data);
export const markAllNotificationsRead = () => client.put("/notifications/read-all").then((r) => r.data);

// ---- Dashboard ----
export const getDashboard = () => client.get("/dashboard").then((r) => r.data);

// ---- Documents (PDF) ----
// Plain <a href> links can't carry the Authorization header these endpoints require,
// so PDFs are fetched as authenticated blobs and downloaded via an object URL instead.
async function downloadBlob(path, filename) {
  const response = await client.get(path, { responseType: "blob" });
  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
export const downloadLeasePdf = (id) => downloadBlob(`/documents/leases/${id}`, `lease-${id}.pdf`);
export const downloadReceiptPdf = (id) => downloadBlob(`/documents/payments/${id}/receipt`, `receipt-${id}.pdf`);

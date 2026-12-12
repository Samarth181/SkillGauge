import { Navigate } from "react-router-dom";
import { getToken, getUser, clearAuth } from "../auth";

// Only lets the right role in. The real security is on the server;
// this is just for a good user experience.
export default function ProtectedRoute({ children, adminOnly = false, userOnly = false }) {
  if (!getToken()) return <Navigate to="/login" replace />;

  const user = getUser();
  if (!user) {
    clearAuth();
    return <Navigate to="/login" replace />;
  }

  if (adminOnly && user.role !== "ADMIN") return <Navigate to="/" replace />;
  if (userOnly && user.role !== "USER") return <Navigate to="/admin" replace />;

  return children;
}

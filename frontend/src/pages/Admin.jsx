import { useEffect, useState } from "react";
import { api } from "../api";
import "./Admin.css";

export default function Admin() {
  const [users, setUsers] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState("");

  async function load() {
    try {
      const [statsData, usersData] = await Promise.all([
        api("/api/admin/stats"),
        api("/api/admin/users"),
      ]);
      setStats(statsData);
      setUsers(usersData);
      setError("");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function remove(user) {
    if (!window.confirm(`Delete user "${user.username}"? Their analyses will be deleted too.`)) {
      return;
    }

    setDeletingId(user.id);
    try {
      await api(`/api/admin/users/${user.id}`, { method: "DELETE" });
      await load();
    } catch (err) {
      setError(err.message);
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Admin dashboard</h1>
          <p>Manage users and see how the app is being used.</p>
        </div>
      </div>

      {error && <p className="error">{error}</p>}

      <div className="stats-grid">
        <div className="stat-card accent">
          <span>Total users</span>
          <strong>{stats?.totalUsers ?? 0}</strong>
        </div>
        <div className="stat-card">
          <span>Total analyses</span>
          <strong>{stats?.totalAnalyses ?? 0}</strong>
        </div>
      </div>

      <section className="panel">
        <div className="panel-header">
          <div>
            <h2>Registered users</h2>
            <p>{users.length} accounts</p>
          </div>
        </div>

        {loading ? (
          <p className="muted">Loading...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>User</th>
                  <th>Role</th>
                  <th>Joined</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((user) => (
                  <tr key={user.id}>
                    <td>
                      <div className="admin-user">
                        <span className="avatar">{user.username.charAt(0).toUpperCase()}</span>
                        <span>{user.username}</span>
                      </div>
                    </td>
                    <td>
                      <span className={user.role === "ADMIN" ? "badge badge-admin" : "badge"}>
                        {user.role}
                      </span>
                    </td>
                    <td>{new Date(user.createdAt).toLocaleDateString()}</td>
                    <td>
                      {user.role === "USER" ? (
                        <button
                          className="btn btn-danger btn-small"
                          onClick={() => remove(user)}
                          disabled={deletingId === user.id}
                        >
                          {deletingId === user.id ? "Deleting..." : "Delete"}
                        </button>
                      ) : (
                        <span className="muted">Protected</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}

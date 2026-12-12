import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import { getUser, clearAuth } from "../auth";
import "./Navbar.css";

export default function Navbar() {
  useLocation(); // re-renders the bar on every page change, so it updates after sign in/out
  const navigate = useNavigate();
  const user = getUser();
  const home = user?.role === "ADMIN" ? "/admin" : "/";

  function signOut() {
    clearAuth();
    navigate("/login");
  }

  return (
    <header className="topbar">
      <div className="topbar-inner">
        <Link to={home} className="brand">
          <span className="brand-mark">SG</span>
          SkillGauge
        </Link>

        {user && (
          <nav>
            {user.role === "USER" && (
              <>
                <NavLink to="/" end>Dashboard</NavLink>
                <NavLink to="/history">History</NavLink>
              </>
            )}
            {user.role === "ADMIN" && <NavLink to="/admin">Admin</NavLink>}

            <span className="who">{user.username}</span>
            <span className={user.role === "ADMIN" ? "badge badge-admin" : "badge"}>
              {user.role}
            </span>
            <button className="btn btn-small" onClick={signOut}>Sign out</button>
          </nav>
        )}
      </div>
    </header>
  );
}

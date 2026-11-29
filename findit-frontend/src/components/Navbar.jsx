import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api.js";
import { useAuth } from "../auth.jsx";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    if (!user) return;
    const load = () => api.get("/api/notifications/unread-count").then((r) => setUnread(r.count)).catch(() => {});
    load();
    const t = setInterval(load, 15000);
    return () => clearInterval(t);
  }, [user]);

  return (
    <header className="navbar">
      <Link to="/" className="brand">📍 FindIt</Link>
      {user ? (
        <nav>
          <Link to="/items">My Items</Link>
          <Link to="/lost">My Lost</Link>
          <Link to="/notifications" className="bell">
            🔔{unread > 0 && <span className="badge">{unread}</span>}
          </Link>
          <button className="link" onClick={() => { logout(); navigate("/login"); }}>Logout</button>
        </nav>
      ) : (
        <nav>
          <Link to="/scan">Scan QR</Link>
          <Link to="/login">Login</Link>
        </nav>
      )}
    </header>
  );
}

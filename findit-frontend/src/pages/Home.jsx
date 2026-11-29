import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth.jsx";
import { api } from "../api.js";

const navItems = [
  ["/", "▦", "Dashboard"],
  ["/lost/new", "⌕", "Report Lost Item"],
  ["/found/new", "+", "Report Found Item"],
  ["/scan", "▧", "Scan QR Code", "NEW"],
  ["/lost", "◇", "Smart Matches"],
  ["/lost", "✓", "Ownership Verification"],
  ["/items", "▤", "My Items"],
  ["/notifications", "♧", "Notifications"],
];

export default function Home() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [data, setData] = useState({ items: [], lost: [], found: [], notifications: [] });
  const [loaded, setLoaded] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  useEffect(() => {
    let active = true;
    Promise.all([
      api.get("/api/items").catch(() => []),
      api.get("/api/lost/mine").catch(() => []),
      api.get("/api/found/mine").catch(() => []),
      api.get("/api/notifications").catch(() => []),
    ]).then(([items, lost, found, notifications]) => {
      if (active) {
        setData({ items, lost, found, notifications });
        setLoaded(true);
      }
    });
    return () => { active = false; };
  }, []);

  const recent = [
    ...data.lost.map((x) => ({ id: `l${x.id}`, name: x.name, detail: `Lost item · ${x.category || "Personal item"}`, status: x.status || "Reported", type: "lost" , date: x.createdAt})),
    ...data.found.map((x) => ({ id: `f${x.id}`, name: x.name, detail: `Found item · ${x.category || "Personal item"}`, status: x.status || "Reported", type: "found", date: x.createdAt})),
    ...data.items.map((x) => ({ id: `i${x.id}`, name: x.name, detail: "Registered item · QR protected", status: x.status || "Registered", type: "item", date: x.createdAt})),
  ].sort((a,b) => new Date(b.date || 0) - new Date(a.date || 0)).slice(0,4);
  const matches = data.lost.reduce((n, item) => n + (item.candidates?.length || 0), 0);
  const unread = data.notifications.filter((n) => !n.read).length;

  return (
    <div className={`dashboard-shell ${mobileMenuOpen ? "mobile-menu-open" : ""}`}>
      {mobileMenuOpen && <button className="dashboard-backdrop" aria-label="Close navigation menu" onClick={() => setMobileMenuOpen(false)} />}
      <aside className="dashboard-sidebar">
        <Link to="/" className="dashboard-brand"><span className="brand-mark">✥</span><span><b>FindIt</b><small>SMART LOST &amp; FOUND</small></span></Link>
        <p className="sidebar-label">WORKSPACE</p>
        <nav className="sidebar-nav">
          {navItems.map(([to, icon, label, tag], index) => (
            <Link key={`${label}-${index}`} to={to} onClick={() => setMobileMenuOpen(false)} className={index === 0 ? "selected" : ""}>
              <span className="side-icon">{icon}</span><span>{label}</span>{tag && <small className="new-tag">{tag}</small>}
              {label === "Notifications" && unread > 0 && <small className="side-count">{unread}</small>}
            </Link>
          ))}
        </nav>
        <div className="sidebar-help"><span>✦</span><b>Need a hand?</b><p>Find your way through the recovery process.</p><Link to="/notifications">Visit help centre ↗</Link></div>
        <div className="sidebar-user"><span className="user-avatar">{(user?.fullName || "U").charAt(0).toUpperCase()}</span><span><b>{user?.fullName || "FindIt User"}</b><small>Personal workspace</small></span></div>
        <button type="button" className="sidebar-logout" onClick={() => { logout(); navigate("/login"); }}>⎋ Logout</button>
      </aside>

      <section className="dashboard-main">
        <header className="dashboard-topbar">
          <button className="dashboard-menu-toggle" type="button" aria-label={mobileMenuOpen ? "Close menu" : "Open menu"} aria-expanded={mobileMenuOpen} onClick={() => setMobileMenuOpen((open) => !open)}>
            <span></span><span></span><span></span>
          </button>
          <div className="dashboard-greeting"><h1>Good morning! <span>✦</span></h1><p>Let's help belongings find their way home.</p></div>
          <Link className="dashboard-report-btn" to="/lost/new">＋ Report an item</Link>
        </header>

        <section className="dashboard-hero">
          <div className="hero-copy"><span className="hero-eyebrow">FIND IT. GET IT BACK. EASILY.</span><h2>Lost something?<br/><em>We’re here to help.</em></h2><p>Report it, match it, and recover it — without needing to meet anyone.</p><div className="hero-buttons"><Link to="/lost/new" className="hero-primary">I lost an item <span>→</span></Link><Link to="/found/new" className="hero-secondary">I found an item</Link></div></div>
          <div className="hero-art" aria-hidden="true"><div className="phone-art"><div className="phone-speaker"></div><div className="phone-pin">⌖</div><div className="phone-line"></div><div className="phone-line short"></div><div className="phone-check">✓</div></div><div className="floating-note note-one">✓ &nbsp; Safe recovery<small>Verified ownership</small></div><div className="floating-note note-two">⌕ &nbsp; Smart match<small>Find the right item</small></div></div>
        </section>

        <div className="dashboard-section-heading"><div><h2>Your activity at a glance</h2><p>A quick overview of your FindIt workspace.</p></div><span className="live-label">● LIVE OVERVIEW</span></div>
        <section className="stats-grid">
          <article className="stat-card stat-lost"><div className="stat-top"><span className="stat-icon">⌕</span><small>Your reports</small></div><strong>{loaded ? String(data.lost.length).padStart(2,"0") : "—"}</strong><p>Lost items reported</p><div className="stat-foot"><i></i>Keep your reports updated</div></article>
          <article className="stat-card stat-found"><div className="stat-top"><span className="stat-icon">✓</span><small>Community</small></div><strong>{loaded ? String(data.found.length).padStart(2,"0") : "—"}</strong><p>Found items reported</p><div className="stat-foot"><i></i>Helping the campus community</div></article>
          <article className="stat-card stat-match"><div className="stat-top"><span className="stat-icon">◇</span><small>AI assisted</small></div><strong>{loaded ? String(matches).padStart(2,"0") : "—"}</strong><p>Potential matches</p><div className="stat-foot"><i></i>Review suggested matches</div></article>
          <article className="stat-card stat-items"><div className="stat-top"><span className="stat-icon">✓</span><small>Protected</small></div><strong>{loaded ? String(data.items.length).padStart(2,"0") : "—"}</strong><p>Items registered</p><div className="stat-foot"><i></i>QR protected belongings</div></article>
        </section>

        <section className="dashboard-lower">
          <div className="activity-panel"><div className="panel-heading"><div><h3>Recent item activity</h3><p>Track the latest updates.</p></div><Link to="/items">View all →</Link></div>
            {recent.length ? <div className="activity-list">{recent.map((item) => <div className="activity-row" key={item.id}><span className={`activity-symbol ${item.type}`}>{item.type === "lost" ? "⌕" : item.type === "found" ? "✓" : "▤"}</span><div className="activity-info"><b>{item.name}</b><small>{item.detail}</small></div><span className={`activity-status ${item.type}`}>{item.status.replaceAll("_", " ")}</span></div>)}</div> : <div className="empty-activity"><span>✧</span><b>{loaded ? "Your activity will appear here" : "Loading your activity…"}</b><p>Report a lost or found item to get started.</p></div>}
          </div>
          <div className="quick-panel"><div className="panel-heading"><div><h3>Quick actions</h3><p>Choose what you need to do.</p></div></div>
            <Link to="/lost/new" className="quick-action"><span className="quick-icon purple">⌕</span><span><b>Report a lost item</b><small>Tell us what you've misplaced</small></span><span className="quick-arrow">→</span></Link>
            <Link to="/found/new" className="quick-action"><span className="quick-icon green">＋</span><span><b>Report a found item</b><small>Help an item find its owner</small></span><span className="quick-arrow">→</span></Link>
            <Link to="/items/new" className="quick-action"><span className="quick-icon gold">▦</span><span><b>Generate QR Code</b><small>Register an item and create its QR code</small></span><span className="quick-arrow">→</span></Link>
            <Link to="/scan" className="quick-action"><span className="quick-icon blue">▧</span><span><b>Scan a FindIt QR</b><small>Scan a registered item sticker</small></span><span className="quick-arrow">→</span></Link>
          </div>
        </section>
        <div className="dashboard-tip"><span>✦</span><p><b>A little tip</b><br/>For items with a FindIt QR code, scan it to notify the registered owner. No ownership quiz is needed for registered QR items.</p></div>
        <footer className="dashboard-footer">© FindIt · Smart Lost &amp; Found</footer>
      </section>
    </div>
  );
}

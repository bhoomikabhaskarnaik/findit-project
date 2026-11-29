import { useEffect, useState } from "react";
import { api } from "../api.js";

export default function Notifications() {
  const [list, setList] = useState(null);
  const [error, setError] = useState("");
  const load = () => api.get("/api/notifications").then(setList).catch((e) => setError(e.message));
  useEffect(() => { load(); }, []);

  const open = async (n) => {
    if (!n.read) { await api.post(`/api/notifications/${n.id}/read`); load(); }
  };
  const readAll = async () => { await api.post("/api/notifications/read-all"); load(); };

  if (error) return <p className="error">{error}</p>;
  if (!list) return <p>Loading...</p>;
  return (
    <>
      <div className="row">
        <h2>Notifications</h2>
        {list.some((n) => !n.read) && <button className="secondary" onClick={readAll}>Mark all read</button>}
      </div>
      {list.length === 0 && <p className="hint">Nothing yet.</p>}
      {list.map((n) => (
        <div key={n.id} className={"card notif" + (n.read ? "" : " unread")} onClick={() => open(n)}>
          <b>{n.title}</b>
          <p>{n.message}</p>
          {n.mapLink && <a href={n.mapLink} target="_blank" rel="noreferrer">📍 Open map</a>}
          <p className="hint">{new Date(n.createdAt).toLocaleString()}</p>
        </div>
      ))}
    </>
  );
}

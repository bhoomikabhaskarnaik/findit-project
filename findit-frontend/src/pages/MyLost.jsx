import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api.js";
import CandidateList from "../components/CandidateList.jsx";

export default function MyLost() {
  const [reports, setReports] = useState(null);
  const [error, setError] = useState("");
  useEffect(() => { api.get("/api/lost/mine").then(setReports).catch((e) => setError(e.message)); }, []);

  if (error) return <p className="error">{error}</p>;
  if (!reports) return <p>Loading...</p>;
  return (
    <>
      <div className="row">
        <h2>My Lost Reports</h2>
        <Link className="btn" to="/lost/new">+ Report</Link>
      </div>
      {reports.length === 0 && <p className="hint">No lost reports yet.</p>}
      {reports.map((r) => (
        <div className="card" key={r.id}>
          <h4>{r.name} <span className="tag">{r.status}</span></h4>
          <p className="hint">{[r.brand, r.colour, r.category].filter(Boolean).join(" • ")}</p>
          <CandidateList report={r} />
        </div>
      ))}
    </>
  );
}

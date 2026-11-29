import { Link } from "react-router-dom";
import { api } from "../api.js";

/** Shows the top-2 candidates of a lost report. Private features and location are never shown here. */
export default function CandidateList({ report }) {
  if (report.status === "RECOVERED") return <p className="ok">✅ Recovered</p>;
  if (!report.candidates.length)
    return <p className="hint">No matching found items yet. Check again later, new items may be reported.</p>;
  return (
    <div className="grid2">
      {report.candidates.map((c) => (
        <div className="card" key={c.id}>
          {c.photoUrl && <img className="photo" src={api.baseUrl + c.photoUrl} alt={c.name} />}
          <span className="tag">Possible Match</span>
          <h4>{c.name}</h4>
          <p className="hint">{[c.brand, c.colour, c.category].filter(Boolean).join(" • ")}</p>
          <p>{c.description}</p>
          <Link className="btn" to={`/verify/${report.id}/${c.id}`}>Verify ownership</Link>
        </div>
      ))}
    </div>
  );
}

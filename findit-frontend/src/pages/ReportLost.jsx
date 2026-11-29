import { useState } from "react";
import { api } from "../api.js";
import CandidateList from "../components/CandidateList.jsx";

const COLOURS = ["Black", "White", "Grey", "Blue", "Red", "Green", "Yellow", "Orange", "Pink", "Purple", "Brown", "Multicolour", "Other"];
const CATEGORIES = ["Bottle", "Bag", "Phone", "Wallet", "Earphones", "Keys", "ID Card", "Watch", "Glasses", "Umbrella", "Other"];

export default function ReportLost() {
  const [form, setForm] = useState({ name: "", category: "Bottle", brand: "", colour: "", description: "", features: "" });
  const [report, setReport] = useState(null);
  const [error, setError] = useState("");
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      setReport(await api.post("/api/lost", form));
    } catch (err) {
      setError(err.message);
    }
  };

  if (report)
    return (
      <>
        <h2>Top candidates</h2>
        <p className="hint">Only the 2 strongest matches are shown. Verify ownership to unlock the location.</p>
        <CandidateList report={report} />
      </>
    );

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Report Lost Item</h2>
      <input placeholder="Item name" value={form.name} onChange={set("name")} required />
      <select value={form.category} onChange={set("category")}>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select>
      <input placeholder="Brand (as written on the item)" value={form.brand} onChange={set("brand")} />
      <select value={form.colour} onChange={set("colour")}>
        <option value="">Colour</option>
        {COLOURS.map((c) => <option key={c}>{c}</option>)}
      </select>
      <textarea placeholder="Describe what the item is (type, size, look), not where you lost it" value={form.description} onChange={set("description")} required />
      <textarea placeholder="Distinctive features (e.g. large dent, sticker, scratch)" value={form.features} onChange={set("features")} />
      {error && <p className="error">{error}</p>}
      <button type="submit">Find matches</button>
    </form>
  );
}

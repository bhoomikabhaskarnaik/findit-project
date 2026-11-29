import { useState } from "react";
import { api } from "../api.js";
import LocationPicker from "../components/LocationPicker.jsx";

const COLOURS = ["Black", "White", "Grey", "Blue", "Red", "Green", "Yellow", "Orange", "Pink", "Purple", "Brown", "Multicolour", "Other"];
const CATEGORIES = ["Bottle", "Bag", "Phone", "Wallet", "Earphones", "Keys", "ID Card", "Watch", "Glasses", "Umbrella", "Other"];
const TYPES = ["dent", "scratch", "sticker", "crack", "stain"];
const POSITIONS = ["Top", "Middle", "Bottom", "Side"];
const newFeature = () => ({ mode: "template", featureType: "dent", position: "Top", customQuestion: "", correctAnswer: "", w1: "", w2: "", w3: "" });

export default function ReportFound() {
  const [form, setForm] = useState({ name: "", category: "Bottle", brand: "", colour: "", description: "" });
  const [features, setFeatures] = useState([newFeature(), newFeature()]);
  const [loc, setLoc] = useState({});
  const [photo, setPhoto] = useState(null);
  const [error, setError] = useState("");
  const [done, setDone] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const setF = (i, k, v) => setFeatures(features.map((f, idx) => (idx === i ? { ...f, [k]: v } : f)));

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const body = {
        ...form,
        latitude: loc.latitude ?? null,
        longitude: loc.longitude ?? null,
        locationLabel: loc.locationLabel ?? "",
        features: features.map((f) =>
          f.mode === "template"
            ? { featureType: f.featureType, position: f.position }
            : { featureType: "custom", customQuestion: f.customQuestion, correctAnswer: f.correctAnswer, wrongOptions: [f.w1, f.w2, f.w3] }
        ),
      };
      const created = await api.post("/api/found", body);
      if (photo) {
        const fd = new FormData();
        fd.append("photo", photo);
        await api.upload(`/api/found/${created.id}/photo`, fd);
      }
      setDone(true);
    } catch (err) {
      setError(err.message);
    }
  };

  if (done) return <div className="card narrow"><h2>✅ Reported</h2><p>Thank you! The owner will verify ownership before the location is revealed.</p></div>;

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Report Found Item</h2>
      <input placeholder="Item name" value={form.name} onChange={set("name")} required />
      <select value={form.category} onChange={set("category")}>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select>
      <input placeholder="Brand (as written on the item)" value={form.brand} onChange={set("brand")} />
      <select value={form.colour} onChange={set("colour")}>
        <option value="">Colour</option>
        {COLOURS.map((c) => <option key={c}>{c}</option>)}
      </select>
      <textarea placeholder="Describe what the item is (type, size, look). Do not mention the private features below" value={form.description} onChange={set("description")} required />
      <label>Photograph (optional, shown to owners)</label>
      <input type="file" accept="image/*" onChange={(e) => setPhoto(e.target.files[0])} />

      <label>Private features (used for the ownership quiz, never shown publicly)</label>
      {features.map((f, i) => (
        <div className="box" key={i}>
          <div className="tabs">
            <button type="button" className={f.mode === "template" ? "tab active" : "tab"} onClick={() => setF(i, "mode", "template")}>Quick</button>
            <button type="button" className={f.mode === "custom" ? "tab active" : "tab"} onClick={() => setF(i, "mode", "custom")}>Custom question</button>
          </div>
          {f.mode === "template" ? (
            <div className="row">
              <select value={f.featureType} onChange={(e) => setF(i, "featureType", e.target.value)}>{TYPES.map((t) => <option key={t}>{t}</option>)}</select>
              <select value={f.position} onChange={(e) => setF(i, "position", e.target.value)}>{POSITIONS.map((p) => <option key={p}>{p}</option>)}</select>
            </div>
          ) : (
            <>
              <input placeholder="Question" value={f.customQuestion} onChange={(e) => setF(i, "customQuestion", e.target.value)} />
              <input placeholder="Correct answer" value={f.correctAnswer} onChange={(e) => setF(i, "correctAnswer", e.target.value)} />
              <input placeholder="Wrong option 1" value={f.w1} onChange={(e) => setF(i, "w1", e.target.value)} />
              <input placeholder="Wrong option 2" value={f.w2} onChange={(e) => setF(i, "w2", e.target.value)} />
              <input placeholder="Wrong option 3" value={f.w3} onChange={(e) => setF(i, "w3", e.target.value)} />
            </>
          )}
          {features.length > 2 && <button type="button" className="link" onClick={() => setFeatures(features.filter((_, idx) => idx !== i))}>Remove</button>}
        </div>
      ))}
      {features.length < 6 && <button type="button" className="secondary" onClick={() => setFeatures([...features, newFeature()])}>+ Add feature</button>}
      <p className="hint">Quick: "Where is the prominent dent?" with Top / Middle / Bottom / Side. Add 2 to 6 features.</p>

      <LocationPicker onChange={setLoc} />
      {error && <p className="error">{error}</p>}
      <button type="submit">Submit report</button>
    </form>
  );
}

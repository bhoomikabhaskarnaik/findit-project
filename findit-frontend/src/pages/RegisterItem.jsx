import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api.js";

export default function RegisterItem() {
  const [form, setForm] = useState({ name: "", brand: "", model: "", description: "" });
  const [error, setError] = useState("");
  const navigate = useNavigate();
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await api.post("/api/items", form);
      navigate("/items");
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Register My Item</h2>
      <input placeholder="Item name (e.g. Water bottle)" value={form.name} onChange={set("name")} required />
      <input placeholder="Brand" value={form.brand} onChange={set("brand")} />
      <input placeholder="Model" value={form.model} onChange={set("model")} />
      <textarea placeholder="Description" value={form.description} onChange={set("description")} />
      {error && <p className="error">{error}</p>}
      <button type="submit">Generate QR</button>
    </form>
  );
}

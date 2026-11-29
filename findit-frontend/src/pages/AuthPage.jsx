import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api.js";
import { useAuth } from "../auth.jsx";

export default function AuthPage() {
  const [isRegister, setIsRegister] = useState(false);
  const [form, setForm] = useState({ fullName: "", email: "", password: "", phone: "" });
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const data = await api.post(isRegister ? "/api/auth/register" : "/api/auth/login", form);
      login(data);
      navigate("/");
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>{isRegister ? "Create account" : "Login"}</h2>
      <p className="hint">Find • Verify • Get Back</p>
      {isRegister && <input placeholder="Full name" value={form.fullName} onChange={set("fullName")} required />}
      <input type="email" placeholder="Email" value={form.email} onChange={set("email")} required />
      <input type="password" placeholder="Password (min 6 characters)" value={form.password} onChange={set("password")} required />
      {isRegister && <input placeholder="Phone (optional)" value={form.phone} onChange={set("phone")} />}
      {error && <p className="error">{error}</p>}
      <button type="submit">{isRegister ? "Register" : "Login"}</button>
      <button type="button" className="link" onClick={() => setIsRegister(!isRegister)}>
        {isRegister ? "Already have an account? Login" : "New here? Register"}
      </button>
    </form>
  );
}

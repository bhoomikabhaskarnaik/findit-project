import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { api } from "../api.js";
import LocationPicker from "../components/LocationPicker.jsx";

export default function ScanToken() {
  const { token } = useParams();
  const [info, setInfo] = useState(null);
  const [loc, setLoc] = useState({});
  const [done, setDone] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    api.get(`/api/scan/${token}`).then(setInfo).catch((e) => setError(e.message));
  }, [token]);

  const submit = async () => {
    setError("");
    try {
      const r = await api.post(`/api/scan/${token}`, loc);
      setDone(r.message);
    } catch (e) {
      setError(e.message);
    }
  };

  if (done) return <div className="card narrow"><h2>✅ Thank you!</h2><p>{done}</p></div>;
  return (
    <div className="card narrow">
      <h2>You found an item 🎉</h2>
      {info && <p><b>{info.itemName}</b> {info.brand && `(${info.brand})`}</p>}
      <p className="hint">Choose a safe place where the owner can collect it. Your details stay private.</p>
      <LocationPicker onChange={setLoc} />
      {error && <p className="error">{error}</p>}
      {info && <button onClick={submit}>Notify the owner</button>}
    </div>
  );
}

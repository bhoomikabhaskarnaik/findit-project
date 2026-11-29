import { useState } from "react";

/** Safe collection location: GPS or manual. Calls onChange({ latitude, longitude, locationLabel }). */
export default function LocationPicker({ onChange }) {
  const [mode, setMode] = useState("GPS");
  const [status, setStatus] = useState("");

  const useGps = () => {
    if (!navigator.geolocation) return setStatus("GPS is not supported on this device");
    setStatus("Getting location...");
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const { latitude, longitude } = pos.coords;
        onChange({ latitude, longitude, locationLabel: "Pinned location (GPS)" });
        setStatus(`Location set: ${latitude.toFixed(5)}, ${longitude.toFixed(5)}`);
      },
      () => setStatus("Could not get GPS. Allow location access (needs HTTPS or localhost), or choose Manual."),
      { enableHighAccuracy: true, timeout: 10000 }
    );
  };

  return (
    <div className="box">
      <label>Collection location</label>
      <div className="tabs">
        <button type="button" className={mode === "GPS" ? "tab active" : "tab"}
                onClick={() => { setMode("GPS"); onChange({}); setStatus(""); }}>📡 GPS</button>
        <button type="button" className={mode === "MANUAL" ? "tab active" : "tab"}
                onClick={() => { setMode("MANUAL"); onChange({}); setStatus(""); }}>✍️ Manual</button>
      </div>
      {mode === "GPS" ? (
        <>
          <button type="button" className="secondary" onClick={useGps}>Use my current location</button>
          {status && <p className="hint">{status}</p>}
        </>
      ) : (
        <input placeholder="e.g. Security desk, Main Block"
               onChange={(e) => onChange({ latitude: null, longitude: null, locationLabel: e.target.value })} />
      )}
    </div>
  );
}

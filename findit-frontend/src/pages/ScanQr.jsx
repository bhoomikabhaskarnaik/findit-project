import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Html5QrcodeScanner } from "html5-qrcode";

export default function ScanQr() {
  const navigate = useNavigate();
  const [error, setError] = useState("");

  useEffect(() => {
    const scanner = new Html5QrcodeScanner("reader", { fps: 10, qrbox: 250 }, false);
    scanner.render(
      (text) => {
        const token = text.includes("/scan/") ? text.split("/scan/")[1].split(/[?#]/)[0] : null;
        if (!token) return setError("This is not a FindIt QR code");
        scanner.clear().catch(() => {});
        navigate(`/scan/${token}`);
      },
      () => {}
    );
    return () => { scanner.clear().catch(() => {}); };
  }, []);

  return (
    <div className="card narrow">
      <h2>Scan a FindIt QR</h2>
      <p className="hint">Allow camera access. The camera needs HTTPS (or localhost).</p>
      <div id="reader" />
      {error && <p className="error">{error}</p>}
    </div>
  );
}

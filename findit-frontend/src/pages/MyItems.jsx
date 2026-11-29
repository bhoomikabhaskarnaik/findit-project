import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api.js";

const stickerThemes = [
  { bg: "#FCE1E7", ink: "#B85F7B", animal: "🐱", line: "#F3B7C7" },
  { bg: "#E2F3E8", ink: "#548C78", animal: "🧸", line: "#B8DDC9" },
  { bg: "#EEE3F8", ink: "#8063A5", animal: "🐰", line: "#D8C3EA" },
  { bg: "#FFF1C9", ink: "#A88732", animal: "🐻", line: "#F0D98D" },
  { bg: "#E1EFFB", ink: "#5E85AE", animal: "🐰", line: "#BCD7F0" },
  { bg: "#FCE5D8", ink: "#B87555", animal: "🐱", line: "#F1C1A8" },
];

function themeFor(id) {
  const n = Number(id);
  return stickerThemes[Number.isFinite(n) ? Math.abs(n) % stickerThemes.length : 0];
}

function roundedRect(ctx, x, y, w, h, r) {
  ctx.beginPath();
  ctx.roundRect(x, y, w, h, r);
}

function makeSticker(item, qrUrl) {
  return new Promise((resolve, reject) => {
    const qr = new Image();
    qr.onload = () => {
      const canvas = document.createElement("canvas");
      canvas.width = 720;
      canvas.height = 900;
      const ctx = canvas.getContext("2d");
      const theme = themeFor(item.id);

      // Pastel sticker with a white die-cut border.
      ctx.fillStyle = "#ffffff";
      roundedRect(ctx, 24, 24, 672, 852, 64);
      ctx.fill();
      ctx.fillStyle = theme.bg;
      roundedRect(ctx, 42, 42, 636, 816, 52);
      ctx.fill();

      // Small decorative sparkles.
      ctx.fillStyle = theme.ink;
      ctx.globalAlpha = 0.55;
      ctx.font = "42px sans-serif";
      ctx.fillText("✦", 95, 310);
      ctx.fillText("✧", 575, 320);
      ctx.font = "34px sans-serif";
      ctx.fillText("♡", 92, 520);
      ctx.fillText("✿", 585, 535);
      ctx.globalAlpha = 1;

      ctx.textAlign = "center";
      ctx.fillStyle = theme.ink;
      ctx.font = "bold 72px 'Trebuchet MS', sans-serif";
      ctx.fillText("FindIt", 360, 145);
      ctx.font = "112px 'Apple Color Emoji','Segoe UI Emoji',sans-serif";
      ctx.fillText(theme.animal, 360, 285);

      // White QR tile and the untouched, original QR image.
      ctx.fillStyle = "#ffffff";
      roundedRect(ctx, 145, 345, 430, 430, 34);
      ctx.fill();
      const qrSize = 382;
      ctx.imageSmoothingEnabled = false;
      ctx.drawImage(qr, 169, 369, qrSize, qrSize);

      ctx.fillStyle = theme.ink;
      ctx.font = "bold 38px 'Trebuchet MS', sans-serif";
      ctx.fillText("Scan me if lost!", 360, 825);
      ctx.font = "24px sans-serif";
      ctx.fillText(String(item.name || "My item").slice(0, 34), 360, 862);
      resolve(canvas);
    };
    qr.onerror = () => reject(new Error("Could not prepare the QR sticker."));
    qr.src = qrUrl;
  });
}

function QrSticker({ id, name, onUrl }) {
  const [url, setUrl] = useState(null);
  useEffect(() => {
    let objectUrl;
    let active = true;
    api.get(`/api/items/${id}/qr`).then((blob) => {
      objectUrl = URL.createObjectURL(blob);
      if (active) {
        setUrl(objectUrl);
        onUrl(objectUrl);
      }
    }).catch(() => {});
    return () => {
      active = false;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [id]);
  const theme = themeFor(id);
  return url ? (
    <div className="cute-qr-sticker" style={{ "--sticker-bg": theme.bg, "--sticker-ink": theme.ink }}>
      <div className="cute-qr-title">FindIt</div>
      <div className="cute-qr-animal" aria-hidden="true">{theme.animal}</div>
      <div className="cute-qr-code"><img className="qr" src={url} alt={`Scannable QR code for ${name}`} /></div>
      <div className="cute-qr-caption">Scan me if lost!</div>
      <div className="cute-qr-item">{name}</div>
    </div>
  ) : <p className="hint">Loading cute QR sticker...</p>;
}

export default function MyItems() {
  const [items, setItems] = useState(null);
  const [urls, setUrls] = useState({});
  const [error, setError] = useState("");

  const load = () => api.get("/api/items").then(setItems).catch((e) => setError(e.message));
  useEffect(() => { load(); }, []);

  const rememberUrl = (id, url) => setUrls((p) => p[id] === url ? p : ({ ...p, [id]: url }));

  const download = async (item) => {
    try {
      const canvas = await makeSticker(item, urls[item.id]);
      const a = document.createElement("a");
      a.href = canvas.toDataURL("image/png");
      a.download = `findit-cute-qr-${String(item.name).replace(/[^a-z0-9]+/gi, "-").toLowerCase()}.png`;
      a.click();
    } catch (e) { setError(e.message); }
  };

  const print = async (item) => {
    try {
      const canvas = await makeSticker(item, urls[item.id]);
      const imageUrl = canvas.toDataURL("image/png");
      const w = window.open("", "_blank");
      if (!w) { setError("Allow pop-ups to print your QR sticker."); return; }
      w.document.write(`<html><head><title>FindIt QR Sticker</title><style>body{margin:0;display:grid;place-items:center;min-height:100vh;font-family:sans-serif}img{width:75mm;height:94mm;object-fit:contain}@media print{img{width:75mm;height:94mm}}</style></head><body><img src="${imageUrl}" alt="FindIt QR sticker" onload="window.print()"></body></html>`);
      w.document.close();
    } catch (e) { setError(e.message); }
  };

  const received = async (id) => {
    await api.post(`/api/items/${id}/received`);
    load();
  };

  if (error) return <p className="error">{error}</p>;
  if (!items) return <p>Loading...</p>;

  return (
    <>
      <div className="row">
        <h2>My Items</h2>
        <Link className="btn" to="/items/new">+ Register</Link>
      </div>
      {items.length === 0 && <p className="hint">No items yet. Register one to get a QR sticker.</p>}
      <div className="grid2">
        {items.map((i) => (
          <div className="card" key={i.id}>
            <h4>{i.name}</h4>
            <p className="hint">{[i.brand, i.model].filter(Boolean).join(" • ")}</p>
            <span className={"tag " + i.status.toLowerCase()}>{i.status}</span>
            <QrSticker id={i.id} name={i.name} onUrl={(u) => rememberUrl(i.id, u)} />
            {urls[i.id] && (
              <div className="row qr-sticker-actions">
                <button onClick={() => download(i)}>⬇ Download Sticker</button>
                <button className="secondary" onClick={() => print(i)}>🖨 Print Sticker</button>
              </div>
            )}
            {i.status === "SCANNED" && (
              <button className="success" onClick={() => received(i.id)}>I Received My Item</button>
            )}
          </div>
        ))}
      </div>
    </>
  );
}

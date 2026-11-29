const BASE = import.meta.env.VITE_API_URL || "https://findit-backend-5ocr.onrender.com";

async function request(path, { method = "GET", body, form } = {}) {
  const headers = {};
  const token = localStorage.getItem("token");
  if (token) headers.Authorization = "Bearer " + token;
  let payload;
  if (form) {
    payload = form;
  } else if (body !== undefined) {
    headers["Content-Type"] = "application/json";
    payload = JSON.stringify(body);
  }
  const res = await fetch(BASE + path, { method, headers, body: payload });
  if (res.status === 401 && token) {
    localStorage.clear();
    window.location.href = "/login";
    throw new Error("Please log in again");
  }
  if (!res.ok) {
    let msg = "Something went wrong";
    try { msg = (await res.json()).message || msg; } catch { /* empty body */ }
    throw new Error(msg);
  }
  const type = res.headers.get("content-type") || "";
  if (type.includes("image")) return res.blob();
  if (type.includes("json")) return res.json();
  return null;
}

export const api = {
  baseUrl: BASE,
  get: (p) => request(p),
  post: (p, body) => request(p, { method: "POST", body: body ?? {} }),
  upload: (p, form) => request(p, { method: "POST", form }),
};

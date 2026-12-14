const BASE = import.meta.env.VITE_API_URL || "http://localhost:8081";

export const getToken = () => localStorage.getItem("token");
export const setToken = (t) => localStorage.setItem("token", t);
export const clearToken = () => localStorage.removeItem("token");

// Every call goes through here: adds the Bearer token, parses JSON, turns errors into Error(message)
export async function api(path, { method = "GET", body, auth = true } = {}) {
  const headers = {};
  if (body) headers["Content-Type"] = "application/json";
  if (auth && getToken()) headers.Authorization = `Bearer ${getToken()}`;

  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  const text = await res.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = text; }
  }

  if (res.status === 401 && auth) {
    clearToken();
    window.location.href = "/login";
    throw new Error("Your session ended. Log in again.");
  }
  if (res.status === 429) {
    throw new Error("Too many requests. Wait a minute and try again.");
  }
  if (!res.ok) {
    throw new Error((data && (data.message || data.error)) || `Request failed (${res.status})`);
  }
  return data;
}

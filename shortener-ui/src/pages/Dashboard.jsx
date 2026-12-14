import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, clearToken } from "../api.js";

const SIZE = 8;

export default function Dashboard() {
  const nav = useNavigate();
  const [url, setUrl] = useState("");
  const [search, setSearch] = useState("");
  const [host, setHost] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [copied, setCopied] = useState("");

  // wait 300ms after typing before searching
  useEffect(() => {
    const t = setTimeout(() => { setHost(search.trim()); setPage(0); }, 300);
    return () => clearTimeout(t);
  }, [search]);

  const load = useCallback(async () => {
    try {
      const q = new URLSearchParams({ page, size: SIZE });
      if (host) q.set("host", host);
      setData(await api(`/api/links?${q}`));
    } catch (e) {
      setError(e.message);
    }
  }, [page, host]);

  useEffect(() => { load(); }, [load]);

  async function run(fn) {
    setBusy(true);
    setError("");
    try { await fn(); await load(); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  const shorten = (e) => {
    e.preventDefault();
    run(async () => {
      await api("/api/links", { method: "POST", body: { url: url.trim() } });
      setUrl("");
      setPage(0);
    });
  };
  const regenerate = (code) => run(() => api(`/api/links/${code}/regenerate`, { method: "PUT" }));
  const remove = (code) => {
    if (window.confirm("Delete this link? Anyone using it will get a 404.")) {
      run(() => api(`/api/links/${code}`, { method: "DELETE" }));
    }
  };
  async function copy(link) {
    await navigator.clipboard.writeText(link.shortUrl);
    setCopied(link.shortCode);
    setTimeout(() => setCopied(""), 1500);
  }
  async function logout() {
    try { await api("/api/auth/logout", { method: "POST" }); } catch { /* token may already be invalid */ }
    clearToken();
    nav("/login");
  }

  const links = data?.content ?? [];
  const totalPages = data?.totalPages ?? 0;

  return (
    <main className="dash">
      <header>
        <h1>Your links</h1>
        <button className="ghost" onClick={logout}>Log out</button>
      </header>

      <form className="create" onSubmit={shorten}>
        <input type="url" placeholder="Paste a long link, like https://example.com/some/page"
               value={url} onChange={(e) => setUrl(e.target.value)} required />
        <button className="primary" disabled={busy}>Shorten</button>
      </form>

      {error && <p className="error" role="alert">{error}</p>}

      <input className="search" placeholder="Filter by site, like youtube"
             value={search} onChange={(e) => setSearch(e.target.value)} />

      {data && links.length === 0 && (
        <p className="empty">{host ? `No links from “${host}”.` : "No links yet. Paste a URL above to make your first short link."}</p>
      )}

      <ul className="links">
        {links.map((l) => (
          <li key={l.shortCode}>
            <div className="info">
              <span className="chip">/{l.shortCode}</span>
              <span className="real" title={l.realUrl}>{l.realUrl}</span>
            </div>
            <div className="actions">
              <button onClick={() => copy(l)}>{copied === l.shortCode ? "Copied" : "Copy link"}</button>
              <button disabled={busy} onClick={() => regenerate(l.shortCode)}>New code</button>
              <button className="danger" disabled={busy} onClick={() => remove(l.shortCode)}>Delete</button>
            </div>
          </li>
        ))}
      </ul>

      {totalPages > 1 && (
        <nav className="pager">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {page + 1} of {totalPages}</span>
          <button disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>Next</button>
        </nav>
      )}
    </main>
  );
}

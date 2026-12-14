import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, setToken } from "../api.js";

export default function Auth({ mode }) {
  const nav = useNavigate();
  const isLogin = mode === "login";
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      const data = await api(`/api/auth/${mode}`, {
        method: "POST",
        body: { username: username.trim(), password },
        auth: false,
      });
      if (isLogin) {
        setToken(data.token ?? data.accessToken);
        nav("/dashboard");
      } else {
        nav("/login");
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth">
      <div className="tape">/short</div>
      <h1>{isLogin ? "Log in" : "Create your account"}</h1>
      <p className="sub">Turn long links into short ones you can manage.</p>
      <form onSubmit={submit}>
        <label>
          Username
          <input value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required />
        </label>
        <label>
          Password
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
                 autoComplete={isLogin ? "current-password" : "new-password"} required />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="primary" disabled={busy}>
          {busy ? "Please wait…" : isLogin ? "Log in" : "Create account"}
        </button>
      </form>
      <p className="switch">
        {isLogin ? <>No account yet? <Link to="/register">Create one</Link></>
                 : <>Already registered? <Link to="/login">Log in</Link></>}
      </p>
    </main>
  );
}

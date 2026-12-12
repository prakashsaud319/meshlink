"use client";
import { useCallback, useEffect, useState } from "react";
import { errorForStatus, receiptLabel } from "./status";

type Tab = "overview" | "assistance" | "resources" | "announcements" | "devices" | "access" | "audit";
type RecordValue = Record<string, unknown>;
const sections: { id: Tab; label: string }[] = [
  { id: "overview", label: "Overview" }, { id: "assistance", label: "Assistance" },
  { id: "resources", label: "Resources" }, { id: "announcements", label: "Announcements" },
  { id: "devices", label: "Devices" }, { id: "access", label: "Access" }, { id: "audit", label: "Audit" }
];
const paths: Record<Tab, string> = { overview: "analytics", assistance: "assistance", resources: "resources", announcements: "announcements", devices: "devices", access: "access-keys", audit: "audit" };
const categories = ["communication", "water", "food", "shelter", "accessibility", "transport", "other"];
function message(error: unknown): string { return error instanceof Error ? error.message : "Unexpected error"; }
async function api(path: string, method = "GET", body?: RecordValue): Promise<unknown> {
  const response = await fetch(`/api/service/${path}`, { method, headers: { "Content-Type": "application/json" }, body: body ? JSON.stringify(body) : undefined, cache: "no-store" });
  const value = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error([401, 403, 503].includes(response.status) ? errorForStatus(response.status) : String((value as RecordValue).detail ?? "Request failed"));
  return value;
}
function Card({ title, children }: { title: string; children: React.ReactNode }) { return <section className="rounded-2xl border border-slate-200 bg-white/90 p-5 shadow-sm"><h2 className="mb-3 text-lg font-semibold">{title}</h2>{children}</section>; }
function Field({ label, value, onChange, type = "text", required = true }: { label: string; value: string; onChange: (v: string) => void; type?: string; required?: boolean }) { return <label className="block text-sm font-medium">{label}<input className="mt-1 w-full rounded-xl border border-slate-400 bg-white p-3 text-base" type={type} value={value} onChange={e => onChange(e.target.value)} required={required} /></label>; }
function Action({ children, onClick, disabled = false }: { children: React.ReactNode; onClick: () => void; disabled?: boolean }) { return <button className="min-h-12 rounded-xl bg-emerald-800 px-4 py-2 font-medium text-white hover:bg-emerald-900 disabled:opacity-50" disabled={disabled} onClick={onClick}>{children}</button>; }
export default function Dashboard() {
  const [tab, setTab] = useState<Tab>("overview");
  const [token, setToken] = useState("");
  const [signedIn, setSignedIn] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [data, setData] = useState<unknown>(null);
  const [title, setTitle] = useState("");
  const [detail, setDetail] = useState("");
  const [category, setCategory] = useState("communication");
  const [expiry, setExpiry] = useState("");
  const [fingerprint, setFingerprint] = useState("");
  const [role, setRole] = useState("viewer");
  const [issuedToken, setIssuedToken] = useState("");
  const refresh = useCallback(async () => { setLoading(true); setError(""); try { setData(await api(paths[tab])); setSignedIn(true); } catch (e) { setData(null); setError(message(e)); if (message(e) === "Sign in required") setSignedIn(false); } finally { setLoading(false); } }, [tab]);
  useEffect(() => { void refresh(); }, [refresh]);
  async function signIn() { setLoading(true); setError(""); try { const r = await fetch("/api/session", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ token }) }); if (!r.ok) throw new Error("Enter an issued access token"); setToken(""); await refresh(); } catch (e) { setError(message(e)); } finally { setLoading(false); } }
  async function signOut() { await fetch("/api/session", { method: "DELETE" }); setSignedIn(false); setData(null); setIssuedToken(""); setError(""); }
  async function mutate(path: string, body?: RecordValue, method = "POST") { setLoading(true); setError(""); try { await api(path, method, body); setTitle(""); setDetail(""); setFingerprint(""); await refresh(); } catch (e) { setError(message(e)); } finally { setLoading(false); } }
  async function createAccessKey() { setLoading(true); setError(""); try { const value = await api("access-keys", "POST", { label: title, role }) as { token: string }; setIssuedToken(value.token); setTitle(""); await refresh(); } catch (e) { setError(message(e)); } finally { setLoading(false); } }
  return <main className="mx-auto min-h-screen max-w-7xl px-4 py-7 sm:px-8">
    <header className="mb-7 flex flex-wrap items-center justify-between gap-4"><div><p className="text-sm font-semibold uppercase tracking-widest text-emerald-800">MeshLink · optional online service</p><h1 className="text-3xl font-bold">Organisation workspace</h1><p className="mt-1 text-slate-700">Local API records are distinct from verified device delivery or dispatched assistance.</p></div>{signedIn && <button className="min-h-12 rounded-xl border border-slate-500 px-4" onClick={signOut}>Sign out</button>}</header>
    {!signedIn && <Card title="Sign in with an issued organisation key"><p className="mb-4 text-slate-700">The Android app works without this service. Keep access keys private.</p><div className="flex flex-wrap items-end gap-3"><div className="min-w-64 flex-1"><Field label="Access token" value={token} onChange={setToken} type="password" /></div><Action onClick={signIn} disabled={loading || token.length < 32}>Sign in</Action></div></Card>}
    {signedIn && <><nav aria-label="Dashboard sections" className="mb-6 flex flex-wrap gap-2">{sections.map(s => <button key={s.id} aria-current={tab === s.id ? "page" : undefined} className={`min-h-12 rounded-xl px-4 ${tab === s.id ? "bg-emerald-800 text-white" : "border border-slate-400 bg-white"}`} onClick={() => setTab(s.id)}>{s.label}</button>)}</nav>
      <div className="grid gap-5 lg:grid-cols-[2fr_1fr]"><div className="space-y-4"><Card title={sections.find(s => s.id === tab)?.label ?? "Records"}>
        {loading && <p role="status">Loading current records…</p>}
        {!loading && tab === "overview" && data && <><dl className="grid grid-cols-2 gap-4 sm:grid-cols-3">{Object.entries(data as RecordValue).map(([k, v]) => <div key={k} className="rounded-xl bg-slate-100 p-4"><dt className="text-sm text-slate-700">{k.replaceAll("_", " ")}</dt><dd className="text-2xl font-semibold">{String(v)}</dd></div>)}</dl><p className="mt-4 text-sm text-slate-700">{receiptLabel("stored_unverified")}. Counts represent server records, not physical delivery.</p></>}
        {!loading && tab !== "overview" && Array.isArray(data) && (data.length ? <ul className="divide-y divide-slate-200">{data.map((item: RecordValue) => <li key={String(item.id ?? item.at)} className="py-4"><h3 className="font-semibold">{String(item.title ?? item.summary ?? item.label ?? item.action ?? "Record")}</h3><p className="text-sm text-slate-700">{String(item.state ?? (item.verified === true ? "Organisation reviewed" : item.verified === false ? "Unverified" : item.active === true ? "Published by organisation" : item.active === false ? "Draft" : item.role ?? item.category ?? ""))}</p>{tab === "assistance" && <><p className="text-xs text-slate-600">Recorded in organisation service; real-world assistance is not guaranteed.</p>{item.state !== "resolved" && item.state !== "cancelled" && <div className="mt-2 flex flex-wrap gap-2">{["acknowledged", "in_progress", "resolved", "cancelled"].map(state => <button className="min-h-11 rounded-lg border border-slate-500 px-3 text-sm" key={state} onClick={() => void mutate(`assistance/${item.id}`, { state }, "PATCH")}>{state.replaceAll("_", " ")}</button>)}</div>}</>}{tab === "resources" && <>{item.observed_at && <p className="text-xs text-slate-600">Observed: {String(item.observed_at)}</p>}{item.verified === false && item.observed_at && <button className="mt-2 min-h-11 rounded-lg border border-slate-500 px-3 text-sm" onClick={() => void mutate(`resources/${item.id}/verify`)}>Mark organisation reviewed</button>}</>}{tab === "announcements" && item.active === false && <button className="mt-2 min-h-11 rounded-lg border border-slate-500 px-3 text-sm" onClick={() => void mutate(`announcements/${item.id}/publish`)}>Publish as organisation</button>}{tab === "access" && item.revoked === false && <button className="mt-2 min-h-11 rounded-lg border border-red-700 px-3 text-sm" onClick={() => void mutate(`access-keys/${item.id}`, undefined, "DELETE")}>Revoke key</button>}</li>)}</ul> : <p className="py-8 text-slate-700">No records yet. This is live API data.</p>)}
      </Card></div><aside className="space-y-4">
        {tab === "assistance" && <Card title="Record assistance request"><div className="space-y-3"><label className="block text-sm font-medium">Category<select className="mt-1 w-full rounded-xl border border-slate-400 p-3" value={category} onChange={e => setCategory(e.target.value)}>{categories.map(x => <option key={x}>{x}</option>)}</select></label><Field label="Short summary" value={title} onChange={setTitle} /><Field label="Expires at" type="datetime-local" value={expiry} onChange={setExpiry} /><p className="text-sm text-slate-700">Recording a request does not dispatch help or prove delivery.</p><Action disabled={loading || title.length < 3 || !expiry} onClick={() => void mutate("assistance", { category, summary: title, expires_at: new Date(expiry).toISOString() })}>Record request</Action></div></Card>}
        {tab === "resources" && <Card title="Add unverified resource"><div className="space-y-3"><Field label="Title" value={title} onChange={setTitle} /><Field label="Description" value={detail} onChange={setDetail} required={false} /><Action disabled={loading || title.length < 2} onClick={() => void mutate("resources", { title, description: detail })}>Save unverified</Action></div></Card>}
        {tab === "announcements" && <Card title="Draft announcement"><div className="space-y-3"><Field label="Title" value={title} onChange={setTitle} /><Field label="Body" value={detail} onChange={setDetail} /><Action disabled={loading || title.length < 3 || detail.length < 3} onClick={() => void mutate("announcements", { title, body: detail })}>Save draft</Action></div></Card>}
        {tab === "devices" && <Card title="Register device"><div className="space-y-3"><Field label="Device label" value={title} onChange={setTitle} /><Field label="Public-key fingerprint (64 hex digits)" value={fingerprint} onChange={setFingerprint} /><Action disabled={loading || title.length < 2 || !/^[a-fA-F0-9]{64}$/.test(fingerprint)} onClick={() => void mutate("devices", { label: title, public_key_fingerprint: fingerprint })}>Register</Action></div></Card>}
        {tab === "access" && <Card title="Issue organisation key"><div className="space-y-3"><Field label="Key label" value={title} onChange={setTitle} /><label className="block text-sm font-medium">Role<select className="mt-1 w-full rounded-xl border border-slate-400 p-3" value={role} onChange={e => setRole(e.target.value)}><option value="viewer">Viewer</option><option value="manager">Manager</option><option value="admin">Administrator</option></select></label><Action disabled={loading || title.length < 2} onClick={() => void createAccessKey()}>Issue key</Action>{issuedToken && <div role="status" className="break-all rounded-xl border border-amber-700 bg-amber-50 p-3 text-sm"><strong>Copy now. This token is shown once.</strong><p>{issuedToken}</p><button className="mt-2 underline" onClick={() => setIssuedToken("")}>Clear from screen</button></div>}</div></Card>}
        {tab === "audit" && <Card title="Audit scope"><p className="text-sm text-slate-700">Actions and record IDs only. Message bodies, access tokens, keys and location are excluded.</p></Card>}
      </aside></div></>}
    {error && <div role="alert" className="mt-5 rounded-xl border border-red-700 bg-red-50 p-4 text-red-900"><strong>{error}</strong><p className="mt-1 text-sm">Check the local API, token and organisation permission, then retry.</p><button className="mt-3 min-h-12 rounded-xl border border-red-700 px-4" onClick={() => void refresh()}>Retry</button></div>}
  </main>;
}

import { NextRequest, NextResponse } from "next/server";
const API = process.env.MESHLINK_API_URL ?? "http://127.0.0.1:8000";
async function proxy(request: NextRequest, context: { params: Promise<{ path: string[] }> }) {
  const access = request.cookies.get("meshlink_access")?.value;
  if (!access) return NextResponse.json({ detail: "Sign in required" }, { status: 401 });
  const { path } = await context.params;
  if (!path.every(x => /^[a-zA-Z0-9_-]+$/.test(x))) return NextResponse.json({ detail: "Invalid path" }, { status: 400 });
  const target = new URL(`/v1/${path.join("/")}`, API);
  target.search = request.nextUrl.search;
  try {
    const response = await fetch(target, { method: request.method, headers: { Authorization: `Bearer ${access}`, "Content-Type": "application/json" }, body: ["POST", "PATCH", "PUT"].includes(request.method) ? await request.text() : undefined, cache: "no-store" });
    const text = await response.text();
    return new NextResponse(response.status === 204 ? null : text, { status: response.status, headers: { "Content-Type": response.headers.get("content-type") ?? "application/json", "Cache-Control": "no-store" } });
  } catch { return NextResponse.json({ detail: "Local API unavailable" }, { status: 503 }); }
}
export const GET = proxy;
export const POST = proxy;
export const PATCH = proxy;
export const DELETE = proxy;

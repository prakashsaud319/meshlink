import { NextRequest, NextResponse } from "next/server";
export async function POST(request: NextRequest) {
  const body = await request.json().catch(() => null);
  const token = typeof body?.token === "string" ? body.token.trim() : "";
  if (token.length < 32 || token.length > 256) return NextResponse.json({ error: "Enter a valid access token" }, { status: 400 });
  const response = NextResponse.json({ signedIn: true });
  response.cookies.set("meshlink_access", token, { httpOnly: true, sameSite: "strict", secure: process.env.NODE_ENV === "production" && process.env.MESHLINK_HTTPS === "true", path: "/", maxAge: 60 * 60 * 8 });
  return response;
}
export async function DELETE() {
  const response = NextResponse.json({ signedIn: false });
  response.cookies.delete("meshlink_access");
  return response;
}

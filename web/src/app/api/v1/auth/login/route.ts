import { NextRequest, NextResponse } from "next/server";
import { CAMPUSES, DEMO_USERS, ROLE_PERMISSIONS } from "@/lib/college-store";

export async function POST(req: NextRequest) {
  try {
    const body = (await req.json()) as { username?: string; password?: string; campusCode?: string };
    const username = (body.username || "").trim().toLowerCase();
    const password = (body.password || "").trim();

    if (!username || !password) {
      return NextResponse.json({ message: "Username and password are required." }, { status: 400 });
    }

    // If external Spring Boot backend is enabled, proxy directly
    if (process.env.NEXT_PUBLIC_USE_EXTERNAL_BACKEND === "true" && process.env.NEXT_PUBLIC_API_BASE_URL) {
      const rawBase = process.env.NEXT_PUBLIC_API_BASE_URL.trim().replace(/\/+$/, "");
      const apiBase = /^https?:\/\//i.test(rawBase)
        ? rawBase
        : rawBase.includes(":")
        ? `http://${rawBase}`
        : rawBase.includes(".")
        ? `https://${rawBase}`
        : `https://${rawBase}.onrender.com`;
      const upstream = await fetch(`${apiBase}/api/v1/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });
      const text = await upstream.text();
      let data: Record<string, unknown>;
      try {
        data = text ? JSON.parse(text) : {};
      } catch {
        return NextResponse.json(
          { message: `Backend unavailable (HTTP ${upstream.status}). If on Render Free tier, wait ~30s and retry.` },
          { status: upstream.status >= 400 ? upstream.status : 502 }
        );
      }
      return NextResponse.json(data, { status: upstream.status });
    }

    const account = DEMO_USERS[username];
    const expectedDemoPass = process.env.DEMO_ACCOUNT_PASSWORD || "Merugu@2026";
    if (!account || password !== expectedDemoPass) {
      return NextResponse.json({ message: "Invalid username or password." }, { status: 401 });
    }

    const campus = CAMPUSES.find((c) => c.code === body.campusCode) || CAMPUSES[0];
    const targetRoute =
      account.portalType === "STUDENT" || account.portalType === "PARENT"
        ? "/portal/student"
        : account.portalType === "FACULTY"
        ? "/portal/faculty"
        : account.portalType === "AGENT"
        ? "/portal/agent"
        : "/dashboard";

    return NextResponse.json({
      accessToken: `demo-jwt-${account.role}-${campus.code}`,
      targetRoute,
      user: {
        ...account,
        username,
        campusCode: campus.code,
        campusName: campus.name,
        deploymentMode: campus.deploymentMode,
        permissions: ROLE_PERMISSIONS[account.role],
      },
    });
  } catch {
    return NextResponse.json({ message: "Login request failed" }, { status: 500 });
  }
}

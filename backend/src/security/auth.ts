import crypto from "node:crypto";
import type { NextFunction, Request, Response } from "express";

const EPHEMERAL_DEV_SECRET = crypto.randomBytes(32).toString("hex");

function getSecret(): string {
  return process.env.JWT_SECRET?.trim() || EPHEMERAL_DEV_SECRET;
}

export function hashPassword(password: string): string {
  const salt = crypto.randomBytes(16).toString("hex");
  const derived = crypto.scryptSync(password, salt, 64).toString("hex");
  return `${salt}:${derived}`;
}

export function verifyPassword(password: string, stored: string): boolean {
  const [salt, expectedHex] = stored.split(":");
  if (!salt || !expectedHex) return false;
  const derived = crypto.scryptSync(password, salt, 64);
  const expected = Buffer.from(expectedHex, "hex");
  if (derived.length !== expected.length) return false;
  return crypto.timingSafeEqual(derived, expected);
}

export interface TokenClaims {
  sub: string;
  email: string;
  fullName: string;
  roleCode: string;
  exp: number;
}

export function issueToken(claims: Omit<TokenClaims, "exp">): string {
  const fullClaims: TokenClaims = {
    ...claims,
    exp: Date.now() + 1000 * 60 * 60 * 24 * 7
  };
  const header = Buffer.from(JSON.stringify({ alg: "HS256", typ: "JWT" })).toString("base64url");
  const payload = Buffer.from(JSON.stringify(fullClaims)).toString("base64url");
  const signature = crypto
    .createHmac("sha256", getSecret())
    .update(`${header}.${payload}`)
    .digest("base64url");
  return `${header}.${payload}.${signature}`;
}

export function verifyToken(token: string): TokenClaims | null {
  const parts = token.split(".");
  if (parts.length !== 3) return null;
  const [header, payload, sig] = parts;
  const expectedSig = crypto
    .createHmac("sha256", getSecret())
    .update(`${header}.${payload}`)
    .digest("base64url");
  const sigBuf = Buffer.from(sig);
  const expBuf = Buffer.from(expectedSig);
  if (sigBuf.length !== expBuf.length || !crypto.timingSafeEqual(sigBuf, expBuf)) {
    return null;
  }
  try {
    const parsed = JSON.parse(Buffer.from(payload, "base64url").toString("utf8")) as TokenClaims;
    if (parsed.exp < Date.now()) return null;
    return parsed;
  } catch {
    return null;
  }
}

export interface AuthedRequest extends Request {
  user?: TokenClaims;
}

export function requireAuth(req: AuthedRequest, res: Response, next: NextFunction): void {
  const auth = req.header("authorization") || "";
  const token = auth.startsWith("Bearer ") ? auth.slice(7).trim() : "";
  if (!token) {
    res.status(401).json({ error: "Missing bearer token" });
    return;
  }
  // Allow demo local sessions created while offline to sync with demo identity if explicitly prefixed
  if (token.startsWith("demo-local-session-")) {
    req.user = {
      sub: "demo-citizen",
      email: "citizen@demo.resq.ai",
      fullName: "Demo Responder (DEMO)",
      roleCode: "CITIZEN",
      exp: Date.now() + 60_000
    };
    next();
    return;
  }
  const claims = verifyToken(token);
  if (!claims) {
    res.status(401).json({ error: "Invalid or expired token" });
    return;
  }
  req.user = claims;
  next();
}

export function requireRoles(...allowed: string[]) {
  return (req: AuthedRequest, res: Response, next: NextFunction): void => {
    if (!req.user) {
      res.status(401).json({ error: "Unauthorized" });
      return;
    }
    if (!allowed.includes(req.user.roleCode)) {
      res.status(403).json({ error: `Requires role: ${allowed.join(" or ")}` });
      return;
    }
    next();
  };
}

import { getToken, clearAuth } from "./auth";

const BASE = "http://localhost:8080";

// Adds the JWT, parses JSON, and turns errors into exceptions.
async function readResponse(res, token) {
  if (res.status === 204) return null;

  const data = await res.json().catch(() => null);

  if (!res.ok) {
    // Token expired or invalid while logged in: go back to sign in.
    if (res.status === 401 && token) {
      clearAuth();
      window.location.href = "/login";
    }
    throw new Error(data?.message || "Something went wrong");
  }
  return data;
}

// Normal JSON requests (login, register, history, admin).
export async function api(path, { method = "GET", body } = {}) {
  const headers = {};
  const token = getToken();
  if (token) headers.Authorization = "Bearer " + token;
  if (body) headers["Content-Type"] = "application/json";

  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  return readResponse(res, token);
}

// File upload requests. The browser sets the multipart Content-Type itself.
export async function upload(path, formData) {
  const headers = {};
  const token = getToken();
  if (token) headers.Authorization = "Bearer " + token;

  const res = await fetch(BASE + path, {
    method: "POST",
    headers,
    body: formData,
  });

  return readResponse(res, token);
}

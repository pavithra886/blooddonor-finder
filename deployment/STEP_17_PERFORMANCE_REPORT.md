# Step 17 — Performance & Load Testing Report

**Project:** Blood Donor Finder (`blooddonorfinder3`)  
**Scope:** Web bundle sizes, PHP API single-request & concurrent latencies, MySQL index/EXPLAIN analysis, and FastAPI AI service latency/memory.

---

## 1. Web Application Bundle Sizes (`web-app/npm run build`)

- Build time: `453ms` (`tsc -b && vite build`, 2315 modules transformed)
- Entry HTML: `dist/index.html` — `0.51 kB` (`0.33 kB` gzip)
- Main CSS: `dist/assets/index-BpAqBpif.css` — `108.16 kB` (`17.53 kB` gzip)
- Main JS bundle: `dist/assets/index-B_-ceSyv.js` — `372.92 kB` (`119.54 kB` gzip)
- Lazy-loaded route chunks:
  - `DashboardPage`: `17.97 kB` (`4.41 kB` gzip)
  - `AiBloodGuidePage`: `7.41 kB` (`2.81 kB` gzip)
  - `BloodRequestsPage`: `7.04 kB` (`2.46 kB` gzip)
  - `FindDonorsPage` (includes MapLibre GL): `1,104.04 kB` (`304.51 kB` gzip) — lazy-loaded only on `/find-donors`.

---

## 2. Single-Request API & FastAPI Latencies

| Service / Endpoint | HTTP Status | Latency (ms) | Notes |
|---|---:|---:|---|
| FastAPI `GET /health` | `200` | `36.0` | `model_loaded: true` |
| FastAPI `GET /metrics` | `200` | `13.0` | `GradientBoostingClassifier` metrics |
| PHP `GET /me` | `200` | `27.0` | Authenticated user profile |
| PHP `GET /me/dashboard` | `200` | `12.6` | Recipient dashboard aggregation |
| PHP `GET /blood-banks` | `200` | `50.4` | Facilities list |
| PHP `GET /compatibility/O+` | `200` | `23.9` | Blood compatibility matrix |
| PHP `GET /donors/search` | `200` | `31.7` | Geo + blood group search |
| PHP `POST /ai/chat` | `200` | `3566.4` | End-to-end PHP -> FastAPI FAISS RAG -> Gemini response |

**FastAPI Process Memory (`Get-Process python*`):** `295.36 MB` (uvicorn worker PID 11736, includes SentenceTransformer + FAISS index + scikit-learn model) + `2.53 MB` (launcher PID 6420).

---

## 3. Controlled Concurrent Load Test (`curl_multi`, Synthetic/Temp Account)

| Endpoint | Concurrency | Success | Wall Time (ms) | Min (ms) | Avg (ms) | p95 (ms) | Max (ms) |
|---|---:|---:|---:|---:|---:|---:|---:|
| `GET /blood-banks` | 5 | 5/5 | 33.8 | 17.0 | 27.2 | 33.2 | 33.2 |
| `GET /blood-banks` | 10 | 10/10 | 54.1 | 20.5 | 36.4 | 52.7 | 52.7 |
| `GET /blood-banks` | 25 | 25/25 | 74.7 | 19.2 | 41.1 | 52.1 | 72.5 |
| `GET /compatibility/O+` | 5 | 5/5 | 31.7 | 12.7 | 16.5 | 31.2 | 31.2 |
| `GET /compatibility/O+` | 10 | 10/10 | 30.9 | 16.6 | 18.2 | 30.1 | 30.1 |
| `GET /compatibility/O+` | 25 | 25/25 | 41.8 | 20.3 | 31.2 | 39.3 | 40.9 |
| `GET /donors/search` | 5 | 5/5 | 34.6 | 11.9 | 16.6 | 34.3 | 34.3 |
| `GET /donors/search` | 10 | 10/10 | 31.9 | 17.7 | 20.7 | 31.5 | 31.5 |
| `GET /donors/search` | 25 | 25/25 | 60.0 | 19.7 | 32.8 | 58.4 | 59.9 |

---

## 4. MySQL Index & Query Plan Inspection

- `donors` indexes: `PRIMARY(donor_id)`, `UNIQUE(user_id)`, `idx_donors_bg_avail(blood_group, availability_status)`, `idx_donors_loc(latitude, longitude)`.
- `blood_requests` indexes: `PRIMARY(id)`, `UNIQUE(request_code)`, `recipient_id`, `hospital_id`, `accepted_donor_id`, `idx_requests_blood_group`, `idx_requests_status`, `idx_requests_urgency`, `idx_requests_coords(lat, lng)`, `idx_requests_created_at`.
- `EXPLAIN` on `donors JOIN users`: joins `users` via `eq_ref` (`PRIMARY`, `rows=1`). With only 4 donor rows locally, MySQL's optimizer chooses a table scan (`ALL`, `rows=4`) over `idx_donors_bg_avail` (standard cost-based behavior for tiny tables; composite indexes are in place for larger datasets).

---

## 5. Step 17 Conclusion

All core API endpoints sustained 25 concurrent requests with 100% HTTP `200` responses and `p95` under `59 ms`. Web bundle splitting isolates MapLibre GL (`FindDonorsPage`) from the `119.54 kB` gzipped entry shell.

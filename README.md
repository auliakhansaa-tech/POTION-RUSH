# Potion Rush

A time-management game about an alchemist and their potion shop.
Final project for Object Oriented Programming (ENCE603010), Universitas Indonesia.

## Team
- Aulia Khansaa Setiawan – Core game
- Chinthya Rahma Qurrota Aini – Adventurer system
- Gabriella Priscillia Agustin – Brewing, discard mechanic, player account & online backend
- Alicia – UI and data

## Tech
- **Game Client**: Java 17+ · libGDX (Desktop `lwjgl3` & Web `teavm`) · Gradle
- **Online Backend**: Java 17 · Spring Boot · Spring Data JPA · PostgreSQL (NeonDB) / H2 (local)

## Running the Game

```powershell
# Run all core JUnit tests
.\gradlew core:test

# Play on Desktop
.\gradlew lwjgl3:run

# Play in Browser (open http://localhost:8080)
.\gradlew teavm:run
```

## Running the Backend (Login, Auto-Save, & Leaderboard)

```powershell
cd backend

# Run backend tests
.\gradlew test

# Start backend server on http://localhost:8081
.\gradlew bootRun
```

> **Catatan**: Backend berjalan di port `8081` secara default agar tidak bentrok dengan `teavm:run` di port `8080`. Setelah backend di-deploy secara online (misal di Render + NeonDB), ganti `DEFAULT_BASE_URL` di `core/src/main/java/com/potionrush/network/BackendClient.java` ke URL server online kamu.

### API Endpoints
- `GET /api/health` – Cek status server
- `POST /api/auth/register` – Daftar akun baru (username unik, min 4 karakter tanpa spasi)
- `POST /api/auth/login` – Login dan muat progress tersimpan
- `POST /api/progress/save` – Auto-save progress & update rekor leaderboard setelah menyelesaikan hari
- `POST /api/progress/clear` – Hapus save aktif saat Game Over (rekor leaderboard tetap tersimpan)
- `GET /api/progress/{username}` – Ambil data progress pemain
- `GET /api/leaderboard?limit=10` – Leaderboard diurutkan berdasarkan `highestDay DESC`, lalu `highestDayCoins DESC`

Import file `backend/PotionRush-Postman-Collection.json` ke Postman untuk langsung menguji semua endpoint.

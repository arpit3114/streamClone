# Streamlix — Netflix-Style Streaming UI Clone

A full-stack streaming platform clone built project.

- **Frontend:** React 18 + Vite + Tailwind CSS — hero banner, horizontally scrolling
  category rows, movie detail modal, search, and a personal "My List" (watchlist).
- **Backend:** Java 17 + Spring Boot 3 + Spring Security — JWT authentication,
  REST API, JPA/Hibernate with an in-memory H2 database seeded with demo movies.

> Branded "Streamlix" rather than "Netflix" to keep it clearly your own project —
> the UI/UX pattern (hero + rows + modal + watchlist) is what a resume reviewer
> is actually evaluating. Rename it back if you like; just swap the string in
> `frontend/src/components/Navbar.jsx`, `Login.jsx`, and `Signup.jsx`.

## Features

- Register / log in with a JWT-secured Spring Boot API (passwords hashed with BCrypt)
- Browse movies grouped into rows by category (Trending, Action, Comedy, Horror, Sci-Fi, Drama, Romance)
- Featured hero banner with Play / More Info
- Click any poster to open a detail modal (synopsis, rating, year, runtime, genre)
- Add / remove titles from a personal watchlist ("My List"), persisted per user in the DB
- Live search across titles and genres
- **AI-powered recommendations** — describe what you're in the mood for in plain English (e.g. "something like Inception but under two hours") and Claude picks matching titles from the catalog
- Fully responsive layout, horizontal-scroll rows with hover arrows, smooth transitions

## Project structure

```
netflix-clone/
├── backend/     Spring Boot REST API (Java 17, Maven)
└── frontend/    React + Vite + Tailwind CSS SPA
```

## Database

```
backend/db/init/
├── 01-schema.sql   CREATE TABLE for users, movies, watchlist + indexes
└── 02-seed.sql     INSERT statements for the 63 demo movies
```

**Schema:**

```
users                     movies
────────                  ─────────────────
id          BIGSERIAL PK  id               BIGSERIAL PK
username    VARCHAR UNIQUE title           VARCHAR
email       VARCHAR UNIQUE description     VARCHAR
password    VARCHAR        poster_url      VARCHAR
                            backdrop_url    VARCHAR
                            video_url       VARCHAR
watchlist (join table)     category        VARCHAR
────────────────────       genre           VARCHAR
user_id  FK → users.id     release_year    INTEGER
movie_id FK → movies.id    rating          DOUBLE PRECISION
PK (user_id, movie_id)     duration        INTEGER
                            maturity_rating VARCHAR
                            featured        BOOLEAN
```

`users` ↔ `movies` is many-to-many through `watchlist`, with `ON DELETE CASCADE`
so removing a user or a movie cleans up its watchlist rows automatically.
Indexes exist on `movies.category`, `movies.genre`, `movies.featured`, and
`watchlist.user_id` — the columns the API actually filters/joins on.

These scripts are the source of truth when running against **PostgreSQL** —
run them yourself with `psql` (see the Postgres setup steps below) to create
the schema and load the seed data.

When running against **H2** instead, Hibernate auto-creates the schema from the
JPA entities and `DataSeeder.java` (a Spring `CommandLineRunner`, `@Profile("h2")`)
inserts the same 63 movies in code — useful for a quick demo with zero setup,
but the SQL scripts above are the ones worth showing off since they're
explicit, reviewable, and not regenerated from Java on every run.

## Running the backend

Requires Java 17+ and Maven. Two datasource profiles are available — pick one.

### Option A: H2 in-memory (zero setup, default)

```bash
cd backend
mvn spring-boot:run
```

Runs with `spring.profiles.active=h2`. Data resets every restart and is seeded
fresh each time — good for quick demos, but not for persistence.

### Option B: PostgreSQL (production-style)

Requires a local PostgreSQL install (Postgres.app, `brew install postgresql`,
`apt install postgresql`, or the Windows installer all work).

1. Create the database and user:

   ```bash
   psql -U postgres
   ```
   ```sql
   CREATE DATABASE netflixdb;
   CREATE USER netflix_user WITH ENCRYPTED PASSWORD 'netflix_pass';
   GRANT ALL PRIVILEGES ON DATABASE netflixdb TO netflix_user;
   \q
   ```

2. Load the schema and seed data:

   ```bash
   cd backend
   psql -U netflix_user -d netflixdb -f db/init/01-schema.sql
   psql -U netflix_user -d netflixdb -f db/init/02-seed.sql
   ```

3. Run the backend with the `postgres` profile active:

   ```bash
   SPRING_PROFILES_ACTIVE=postgres mvn spring-boot:run
   ```

   (Windows PowerShell: `$env:SPRING_PROFILES_ACTIVE="postgres"; mvn spring-boot:run`)

Data now persists across restarts. If you ever want a clean slate, drop and
recreate the database and re-run step 2.

### Config via environment variables

Both profiles read from environment variables with sensible local defaults, so
the same jar can run in different environments (see `application.yml`,
`application-h2.yml`, `application-postgres.yml`):

| Variable                  | Used by  | Default                                       |
|---------------------------|----------|-----------------------------------------------|
| `SPRING_PROFILES_ACTIVE`  | both     | `h2`                                          |
| `DB_URL`                  | postgres | `jdbc:postgresql://localhost:5432/netflixdb`  |
| `DB_USERNAME`             | postgres | `netflix_user`                                |
| `DB_PASSWORD`             | postgres | `netflix_pass`                                |
| `DDL_AUTO`                | postgres | `update`                                      |
| `JWT_SECRET`              | both     | dev placeholder — **override in production**  |
| `CORS_ALLOWED_ORIGINS`    | both     | `http://localhost:5173,http://localhost:3000` |

For a real deployment, set `DDL_AUTO=validate` and manage schema changes with a
migration tool like Flyway or Liquibase instead of Hibernate auto-DDL.

The API starts on **http://localhost:8080** either way. With the H2 profile,
the H2 console is available at http://localhost:8080/h2-console
(JDBC URL: `jdbc:h2:mem:netflixdb`, user `sa`, empty password).

With H2, `DataSeeder` seeds ~63 demo movies fresh on every run. With Postgres,
the same 63 movies come from `db/init/02-seed.sql` (step 2 above) and persist
across restarts. Posters/backdrops are placeholder images from picsum.photos —
swap in real assets or a TMDB API integration for production use.

### Key endpoints

| Method | Endpoint                   | Auth | Description                           |
|--------|----------------------------|------|---------------------------------------|
| POST   | `/api/auth/register`       | No   | Create an account, returns a JWT      |
| POST   | `/api/auth/login`          | No   | Log in, returns a JWT                 |
| GET    | `/api/movies`              | No   | All movies grouped by category        |
| GET    | `/api/movies/featured`     | No   | Movies flagged for the hero banner    |
| GET    | `/api/movies/{id}`         | No   | Single movie detail                   |
| GET    | `/api/movies/search?q=`    | No   | Search by title or genre              |
| GET    | `/api/watchlist`           | Yes  | Current user's watchlist              |
| POST   | `/api/watchlist/{movieId}` | Yes  | Add a movie to the watchlist          |
| DELETE | `/api/watchlist/{movieId}` | Yes  | Remove a movie from the watchlist     |
| POST   | `/api/ai/recommend`        | No   | Natural-language recommendations (Claude) |

Send the JWT as `Authorization: Bearer <token>` on authenticated requests.

## AI Concierge setup

The "Ask the AI Concierge" search on the home page calls the Anthropic API
server-side. To enable it:

1. Get an API key from [console.anthropic.com](https://console.anthropic.com)
2. Set it as an environment variable before starting the backend:

   ```bash
   export ANTHROPIC_API_KEY=sk-ant-...
   mvn spring-boot:run
   ```

   (Windows PowerShell: `$env:ANTHROPIC_API_KEY="sk-ant-..."`)

Without a key set, the feature fails gracefully — the UI shows a message
explaining it isn't configured, and the rest of the app works normally.

**How it works:** `AnthropicRecommendationService` builds a system prompt
containing the full movie catalog (title, genre, year, description), sends
the user's natural-language request to Claude, and requires the model to
respond with strict JSON naming only titles that exist in the catalog. The
service then looks up those titles and returns full movie details — so
Claude is doing the matching/reasoning, but the actual data returned always
comes from your database, never from the model's imagination.

Configurable via `application.yml` / env vars: `ANTHROPIC_API_KEY` (required),
`ANTHROPIC_MODEL` (defaults to `claude-sonnet-4-5` — check
[docs.anthropic.com](https://docs.claude.com/en/docs/about-claude/models) for
current model names if this becomes outdated).

## Running the frontend

Requires Node.js 18+.

```bash
cd frontend
npm install
npm run dev
```

Opens on **http://localhost:5173** and talks to the backend at `http://localhost:8080`
by default. To point at a different API URL, create `frontend/.env`:

```
VITE_API_URL=http://localhost:8080
```

- The backend demonstrates: layered architecture (controller/service/repository),
  Spring Security with a custom JWT filter, DTO mapping (entities are never
  exposed directly), BCrypt password hashing, and a `CommandLineRunner` data seeder.
- The frontend demonstrates: React Context for auth state, protected routes,
  an Axios instance with a request interceptor for auth headers, componentized
  UI (Navbar/Hero/MovieRow/MovieCard/Modal), and Tailwind-based responsive design.
- The AI concierge demonstrates: server-side third-party LLM API integration
  (no API key ever touches the frontend), prompt construction grounded in real
  application data to prevent hallucinated recommendations, and defensive
  parsing of a model response that's expected but not guaranteed to be
  well-formed JSON.
- Things you could add to extend it further: pagination, video playback (HTML5
  `<video>` or HLS.js against real clips), user profiles/avatars, ratings/reviews,
  a "Continue Watching" row backed by playback progress, and a Postgres/MySQL
  datasource in place of H2 for persistence beyond a single run.

# AI Document Summarizer

Full‑stack app that summarizes PDF/TXT files using OpenAI.

## Stack
- Frontend: React + Vite
- Backend: Spring Boot (Java 17)
- DB: PostgreSQL
- AI: OpenAI GPT model

## Prereqs
- Java 17
- Maven
- Node.js + npm
- Docker Desktop (for Postgres easiest)
- OpenAI API key

## Quick start (Docker Postgres, backend on host)
```powershell
# in project root
docker compose up -d postgres

# set password (once)
docker compose exec postgres psql -U postgres -c "ALTER USER postgres WITH PASSWORD 'postgres';"
docker compose exec postgres psql -U postgres -c "CREATE DATABASE document_summarizer;"

# backend
cd backend
$env:OPENAI_API_KEY="sk-...your-key..."
java -jar target\ai-document-summarizer-1.0.0.jar --spring.datasource.url=jdbc:postgresql://localhost:5432/document_summarizer --spring.datasource.username=postgres --spring.datasource.password=postgres

# frontend (new shell)
cd frontend
npm install
npm run dev
```
Open http://localhost:5173 and upload a PDF/TXT.

## API
- `POST /api/upload` (multipart form-data, key `file`) -> section summaries + final summary.

## Notes
- Max upload size: 25MB
- Supported types: PDF, TXT
- Chunking with overlap; retry logic on OpenAI calls.


# SmartBiz — AI-Powered Business Management Suite for SMEs

SmartBiz is a modern ERP-lite platform for small and medium business owners to manage sales, customers, suppliers, inventory, invoicing, and daily finances — enhanced with OpenAI-powered business insights, email drafting, invoice summaries, and marketing post generation.

## Architecture & Monorepo Structure

```text
smartbiz/
├── backend/            # Spring Boot 3 (Java 21) REST API + JWT + MySQL + OpenAI
├── web/                # React (JavaScript + Vite + MUI) — Business Owner & Admin Panel
├── mobile/             # React Native (Expo + JavaScript) — On-the-go Inventory, Sales & AI Chat
└── docker-compose.yml  # Local MySQL 8 database
```

## Tech Stack

- **Backend:** Java 21, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL 8
- **Web Frontend:** React (JavaScript), Vite, Material UI (MUI), Recharts
- **Mobile App:** React Native (Expo, JavaScript)
- **AI Integration:** OpenAI API (Natural Language Insights, Email Composer, Invoice Summary, Social Media Posts)
- **Deployment:** Docker, Nginx, AWS EC2 with Custom Domain & HTTPS

## Local Development Quick Start

1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Start MySQL 8 via Docker:
   ```bash
   docker compose up -d
   ```
3. Run the Spring Boot backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. Verify health endpoint:
   ```bash
   curl http://localhost:8080/api/health
   ```

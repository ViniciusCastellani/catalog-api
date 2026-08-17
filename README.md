# Catalog API

The backend for **Catalog Editor**, a canvas-based tool for building product catalogs — built for a family member's 3D-printed object sales business, now live in production.

Built with Java 17 and Spring Boot, it powers authentication, catalog/element persistence, image uploads, and password recovery for [`catalog-frontend`](https://github.com/ViniciusCastellani/catalog-frontend).

**Live:** [catalog-frontend-two.vercel.app](https://catalog-frontend-two.vercel.app) · API hosted on Render · Images hosted on Supabase Storage

---

## Highlights

- **JWT authentication** with rate-limited endpoints and password recovery over SMTP
- **Flexible catalog model** — each catalog is a page of freely positioned, resizable text and image elements (position, size, color, font, stroke), stored as a map for O(1) element lookups/updates
- **Image pipeline to Supabase Storage** — uploads go straight from the API to a Supabase bucket and return a public URL, ready to drop into the canvas
- **Rate limiting with Bucket4j** protecting every authenticated endpoint against abuse
- **Global exception handling** for consistent JSON error responses across the API

## Tech Stack

- Java 17 + Spring Boot 3.4.1
- Spring Web, Spring Security, Spring Validation
- MongoDB (Spring Data MongoDB)
- JWT (`java-jwt`, Auth0)
- Bucket4j (rate limiting)
- Spring Mail (SMTP)
- Supabase Storage (image/avatar uploads)
- Deployed on Render

## Prerequisites

- JDK 17+
- A local MongoDB instance (or a MongoDB Atlas connection string)
- A Supabase account (Storage bucket) if you plan to upload images
- An SMTP server (Gmail, Mailtrap, etc.) if you want to enable password recovery emails

## Configuration

The project loads the environment variables listed below (see `application.properties`). Create a `.env` file in the project root (the project uses `dotenv-java`) or export the variables in your shell:

```env
PORT=8080
MONGODB_URI=mongodb://localhost:27017/catalog-api
JWT_SECRET=a-long-random-secret-key
CORS_ALLOWED_ORIGINS=http://localhost:3000

SUPABASE_URL=https://YOUR_PROJECT.supabase.co
SUPABASE_KEY=your-service-role-or-anon-key

SMTP_HOST=smtp.example.com
SMTP_PORT=587
SMTP_USERNAME=your-username
SMTP_PASSWORD=your-password
MAIL_FROM=no-reply@catalog-api.com
FRONTEND_RESET_PASSWORD_URL=http://localhost:3000/reset-password.html
```

> `JWT_SECRET` and `MONGODB_URI` are required for the application to start. The remaining variables have default values or are only required if you intend to use image uploads or email functionality.

## Running Locally

```bash
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080` (or the port specified by `PORT`).

## Authentication

- Logging in (`POST /api/auth/login`) returns a JWT valid for **2 hours**, signed with `JWT_SECRET`.
- Include the token in protected requests using the `Authorization` header:

```text
Authorization: Bearer <token>
```

- If the token is expired or invalid, protected endpoints return **401 Unauthorized**. The frontend clears the current session and redirects the user to the login page.

## API Endpoints

### Authentication (`/api/auth`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Create a new account |
| POST | `/login` | Authenticate and return a JWT |
| POST | `/forgot-password` | Send a password reset email |
| POST | `/reset-password` | Set a new password using the email token |

### Users (`/api/users`) — Authentication Required

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/me` | Get the authenticated user's profile |
| PUT | `/profile` | Update profile information |
| PUT | `/update-password` | Change the account password |
| DELETE | `/delete-account` | Delete the account |

### Catalogs (`/api/catalogues`) — Authentication Required

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/` | Create a catalog |
| GET | `/` | List the authenticated user's catalogs |
| GET | `/{id}` | Retrieve a catalog by ID |
| PUT | `/{id}` | Update the catalog title or page configuration |
| DELETE | `/{id}` | Delete a catalog |
| POST | `/{catalogueId}/elements` | Add a text or image element |
| PUT | `/{catalogueId}/elements/{elementId}` | Update an element |
| DELETE | `/{catalogueId}/elements/{elementId}` | Remove an element |

### Uploads (`/api/uploads`) — Authentication Required

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/` | Upload an image (`multipart/form-data`) to Supabase Storage and return its public URL |

### Health Check

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Basic health check |

## Rate Limiting

All endpoints except those under `/api/auth` are limited to **10 requests per minute per IP address** using Bucket4j.

If the limit is exceeded, the API returns **429 Too Many Requests** with a JSON error message.

## CORS

Allowed origins are configured through `CORS_ALLOWED_ORIGINS` (comma-separated if multiple origins are needed). In production this is set to `https://catalog-frontend-two.vercel.app`.

## Running Tests

```bash
./mvnw test
```

## Related

- [`catalog-frontend`](https://github.com/ViniciusCastellani/catalog-frontend) — the drag-and-drop editor that consumes this API

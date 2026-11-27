# Student Opportunity Tracker

A demo-ready full-stack portal for the VISION2WEB Full Stack Web Development Hackathon 2026. Administrators publish internships, workshops, hackathons, certifications, and competitions. Students browse, search, filter, bookmark, and track applications from a personal dashboard.

## Problem statement

Campus opportunities are scattered across emails, posters, and chat groups. Students miss deadlines and lose track of applications. This portal aggregates opportunities in one place, with admin-managed listings and student-side tracking.

## Features

- Simple role-based login (Student / Admin)
- Opportunity catalog with search, type, skill, and deadline filters
- Opportunity details, bookmarking, and application tracking
- Application statuses: Interested, Applied, Shortlisted, Completed
- Student dashboard with counts, closing-soon items, and upcoming deadlines
- Admin create / edit / delete with confirmation
- Days-remaining and urgency badges
- Loading, empty, and error states

## Tech stack

- Frontend: React, Vite, JavaScript, React Router, Axios, CSS
- Backend: Java, Spring Boot, Spring Web, Spring Data JPA, Hibernate
- Database: H2 file database by default (no separate database server required)
- API: REST

## Architecture

```
Frontend (Vite, http://localhost:5173)
        |
        | REST / Axios (local API on port 8081)
        v
Backend (Spring Boot, http://localhost:8081/api)
        |
        | JPA / Hibernate
        v
H2 (Backend/data/opportunity_tracker)
```

The backend owns validation, persistence, and demo seed data. The frontend stores the logged-in user in `localStorage` as `currentUser` (no JWT).

## Database schema

### users
`id`, `name`, `email` (unique), `password`, `role` (`STUDENT` | `ADMIN`)

### opportunities
`id`, `title`, `organization`, `description`, `type`, `skills`, `deadline`, `application_link`

Types: `INTERNSHIP`, `WORKSHOP`, `HACKATHON`, `CERTIFICATION`, `COMPETITION`

### bookmarks
`id`, `user_id`, `opportunity_id` (unique pair)

### applications
`id`, `user_id`, `opportunity_id` (unique pair), `status`

Statuses: `INTERESTED`, `APPLIED`, `SHORTLISTED`, `COMPLETED`

## API endpoints

### Auth / users
- `POST /api/auth/login`
- `GET /api/users/{id}`

### Opportunities
- `GET /api/opportunities` (optional `type`, `skill`, `deadline`, `keyword`)
- `GET /api/opportunities/{id}`
- `POST /api/opportunities`
- `PUT /api/opportunities/{id}`
- `DELETE /api/opportunities/{id}`
- `GET /api/opportunities/search?keyword=`
- `GET /api/opportunities/filter?type=&skill=&deadline=`

Deadline filter values: `ALL`, `NEXT_7_DAYS`, `NEXT_30_DAYS`, `LATER`, `EXPIRED`

### Bookmarks
- `POST /api/bookmarks`
- `GET /api/bookmarks/user/{userId}`
- `DELETE /api/bookmarks/{id}`
- `GET /api/bookmarks/check?userId=&opportunityId=`

### Applications
- `POST /api/applications`
- `GET /api/applications/user/{userId}`
- `PUT /api/applications/{id}/status?status=`
- `DELETE /api/applications/{id}`
- `GET /api/applications/check?userId=&opportunityId=`

### Dashboard
- `GET /api/dashboard/{userId}`

CORS is enabled for local Vite addresses on `localhost` and `127.0.0.1` (ports 5173 and 5174).

## Setup instructions

### Database

The default is a file-backed H2 database at `Backend/data/opportunity_tracker`, created automatically. It keeps data across restarts and is ignored by Git. No MySQL installation or configuration is needed for local development.

To use a different database, set Spring datasource properties through environment variables or an active Spring profile.

### Backend

```bash
cd Backend
mvn spring-boot:run
```

The API starts at `http://127.0.0.1:8081`.

On first run with an empty database, demo users and 10 sample opportunities are inserted. They are not duplicated on later restarts.

### Frontend

```bash
cd Frontend
npm install
npm run dev
```

Open the printed Vite URL (usually `http://localhost:5173`, or `5174` if 5173 is busy). The frontend sends API requests to the local backend; set `VITE_API_BASE_URL` if using a different API address.

## Demo credentials

| Role    | Email              | Password |
|---------|--------------------|----------|
| Student | student@gmail.com  | 1234     |
| Admin   | admin@gmail.com    | admin123 |

## Sample workflow

1. Open the application.
2. Login as `student@gmail.com` / `1234`.
3. Review dashboard stats and upcoming deadlines.
4. Click **Explore Opportunities**.
5. Search `Java`.
6. Filter type to Internship.
7. Open an opportunity.
8. Bookmark it.
9. Mark as Interested.
10. Change status to Applied.
11. Open Applications and confirm **Applied**.
12. Open Dashboard and confirm updated counts.
13. Logout.
14. Login as `admin@gmail.com` / `admin123`.
15. Review the admin dashboard.
16. Add a new opportunity.
17. Save.
18. Logout.
19. Login as the student again.
20. Confirm the new opportunity appears in the list.

## Future improvements

- Stronger authentication (hashed passwords, sessions or JWT)
- Student skill profile and an optional **AI Opportunity Match** recommendation (not included in this core build)
- Email deadline reminders
- Pagination and admin analytics

The core product is designed to work fully without any LLM or external AI API.

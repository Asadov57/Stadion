---
title: School Stadium Booking System
emoji: ⚽
colorFrom: green
colorTo: blue
sdk: docker
app_port: 7860
pinned: false
---

# School Stadium Booking and Management System

A full-stack web app built with Java 21, Spring Boot 3, PostgreSQL (plus a backup H2 profile), HTML5, CSS3, and plain Vanilla JavaScript.

## Main Features
- **Hourly Time Slots (09:00 – 17:00):** 8 one-hour slots. Only 1 student can book each slot.
- **One Slot Per Student:** If the same student tries to book a second slot, the system automatically rejects it.
- **School Email Check:** Only `@std.beu.edu.az` school emails are allowed.
- **Teacher / Admin Approval:** Both new bookings and cancel requests (with a message from the student) must be approved by the teacher.
- **Block Students / Emails:** The admin can block any student or email so they cannot book again, and unblock them later.
- **Stadium Status:** Live switch between `Open`, `Under Maintenance`, and `Closed`.
- **Clean Design:** Light/Dark theme, mobile-friendly layout, and sidebar menu.

## Run Locally

1. Copy `application-local.properties.example` to `application-local.properties` and enter your PostgreSQL and Admin details (`application-local.properties` is ignored by Git).
2. Create a PostgreSQL database (the tables are created automatically).
3. Build and run:
   ```powershell
   mvn clean package
   java -jar target\school-stadium-reservation-1.0.0.jar
   ```
   *(Or double-click `start.bat` on Windows)*

4. Open in your browser:
   - Main page: `http://localhost:8080`
   - Admin login: `http://localhost:8080/#admin`

## Deploy Online (Render.com + Neon.tech)
1. Create a free PostgreSQL database on [Neon.tech](https://neon.tech) and copy the `Connection string` (`postgresql://...`).
2. Create a free Docker **Web Service** on [Render.com](https://render.com) connected to this GitHub repository (`Health Check Path: /api/health`).
3. Add 3 **Environment Variables**:
   - `DATABASE_URL` = your Neon.tech connection string
   - `ADMIN_USERNAME` = your admin username
   - `ADMIN_PASSWORD` = your admin password
4. Click **Deploy Web Service** — your live `https://...onrender.com` website will be ready in a few minutes.

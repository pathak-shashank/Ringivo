# Ringivo Production Readiness Plan

Goal: take Ringivo from local MVP to a low-cost production deployment with working domain, WhatsApp, IVR, and managed database.

## Lowest-Cost Stack

- Frontend: Cloudflare Pages free tier.
- DNS/SSL: Cloudflare free plan.
- Backend: Render Web Service. Free is acceptable for testing, but use a small paid instance for real webhooks because free services can sleep.
- Database: Neon Postgres free tier for MVP/testing. Upgrade once real clinics depend on it.
- WhatsApp: Meta WhatsApp Cloud API. Message charges apply.
- IVR/missed calls: Exotel or similar provider. Phone numbers and calls are paid.

## Step 1: Put Domain On Cloudflare

1. Add your domain to Cloudflare.
2. Change nameservers at your registrar to Cloudflare nameservers.
3. Create DNS records:
   - `app.yourdomain.com` for the frontend.
   - `api.yourdomain.com` for the backend.
4. Keep SSL mode as `Full`.

## Step 2: Deploy Database

1. Create a Neon Postgres project.
2. Copy the connection string.
3. Configure backend environment variables:
   ```env
   DATABASE_URL=...
   DB_USERNAME=...
   DB_PASSWORD=...
   ```
4. Ensure Flyway migrations run on backend startup.
5. For MVP, use manual `pg_dump` backups. Before real clinics depend on the system, add automated backups.

Do not use local Docker Postgres for production.

## Step 3: Deploy Backend

Recommended first host: Render.

1. Create a new Render Web Service from the GitHub repo.
2. Set root directory:
   ```text
   backend
   ```
3. Set build command:
   ```bash
   mvn clean package -DskipTests
   ```
4. Set start command:
   ```bash
   java -jar target/ringivo-backend-0.1.0.jar
   ```
5. Add environment variables:
   ```env
   SPRING_PROFILES_ACTIVE=prod
   DATABASE_URL=...
   DB_USERNAME=...
   DB_PASSWORD=...
   JWT_SECRET=very-long-random-secret
   CORS_ALLOWED_ORIGINS=https://app.yourdomain.com
   RINGIVO_WHATSAPP_ENABLED=false
   RINGIVO_EXOTEL_ENABLED=false
   ```
6. Add backend custom domain:
   ```text
   api.yourdomain.com
   ```

Use a paid backend instance before enabling real WhatsApp and IVR webhooks.

## Step 4: Deploy Frontend

Recommended first host: Cloudflare Pages.

1. Connect Cloudflare Pages to the GitHub repo.
2. Set root directory:
   ```text
   frontend
   ```
3. Set build command:
   ```bash
   npm run build
   ```
4. Set output directory:
   ```text
   dist
   ```
5. Add environment variable:
   ```env
   VITE_API_BASE_URL=https://api.yourdomain.com
   ```
6. Add frontend custom domain:
   ```text
   app.yourdomain.com
   ```

## Step 5: WhatsApp Production Setup

1. Create a Meta Business account.
2. Create a Meta Developer app.
3. Add the WhatsApp product.
4. Add and verify the clinic/business phone number.
5. Generate a permanent access token using a Meta System User.
6. Configure webhook callback:
   ```text
   https://api.yourdomain.com/api/webhooks/whatsapp
   ```
7. Set the verify token to match backend configuration.
8. Subscribe to WhatsApp message events.
9. Configure backend environment variables:
   ```env
   RINGIVO_WHATSAPP_ENABLED=true
   WHATSAPP_ACCESS_TOKEN=...
   WHATSAPP_PHONE_NUMBER_ID=...
   WHATSAPP_VERIFY_TOKEN=...
   WHATSAPP_BUSINESS_ACCOUNT_ID=...
   ```
10. Create and approve WhatsApp templates for:
    - missed call recovery
    - appointment confirmation
    - appointment reminder
    - review request

Ringivo stores WhatsApp credentials per clinic in `clinic_whatsapp_settings`. For production, configure each clinic from Settings -> WhatsApp Cloud API:

- WhatsApp phone number
- Meta Phone Number ID
- WhatsApp Business Account ID
- access token
- status `CONNECTED`
- enabled `true`

Inbound webhooks are matched to clinics by Meta `phone_number_id` first, then by WhatsApp number as a fallback. Outbound messages use the clinic-specific credentials when present. If a clinic has no enabled credentials, the app falls back to the global demo WhatsApp environment variables and simulated sends when global WhatsApp is disabled.

Clinic-specific access tokens are encrypted at rest using the production `JWT_SECRET` as key material. Use a strong stable `JWT_SECRET` before saving production tokens.

## Step 6: IVR And Missed Call Setup

Use Exotel or another telephony provider only when needed, because numbers and calls cost money.

1. Buy or activate a virtual number.
2. Configure missed-call webhook:
   ```text
   POST https://api.yourdomain.com/api/webhooks/missed-call
   ```
3. Configure IVR webhook:
   ```text
   POST https://api.yourdomain.com/api/webhooks/ivr
   ```
4. Configure backend environment variables:
   ```env
   RINGIVO_EXOTEL_ENABLED=true
   EXOTEL_ACCOUNT_SID=...
   EXOTEL_API_KEY=...
   EXOTEL_API_TOKEN=...
   EXOTEL_SUBDOMAIN=...
   ```
5. Test that:
   - missed call creates a missed call record
   - WhatsApp recovery message sends
   - conversation appears in Conversation Center
   - IVR digit selection logs correctly

## Step 7: Before Real Clinics

Complete these before onboarding production clinics:

1. Change all demo passwords.
2. Use a strong production `JWT_SECRET`.
3. Disable sample data in production.
4. Lock CORS to the frontend domain only.
5. Expose only `/actuator/health` publicly.
6. Add database backups.
7. Add basic logging and monitoring.
8. Add error tracking when budget allows.
9. Run a full manual production flow:
   - register clinic
   - create patient
   - book appointment
   - receive WhatsApp inbound message
   - trigger missed call recovery
   - record IVR selection
   - verify Conversation Center history
   - verify patient timeline

## Recommended Budget Path

Testing phase:

- Cloudflare Pages: free
- Cloudflare DNS/SSL: free
- Neon Postgres: free
- Render backend: free

Live MVP:

- Cloudflare Pages/DNS/SSL: free
- Backend: small paid Render instance
- Database: Neon free initially, then paid when backup/availability requirements increase
- WhatsApp: pay per usage
- Exotel/telephony: pay per usage

Immediate next step: deploy the backend to Render, deploy the frontend to Cloudflare Pages, and connect `api.yourdomain.com` and `app.yourdomain.com`.

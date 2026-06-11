# Ringivo Project Context

## Project Overview

Ringivo is a SaaS platform for clinics that automates patient communication, appointment booking, missed-call recovery, WhatsApp interactions, IVR workflows, reminders, and review collection.

The application is being built incrementally.

Current goal is to create a production-grade multi-tenant SaaS platform.

---

# Vision

Ringivo helps clinics:

* Recover missed patient calls
* Automate appointment booking
* Route incoming calls using IVR
* Send WhatsApp communications
* Track appointments
* Manage patients
* Increase Google reviews
* Reduce receptionist workload

---

# Business Model

Subscription-based SaaS.

Plans:

* Trial (7 days)
* Starter
* Professional
* Enterprise

Target customers:

* Dental clinics
* Dermatology clinics
* Cosmetic clinics
* Small and medium healthcare practices

---

# Current Technology Stack

Backend:

* Java 21
* Spring Boot 3
* Maven
* Spring Security
* JWT
* PostgreSQL
* Flyway
* Swagger/OpenAPI

Frontend:

* React
* Material UI
* React Router
* Axios
* React Query

Infrastructure:

* Docker
* Docker Compose
* PostgreSQL

Future Integrations:

* WhatsApp Cloud API
* Exotel
* Google Calendar
* Razorpay
* Ollama

---

# Architecture Principles

1. Multi-tenant SaaS architecture
2. Production-grade code
3. Clean Architecture
4. SOLID Principles
5. DTO-based APIs
6. Global exception handling
7. Flyway migrations
8. Role-based access control
9. Responsive UI
10. Enterprise coding standards

---

# User Roles

SUPER_ADMIN

Purpose:
Ringivo internal administrator.

Can:

* View all clinics
* Manage subscriptions
* Manage trials
* Manage support tickets
* View analytics
* Impersonate clinic admins

---

CLINIC_ADMIN

Purpose:
Clinic owner or manager.

Can:

* Manage appointments
* Manage patients
* Manage staff
* Configure WhatsApp
* Configure IVR
* Configure integrations

---

RECEPTIONIST

Purpose:
Clinic operational user.

Can:

* Manage appointments
* Manage patients
* View missed calls
* Use booking workflows

Cannot access billing or advanced settings.

---

# Multi-Tenant Rules

Every business record belongs to a clinic.

Every table should contain clinic_id where applicable.

No clinic must ever access another clinic's data.

Tenant isolation is mandatory.

---

# Core Modules

## Authentication

* Login
* Logout
* JWT
* Refresh Token
* Forgot Password
* Reset Password

---

## Registration

Public signup page.

Clinic registration automatically:

* Creates clinic
* Creates admin user
* Starts 7-day trial

---

## Dashboard

Metrics:

* Appointments Today
* Missed Calls Today
* Recovered Calls
* Pending Bookings
* Conversion Rate

---

## Appointment Module

Statuses:

* BOOKED
* CONFIRMED
* COMPLETED
* CANCELLED
* NO_SHOW

Features:

* Create
* Edit
* Reschedule
* Cancel
* Search
* Filter

---

## Patient Module

Store:

* Name
* Mobile
* Email
* DOB
* Gender
* Notes

Show:

* Appointment history
* Upcoming appointments

---

## Missed Call Recovery

Workflow:

Patient calls clinic.

If call missed:

* Create missed call record
* Trigger WhatsApp message
* Track recovery status

Statuses:

* MISSED
* WHATSAPP_SENT
* RESPONDED
* BOOKED
* CLOSED

---

## IVR

Menu:

Press 1 -> Book Appointment

Press 2 -> Emergency

Press 3 -> Receptionist

Store IVR interaction history.

---

## WhatsApp

Use WhatsApp Cloud API.

Create abstraction:

WhatsappProvider

Implementation:

MetaCloudWhatsappProvider

---

## Telephony

Use Exotel.

Create abstraction:

TelephonyProvider

Implementation:

ExotelProvider

---

## Google Calendar

Sync appointments automatically.

Create:

* Create Event
* Update Event
* Delete Event

---

## Subscription Management

Plans:

TRIAL
STARTER
PROFESSIONAL
ENTERPRISE

Track:

* Start Date
* End Date
* Trial Days Remaining

---

# Future AI Roadmap

Use Ollama locally.

Possible use cases:

* Appointment intent detection
* Patient query classification
* Support assistant
* Workflow automation

Avoid:

* Medical diagnosis
* Open-ended patient chatbot

AI should assist workflows, not replace them.

---

# Coding Instructions

Before generating code:

1. Analyze existing codebase.
2. Do not regenerate existing modules.
3. Prefer incremental changes.
4. Reuse existing components.
5. Follow existing package structure.
6. Create Flyway migrations for DB changes.
7. Create DTOs for all APIs.
8. Use validation annotations.
9. Add Swagger documentation.
10. Generate production-ready code only.

When enhancing functionality, preserve backward compatibility.

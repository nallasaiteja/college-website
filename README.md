# Merugu Junior College ERP — Multi-Platform Education & Campus Management Platform

Enterprise, multi-campus **Junior College Management System & ERP** unifying Admissions CRM & Agents, Academic Structure (`MPC`, `BiPC`, `MEC`, `CEC`, `HEC` across English/Telugu Mediums & State/Central Syllabi), Student & Parent Portals, Attendance & Alerts, Examinations & Mark Lists, Entrance Coaching (`EAMCET`, `JEE`, `NEET`, `CA-CPT`), Fees & Payment Webhooks, Teacher Management & Payroll, Referrals, Assets, Hostel & Mess, Transport, Library, Digital Certificates, and a Permission-Aware AI Assistant.

## Stack Overview
| Layer | Technology | Location |
|---|---|---|
| **Web Application** | React 19 + Next.js 15 + TypeScript + Tailwind CSS v4 | `web/` |
| **Windows / Desktop App** | Tauri 2 + React 19 + Vite + Rust | `desktop/` |
| **Android Mobile App** | Kotlin + Jetpack Compose + Material 3 | `androidApp/` |
| **iOS Mobile App** | Swift + SwiftUI (bridges `JuniorCollegeShared`) | `iosApp/` |
| **Shared Mobile Logic** | Kotlin Multiplatform (KMP) + Ktor + Kotlinx Serialization | `shared/` |
| **Backend API** | Kotlin + Spring Boot 3.4 + Spring Security + JWT | `backend/` |
| **Database & Migrations** | PostgreSQL 16 + Flyway (`V1`–`V5`) | `backend/src/main/resources/db/migration/` |
| **AWS & On-Premise Infra** | AWS Terraform (VPC, RDS, ECS, S3) + On-Prem Docker Compose + MinIO + Nginx | `infra/` |

## Quick Start
### 1. Web Application (Next.js)
```powershell
cd web
npm install
npm run typecheck
npm run build
npm run dev
```
### 2. Windows Desktop Workstation (Tauri 2)
```powershell
cd desktop
npm install
npm run build
npm run tauri dev
```
### 3. College On-Premises Full Stack (PostgreSQL + MinIO + Spring Boot + Next.js + Nginx)
```powershell
copy .env.example .env
docker compose -f infra/docker-compose.yml up -d --build
```
### 4. Android & iOS (KMP)
- Open root project in Android Studio (JDK 21 + Android SDK 35) and run `:androidApp`.
- On macOS, run `./gradlew :shared:assembleXCFramework` and open `iosApp` in Xcode 16+.

See [DEMO_ACCOUNTS_CREDENTIALS.md](DEMO_ACCOUNTS_CREDENTIALS.md) and [docs/ARCHITECTURE_AND_DEPLOYMENT.md](docs/ARCHITECTURE_AND_DEPLOYMENT.md).

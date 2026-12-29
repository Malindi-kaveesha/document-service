# Document Service — FreightFlow Business Microservice

Spring Boot microservice managing **Freight Trade Documents** (Bill of Lading, Commercial Invoice, Packing List, PDFs). Stores file binaries in **Azure Blob Storage** (via Managed Identity; S3 & local disk fallback also supported) and metadata only in **MongoDB (Atlas)**.

## Student Information

| Field | Value |
| :--- | :--- |
| **Student Name** | `R.M.M.K Rathnayaka` |
| **Google Classroom Name** | `GDSE73` |
| **Student Number** | `241731055` |
| **Student Email** | `rathnayakamalindi7@gmail.com` |
| **Cloud Project / Account ID** | `e0579be9-82be-4afb-a97d-f737c53ac7d0` |
| **GitHub Username** | `Malindi-kaveesha` |

## Project Description

- Part of the **ITS2130 - Enterprise Cloud Architecture (HDSE 73/74)** final project (**FreightFlow**).
- Runs on port `8083` with endpoints `GET/POST /api/documents`, `GET /api/documents/{id}/download`, `DELETE /api/documents/{id}`.
- Actual files are uploaded to **Azure Blob Storage** via **Managed Identity** (`STORAGE_PROVIDER=AZURE_BLOB`); only reference metadata is stored in **MongoDB Atlas**.
- Deployed on **Azure VMs / VMSS (IaaS)** inside its own **horizontal Auto Scaling group** (`vmss-document-service`, Zones 1 & 2) and managed by **PM2**.

## Technology Stack

- **Java 25** (Eclipse Temurin)
- Spring Boot `3.5.9`, Spring Cloud `2025.0.0`, Spring Data MongoDB
- MongoDB Atlas (`document_db`) + **Azure Blob Storage** (`azure-storage-blob:12.37.3`, `azure-identity:1.19.0`)
- PM2 Process Manager

## Setup / Getting Started

```bash
# Build from the backend-services parent repository (with submodules)
git clone --recurse-submodules https://github.com/Malindi-kaveesha/backend-services.git
cd backend-services
mvn clean package -DskipTests -pl document-service

# Configure MONGODB_URI & AZURE_STORAGE_* vars in document-service/ecosystem.config.js, then:
sudo mkdir -p /var/log/pm2 && sudo chown $USER:$USER /var/log/pm2
pm2 start document-service/ecosystem.config.js
pm2 save
```

Health check: `http://localhost:8083/actuator/health`

> **GitHub About Section:** Set a clear short description in this repository's GitHub **About** panel.

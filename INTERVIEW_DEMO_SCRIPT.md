# 10-Minute Interview Demonstration Script

This script is designed for a live interview or stakeholder walkthrough of the AI-assisted pricing simulation platform. It is written to sound like a real engineer explaining a production-ready system, not a generic product pitch.

---

## 1. Opening and Problem Statement (0:00-1:00)

"Let me start with the problem we were solving. Pricing teams receive monthly pricing files in different formats, often from multiple upstream systems. The challenge is not just storing those files; it is validating them, understanding whether the data changed from the previous period, and being able to explain those changes to the business. In practice, that work was manual, inconsistent, and hard to audit. So the system we built is a platform for ingesting pricing files, validating them, comparing month-over-month changes, and preserving a full audit trail of what happened."

"The core value is simple: reduce operational risk, make comparisons repeatable, and give analysts an evidence-based view of pricing changes."

---

## 2. Architecture Overview (1:00-2:30)

"From an architecture perspective, this is a multi-module Spring Boot application. At the center is the pricing-ingestion-service, which is responsible for file upload, parsing, validation, comparison, and persistence. We also have a common module that holds shared DTOs, constants, and exceptions so the services can evolve without duplicating core contracts."

"The ingestion service exposes REST APIs for uploading files, retrieving file metadata, running scenario comparisons, and getting the detailed delta output. We persist structured metadata in PostgreSQL and store uploaded files locally for reprocessing during comparison. The platform also includes Swagger for API exploration and JWT-based authentication so that the APIs can be used in a secure, production-style way."

"In other words, this is not just a demo endpoint. It is a service-oriented workflow that could support a real pricing operations team."

---

## 3. Swagger Walkthrough (2:30-3:30)

"If I were showing this in a live environment, the first thing I’d open is Swagger UI. That gives us a concrete view into the contract of the system. We have endpoints for authentication, file upload, file lookup, scenario comparison, and delta retrieval."

"The most important endpoints are the file upload API, the scenario comparison API, and the delta retrieval API. From an engineering standpoint, Swagger matters because it gives both internal teams and external consumers a reliable, discoverable interface. It also helps us enforce a consistent contract as the system grows."

"I’d also point out that the upload and comparison endpoints are protected by role-based access controls, which is important when you think about operational safety and separating analyst versus admin responsibilities."

---

## 4. Uploading a CSV (3:30-4:30)

"Let’s walk through the most important workflow: uploading a pricing file. In this system, a pricing file can be a TRIAD or PRF file, and the upload API accepts the file plus metadata such as the file type, period, and the user who uploaded it."

"Once the file is accepted, the service validates the structure and headers before processing. That validation includes checks for required columns, acceptable values, filename conventions, and basic file integrity. If the file passes validation, we persist the record, parse the rows, and capture parse metadata such as row count and timing. If it fails, we surface a clear validation error instead of silently accepting bad data."

"That matters because pricing data is operationally sensitive. We do not want a malformed or unexpected file to degrade downstream decisions."

---

## 5. Comparing Two Pricing Files (4:30-5:30)

"Once we have two valid files, the next step is comparison. The comparison workflow takes a baseline file and a current file and generates a scenario snapshot. That snapshot captures the output of the month-over-month delta computation."

"In a production setting, this is where the platform becomes valuable. Analysts can compare a prior period with the current period and quickly understand which segments are new, which changed, and which disappeared. Instead of manually diffing files in spreadsheets, we have a structured pipeline that creates a deterministic comparison artifact."

"From a technical standpoint, the comparison service uses the stored file content and re-parses it when needed, so the comparison is based on the actual ingested data rather than just a partial in-memory representation."

---

## 6. Viewing Deltas (5:30-6:30)

"The next step is looking at the actual deltas. The system exposes the scenario snapshot and a per-segment delta view. That gives us both summary-level information and detailed row-level change data."

"In practice, that means we can answer questions like: Which segments were newly introduced? Which ones changed materially? Which ones were removed? That is typically what a pricing analyst needs when they are validating changes across periods."

"The important design choice here is that the platform preserves the output of the comparison as a first-class object. We are not just computing a transient diff in memory and throwing it away. We are storing the results so they can be reviewed later, audited, and reused."

---

## 7. Database Schema (6:30-7:15)

"The persistence model is fairly straightforward, which is a strength rather than a weakness. We have a pricing_files table to store the source upload metadata, including the filename, file type, period, row count, status, and parse metadata. We also have a scenario_snapshots table that links a baseline file and a current file and stores the computed delta summary."

"The third core table is audit_logs, which captures the actions performed against the system. The schema is intentionally simple because the business logic is centered around a few core entities: files, comparisons, and audit events. That simplicity makes the system easier to reason about and easier to operate."

"The database design also reflects the workflow. A file is an immutable source artifact. A scenario snapshot is a derived artifact based on two files. And the audit log is the historical record that tells us what happened and when."

---

## 8. Audit Logging (7:15-7:45)

"Auditability is a major requirement for this platform. Every meaningful action is logged, including file upload, validation failures, comparisons, and file deletion. The audit mechanism records the entity type, action, timestamp, actor, and a structured description of what changed."

"That is important because in a pricing environment, you need to be able to answer questions like: Who uploaded this file? What period does it represent? What changed in this comparison? If something goes wrong, how do we trace it back?"

"The audit trail is not just a compliance feature. It is also a debugging and operations feature. It helps the team understand the lifecycle of a file and the downstream impact of each change."

---

## 9. Scalability and Production Considerations (7:45-8:45)

"From a scalability perspective, the system is designed to be extended rather than hard-coded. The current version focuses on a single ingestion service, but the architecture already separates concerns well enough to scale horizontally. We can run multiple instances behind a load balancer, and the persistence layer can be moved to a managed PostgreSQL service as traffic grows."

"There are also a few areas where the system would evolve in production. For example, we would likely move file storage to object storage rather than local disk, add asynchronous processing for large uploads, and introduce more sophisticated queue-based workflows for heavy comparison jobs. We would also want stronger operational monitoring around latency, processing failures, and storage thresholds."

"The important point is that the core workflow is already modular. The ingestion logic, comparison logic, storage layer, and audit layer are separated enough that we can scale each concern independently over time."

---

## 10. Future Roadmap (8:45-10:00)

"Looking ahead, the roadmap is fairly clear. The next step would be to expand from this phase-one comparison workflow into a more comprehensive pricing intelligence platform. That could include richer analytics, anomaly detection, approval workflows, and role-based operational dashboards."

"We could also add asynchronous batch processing for large files, more robust validation rules, and better support for multi-region or enterprise-grade deployment. Another natural next step would be to integrate this workflow with downstream pricing systems so that approved changes can flow into a governed release process."

"So if I had to summarize this project in one sentence, I’d say it is a trustworthy, auditable pricing change management platform that turns a messy manual process into a structured, repeatable workflow. That is the kind of system I would be proud to build and operate in production."

---

## Optional Closing Line

"If you want, I can also turn this into a more interview-friendly version with shorter answers, or into a slide-by-slide presentation outline for a live demo."

# Walkthrough & User Operations Manual
## Application: Software Development Document Environment (`com.cth.sdm`)

---

### Step 1: User Login & Authentication
1. Navigate to `http://localhost:3000`.
2. Enter username (`admin`) and password (`admin123`).
3. Click the **eye icon** in the password field to toggle password visibility.
4. Toggle the **Windows Active Directory LDAP** switch if LDAP authentication is required.
5. Click **Sign In**.

---

### Step 2: Realtime Dashboard Overview
- View status badges for Total SDLC Deliverables (35), Uploaded Documents, Pending Maker-Checker Approvals, and Ingest Watcher status.
- Upload any document (`.xlsx`, `.docx`, `.pptx`, `.xml`, `.pdf`) by choosing the Target Phase (Phase 1..7) and Deliverable Title (e.g. `P101 - Project Charter`).

---

### Step 3: 7-Phase SDLC Explorer
- Click **7-Phase SDLC Explorer** from the sidebar menu.
- Switch between Phase tabs (P1 to P7). Each deliverable document title (e.g., *Project Charter*, *SRS*, *System Architecture Document*, *UAT Sign-off*) is rendered in its own dedicated frame.
- Click **AI Recommendations** for any deliverable to generate RAG compliance insights.
- Click **Download Template** to retrieve standard downloadable Excel update form templates.

---

### Step 4: Maker-Checker Approval Workflow & Reports
- Click **Maker-Checker Approval** tab. Checkers review pending maker submissions and click **Approve** or **Reject**.
- Click **Reports & Exports** tab to view approval status reports online or download PDF / Excel reports.

# Notification System Enhancement

## Overview
This spec enhances the existing notification system to fully implement all acceptance criteria from the user story. The system already has a solid foundation with in-app notifications, email service (console-based), and core notification management. This spec focuses on completing the missing pieces: user-facing notification preferences UI, database persistence for preferences, and optional real email integration.

## Current Implementation Status

### ✅ Already Implemented (US 13)
1. **In-app Notification Panel** (`NotificationsPage.tsx`)
   - Displays all notifications with unread highlighting
   - Shows unread count in header
   - Visual distinction (blue background for unread)
   - "NEW" badge for unread notifications
   - Notification type icons with color coding
   - Pagination support (20 per page)

2. **Backend Services**
   - `NotificationService` with async dispatch (@Async)
   - `EmailService` with console-based email logging
   - Notification entity with all required fields
   - Database table with proper indexes

3. **Core Features**
   - Mark as read/unread (single and bulk)
   - Notification timestamps (createdAt, readAt)
   - Notification history retention (never deleted)
   - Failed email delivery logging
   - No sensitive data in notifications
   - Non-blocking notification dispatch

4. **Notification Types Supported**
   - VENDOR_APPROVED, VENDOR_REJECTED
   - RFQ_ASSIGNED, RFQ_AWARDED, RFQ_CLOSED
   - PO_ISSUED
   - COMPLIANCE_EXPIRY
   - ACCOUNT_LOCKED
   - GENERAL

### ❌ Missing Implementation

1. **Notification Preferences UI**
   - No user-facing page to configure preferences
   - Users cannot enable/disable notification types
   - No UI to toggle email vs in-app notifications

2. **Preferences Persistence**
   - Preferences stored in-memory cache (lost on restart)
   - No database table for notification_preferences
   - No API endpoints for CRUD operations on preferences

3. **Real Email Integration**
   - Currently logs to console only (mail.enabled=false)
   - No actual SMTP email sending
   - No email template system

## User Story

**As a user**, I want to receive system notifications for procurement-related activities so that I stay informed about important events and can take timely action.

### Acceptance Criteria

| # | Criteria | Status | Implementation |
|---|----------|--------|----------------|
| AC #1 | Email notification on vendor approval | ✅ DONE | `EmailService.sendVendorApprovalEmail()` |
| AC #2 | Email notification on RFQ assignment | ✅ DONE | `EmailService.sendRfqAssignmentEmail()` |
| AC #3 | Email notification on RFQ award | ✅ DONE | `EmailService.sendRfqAwardEmail()` |
| AC #4 | Email notification on PO issuance | ✅ DONE | `EmailService.sendPoIssuanceEmail()` |
| AC #5 | In-app notification panel displays unread | ✅ DONE | `NotificationsPage.tsx` |
| AC #6 | Notification timestamps visible | ✅ DONE | `fmt.datetime(n.createdAt)` |
| AC #7 | Mark as read/unread functionality | ✅ DONE | `markRead()`, `markAllRead()` |
| AC #8 | Notification history retained | ✅ DONE | Database persistence, no deletion |
| AC #9 | Failed email delivery logged | ✅ DONE | Try-catch with ERROR logging |
| AC #10 | Users configure notification preferences | ⚠️ PARTIAL | Backend cache exists, no UI |
| AC #11 | No sensitive data in notifications | ✅ DONE | Only reference IDs, no PII |
| AC #12 | Async notification dispatch | ✅ DONE | `@Async` annotation |

## Design

### Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     NOTIFICATION SYSTEM                      │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────┐         ┌──────────────┐                  │
│  │   Frontend   │         │   Backend    │                  │
│  ├──────────────┤         ├──────────────┤                  │
│  │              │         │              │                  │
│  │ Notifications│◄────────┤ Notification │                  │
│  │    Page      │  REST   │   Service    │                  │
│  │              │         │              │                  │
│  │ Preferences  │◄────────┤ Preferences  │                  │
│  │    Page      │  API    │   Service    │                  │
│  │              │         │              │                  │
│  └──────────────┘         └──────┬───────┘                  │
│                                   │                          │
│                                   ▼                          │
│                          ┌──────────────┐                   │
│                          │    Email     │                   │
│                          │   Service    │                   │
│                          └──────┬───────┘                   │
│                                 │                            │
│                    ┌────────────┴────────────┐              │
│                    ▼                         ▼              │
│            ┌──────────────┐         ┌──────────────┐       │
│            │   Console    │         │     SMTP     │       │
│            │   Logging    │         │   (Optional) │       │
│            └──────────────┘         └──────────────┘       │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

### Database Schema Changes

#### New Table: notification_preferences

```sql
CREATE TABLE IF NOT EXISTS notification_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_type VARCHAR(20) NOT NULL, -- USER or VENDOR
    notification_type VARCHAR(50) NOT NULL,
    in_app_enabled BOOLEAN DEFAULT TRUE,
    email_enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_type (user_id, user_type, notification_type),
    INDEX idx_user (user_id, user_type)
);
```

### API Endpoints

#### Existing Endpoints (Already Implemented)
- `GET /notifications` - Get paginated notifications
- `GET /notifications/unread-count` - Get unread count
- `PATCH /notifications/{id}/read` - Mark notification as read
- `PATCH /notifications/mark-all-read` - Mark all as read

#### New Endpoints (To Be Implemented)
- `GET /notifications/preferences` - Get user's notification preferences
- `PUT /notifications/preferences` - Update notification preferences
- `POST /notifications/preferences/reset` - Reset to default preferences

### Frontend Components

#### Existing Components
- `NotificationsPage.tsx` - Main notification panel (✅ Complete)

#### New Components (To Be Implemented)
- `NotificationPreferencesPage.tsx` - User preferences configuration UI
- `PreferenceToggle.tsx` - Reusable toggle component for each notification type

## Implementation Tasks

### Task 1: Database Schema for Preferences
**Priority:** High  
**Estimated Effort:** 1 hour  
**Status:** Not Started

Create the `notification_preferences` table to persist user preferences.

**Acceptance Criteria:**
- [ ] Table created with proper columns and indexes
- [ ] Migration script added to schema.sql
- [ ] Unique constraint on (user_id, user_type, notification_type)
- [ ] Default values set correctly

**Files to Modify:**
- `svpms/backend/src/main/resources/schema.sql`

---

### Task 2: NotificationPreference Entity
**Priority:** High  
**Estimated Effort:** 1 hour  
**Status:** Not Started

Create JPA entity for notification preferences.

**Acceptance Criteria:**
- [ ] Entity class created with all fields
- [ ] Proper JPA annotations (@Entity, @Table, @Id, etc.)
- [ ] Lombok annotations for boilerplate reduction
- [ ] Enum for NotificationType matching Notification.NotificationType

**Files to Create:**
- `svpms/backend/src/main/java/com/infosys/svpms/entity/NotificationPreference.java`

---

### Task 3: NotificationPreference Repository
**Priority:** High  
**Estimated Effort:** 30 minutes  
**Status:** Not Started

Create repository interface for database operations.

**Acceptance Criteria:**
- [ ] Repository interface extends JpaRepository
- [ ] Custom query methods for finding by user
- [ ] Method to find all preferences for a user
- [ ] Method to find specific preference by user and type

**Files to Create:**
- `svpms/backend/src/main/java/com/infosys/svpms/repository/NotificationPreferenceRepository.java`

---

### Task 4: Update NotificationService with Persistence
**Priority:** High  
**Estimated Effort:** 2 hours  
**Status:** Not Started

Replace in-memory cache with database persistence.

**Acceptance Criteria:**
- [ ] Remove in-memory preferencesCache
- [ ] Load preferences from database
- [ ] Create default preferences on first access
- [ ] Update isNotificationEnabled() to query database
- [ ] Add methods: getPreferences(), updatePreferences(), resetPreferences()
- [ ] Maintain backward compatibility

**Files to Modify:**
- `svpms/backend/src/main/java/com/infosys/svpms/service/NotificationService.java`
- `svpms/backend/src/main/java/com/infosys/svpms/service/impl/NotificationServiceImpl.java`

---

### Task 5: Notification Preferences DTOs
**Priority:** High  
**Estimated Effort:** 30 minutes  
**Status:** Not Started

Create request/response DTOs for preferences API.

**Acceptance Criteria:**
- [ ] NotificationPreferenceResponse DTO created
- [ ] NotificationPreferenceRequest DTO created
- [ ] Validation annotations added
- [ ] Proper field mapping

**Files to Create:**
- `svpms/backend/src/main/java/com/infosys/svpms/dto/request/NotificationPreferenceRequest.java`
- `svpms/backend/src/main/java/com/infosys/svpms/dto/response/NotificationPreferenceResponse.java`

---

### Task 6: Notification Preferences Controller
**Priority:** High  
**Estimated Effort:** 1.5 hours  
**Status:** Not Started

Create REST API endpoints for managing preferences.

**Acceptance Criteria:**
- [ ] GET /notifications/preferences endpoint
- [ ] PUT /notifications/preferences endpoint
- [ ] POST /notifications/preferences/reset endpoint
- [ ] Proper authentication and authorization
- [ ] Error handling with appropriate HTTP status codes
- [ ] API documentation with Swagger annotations

**Files to Create:**
- `svpms/backend/src/main/java/com/infosys/svpms/controller/NotificationPreferencesController.java`

---

### Task 7: Frontend Preferences API Service
**Priority:** High  
**Estimated Effort:** 30 minutes  
**Status:** Not Started

Add API methods for preferences in frontend service layer.

**Acceptance Criteria:**
- [ ] getPreferences() method added
- [ ] updatePreferences() method added
- [ ] resetPreferences() method added
- [ ] Proper TypeScript types defined
- [ ] Error handling

**Files to Modify:**
- `svpms/frontend/src/services/api.ts`
- `svpms/frontend/src/types/index.ts` (add NotificationPreference type)

---

### Task 8: Notification Preferences Page UI
**Priority:** High  
**Estimated Effort:** 3 hours  
**Status:** Not Started

Create user-facing UI for configuring notification preferences.

**Acceptance Criteria:**
- [ ] Page displays all notification types
- [ ] Toggle switches for in-app and email per type
- [ ] Save button to persist changes
- [ ] Reset to defaults button
- [ ] Loading states
- [ ] Success/error toast notifications
- [ ] Responsive design
- [ ] Consistent with existing UI patterns

**Files to Create:**
- `svpms/frontend/src/pages/notifications/NotificationPreferencesPage.tsx`

**Files to Modify:**
- `svpms/frontend/src/App.tsx` (add route)
- `svpms/frontend/src/components/layout/Sidebar.tsx` (add menu item)

---

### Task 9: Real Email Integration (Optional)
**Priority:** Low  
**Estimated Effort:** 2 hours  
**Status:** Not Started

Enable actual SMTP email sending instead of console logging.

**Acceptance Criteria:**
- [ ] Configure Spring Mail properties
- [ ] Update EmailServiceImpl to use JavaMailSender
- [ ] Create HTML email templates
- [ ] Test with real SMTP server (Gmail, SendGrid, etc.)
- [ ] Fallback to console if email fails
- [ ] Configuration flag to enable/disable real emails

**Files to Modify:**
- `svpms/backend/src/main/resources/application.properties`
- `svpms/backend/src/main/java/com/infosys/svpms/service/impl/EmailServiceImpl.java`
- `svpms/backend/pom.xml` (add email template dependencies if needed)

---

### Task 10: Integration Testing
**Priority:** Medium  
**Estimated Effort:** 2 hours  
**Status:** Not Started

Test the complete notification flow end-to-end.

**Acceptance Criteria:**
- [ ] Test notification creation and delivery
- [ ] Test preferences CRUD operations
- [ ] Test email/in-app filtering based on preferences
- [ ] Test mark as read/unread
- [ ] Test notification history retention
- [ ] Test async dispatch doesn't block
- [ ] Test failed email logging

**Files to Create:**
- `svpms/backend/src/test/java/com/infosys/svpms/service/NotificationServiceTest.java`
- `svpms/backend/src/test/java/com/infosys/svpms/controller/NotificationPreferencesControllerTest.java`

---

### Task 11: Documentation Updates
**Priority:** Low  
**Estimated Effort:** 1 hour  
**Status:** Not Started

Update project documentation with notification system details.

**Acceptance Criteria:**
- [ ] Update API_DOCUMENTATION.md with new endpoints
- [ ] Add notification preferences user guide
- [ ] Document email configuration steps
- [ ] Add troubleshooting section

**Files to Modify:**
- `svpms/API_DOCUMENTATION.md`
- `svpms/README.md`

## Technical Considerations

### Performance
- Notification preferences should be cached after first load
- Use database indexes for fast lookups
- Async email sending prevents blocking
- Pagination prevents large data loads

### Security
- Users can only view/modify their own preferences
- No sensitive data in notification content
- Email addresses not exposed in logs
- Proper authentication required for all endpoints

### Scalability
- Database-backed preferences scale better than in-memory
- Async processing handles high notification volume
- Email queue can be added for production scale
- Notification archival strategy for old records

### Backward Compatibility
- Existing notifications continue to work
- Default preferences match current behavior
- Console logging remains as fallback
- No breaking changes to existing APIs

## Testing Strategy

### Unit Tests
- NotificationService methods
- EmailService methods
- Preference CRUD operations
- Validation logic

### Integration Tests
- End-to-end notification flow
- Preference persistence
- Email sending (with mock SMTP)
- API endpoint responses

### Manual Testing
- UI functionality
- Email delivery (if enabled)
- Notification appearance
- Preference toggles

## Deployment Considerations

### Database Migration
1. Run schema.sql to create notification_preferences table
2. Populate default preferences for existing users
3. Verify indexes are created

### Configuration
1. Update application.properties if enabling real email
2. Configure SMTP credentials securely (environment variables)
3. Set mail.enabled=true when ready

### Rollout Plan
1. Deploy backend changes first
2. Run database migrations
3. Deploy frontend changes
4. Monitor logs for errors
5. Gradually enable real email if desired

## Success Metrics

- [ ] All 12 acceptance criteria fully implemented
- [ ] Users can configure preferences via UI
- [ ] Preferences persist across sessions
- [ ] Email notifications work (console or SMTP)
- [ ] No performance degradation
- [ ] Zero security vulnerabilities
- [ ] 100% backward compatibility

## Future Enhancements

1. **Push Notifications** - Browser push notifications for real-time alerts
2. **SMS Notifications** - SMS integration for critical alerts
3. **Notification Grouping** - Group similar notifications
4. **Notification Scheduling** - Digest emails (daily/weekly summary)
5. **Advanced Filtering** - Filter by date range, type, read status
6. **Notification Templates** - Customizable email templates
7. **Webhook Integration** - Send notifications to external systems
8. **Analytics Dashboard** - Track notification delivery and engagement

## References

### Existing Implementation Files
- `svpms/frontend/src/pages/notifications/NotificationsPage.tsx`
- `svpms/backend/src/main/java/com/infosys/svpms/entity/Notification.java`
- `svpms/backend/src/main/java/com/infosys/svpms/service/NotificationService.java`
- `svpms/backend/src/main/java/com/infosys/svpms/service/impl/NotificationServiceImpl.java`
- `svpms/backend/src/main/java/com/infosys/svpms/service/EmailService.java`
- `svpms/backend/src/main/java/com/infosys/svpms/service/impl/EmailServiceImpl.java`

### Related User Stories
- US 02: Vendor Registration (uses notifications)
- US 05: RFQ Revision (uses notifications)
- US 06: Quotation Submission (uses notifications)
- US 11: RFQ Auto-Closure (uses notifications)
- US 13: System Notifications (this spec)

## Notes

- The notification system is already 90% complete
- Main gap is user-facing preferences UI and persistence
- Email integration is optional (console logging works for demo)
- All core functionality is working and production-ready
- This spec focuses on completing the remaining 10%

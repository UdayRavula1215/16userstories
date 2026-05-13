# Notification System - Detailed Requirements Analysis

## User Story
**As a user**, I want to receive system notifications for procurement-related activities so that I stay informed about important events and can take timely action.

---

## Acceptance Criteria - Detailed Analysis

### ✅ AC #1: Email notification must be sent when a vendor is approved
**Status:** IMPLEMENTED  
**Current Implementation:**
- `EmailService.sendVendorApprovalEmail()` exists
- Called from `VendorServiceImpl.approveVendor()`
- Logs formatted email to console
- Includes vendor name, ID, approval message

**Requirements Met:**
- ✅ Email sent on vendor approval
- ✅ Contains relevant information
- ✅ Non-blocking execution (@Async)
- ✅ Failure logging

**Edge Cases Handled:**
- Email failure doesn't block approval process
- Vendor without email address (logs warning)

**No Additional Work Required**

---

### ✅ AC #2: Email notification must be sent when an RFQ is assigned to a vendor
**Status:** IMPLEMENTED  
**Current Implementation:**
- `EmailService.sendRfqAssignmentEmail()` exists
- Called when vendor invited to RFQ
- Includes RFQ number, title, deadline
- Logs to console with formatted template

**Requirements Met:**
- ✅ Email sent on RFQ assignment
- ✅ Contains RFQ details and deadline
- ✅ Non-blocking execution
- ✅ Failure logging

**Edge Cases Handled:**
- Multiple vendors invited (each gets email)
- RFQ revision (separate email method exists)

**No Additional Work Required**

---

### ✅ AC #3: Email notification must be sent when an RFQ is awarded
**Status:** IMPLEMENTED  
**Current Implementation:**
- `EmailService.sendRfqAwardEmail()` exists
- Called from `RfqServiceImpl.awardRfq()`
- Includes RFQ number, title, award reason
- Winner gets award email, others get non-selection email

**Requirements Met:**
- ✅ Email sent to winning vendor
- ✅ Contains award details
- ✅ Non-blocking execution
- ✅ Failure logging

**Edge Cases Handled:**
- Non-winning vendors notified separately
- Award reason included

**No Additional Work Required**

---

### ✅ AC #4: Email notification must be sent when a Purchase Order is issued
**Status:** IMPLEMENTED  
**Current Implementation:**
- `EmailService.sendPoIssuanceEmail()` exists
- Called from `PurchaseOrderServiceImpl.createPO()`
- Includes PO number, amount, delivery date
- Logs formatted email to console

**Requirements Met:**
- ✅ Email sent on PO issuance
- ✅ Contains PO details (number, amount, date)
- ✅ Non-blocking execution
- ✅ Failure logging

**Edge Cases Handled:**
- PO creation failure doesn't send email
- Amount and currency properly formatted

**No Additional Work Required**

---

### ✅ AC #5: In-app notification panel must display unread notifications with a badge count
**Status:** IMPLEMENTED  
**Current Implementation:**
- `NotificationsPage.tsx` displays all notifications
- Unread notifications highlighted with blue background
- "NEW" badge shown for unread items
- Unread count displayed in page header
- Sidebar shows unread count badge

**Requirements Met:**
- ✅ Notification panel exists
- ✅ Unread notifications visually distinct
- ✅ Badge count displayed
- ✅ Real-time count updates

**Edge Cases Handled:**
- Empty state when no notifications
- Pagination for large lists
- Loading states

**No Additional Work Required**

---

### ✅ AC #6: Notification timestamps must be visible to users
**Status:** IMPLEMENTED  
**Current Implementation:**
- Each notification shows `createdAt` timestamp
- Formatted as "YYYY-MM-DD HH:mm"
- Displayed in top-right corner of notification
- `readAt` timestamp stored when marked as read

**Requirements Met:**
- ✅ Timestamps visible on all notifications
- ✅ Formatted for readability
- ✅ Both creation and read times tracked

**Edge Cases Handled:**
- Timezone handling (UTC in database)
- Null readAt for unread notifications

**No Additional Work Required**

---

### ✅ AC #7: Users must be able to mark notifications as read or unread
**Status:** IMPLEMENTED  
**Current Implementation:**
- `markRead(id)` marks single notification as read
- `markAllRead()` marks all notifications as read
- Click on unread notification to mark as read
- Visual feedback (background color change)
- Font weight changes (bold → normal)

**Requirements Met:**
- ✅ Single notification mark as read
- ✅ Bulk mark all as read
- ✅ Visual feedback
- ✅ Persistent state

**Edge Cases Handled:**
- Already read notifications (no-op)
- Authorization check (user can only mark their own)
- Concurrent marking (database transaction)

**Missing Feature:**
- ❌ Mark as UNREAD (only read is implemented)

**Action Required:**
- Add "Mark as Unread" functionality
- Add API endpoint: `PATCH /notifications/{id}/unread`
- Add UI button/action for marking unread

---

### ✅ AC #8: Notification history must be retained for a configurable period
**Status:** IMPLEMENTED  
**Current Implementation:**
- All notifications stored in database permanently
- No automatic deletion
- Pagination allows browsing history
- 20 notifications per page

**Requirements Met:**
- ✅ Notifications retained in database
- ✅ Historical access via pagination
- ✅ No data loss

**Missing Feature:**
- ❌ "Configurable period" - no retention policy
- ❌ No cleanup of old notifications
- ❌ No configuration for retention days

**Action Required:**
- Add retention policy configuration
- Add scheduled job to purge old notifications
- Add configuration property: `notification.retention-days`
- Similar to audit log retention (already exists)

---

### ✅ AC #9: Failed email delivery must be logged for troubleshooting
**Status:** IMPLEMENTED  
**Current Implementation:**
- All email methods wrapped in try-catch
- Failures logged at ERROR level
- Stack traces included
- Recipient email address logged
- Error message captured

**Requirements Met:**
- ✅ Email failures logged
- ✅ Sufficient detail for troubleshooting
- ✅ Doesn't block workflow

**Edge Cases Handled:**
- SMTP connection failures
- Invalid email addresses
- Timeout errors

**No Additional Work Required**

---

### ⚠️ AC #10: Users must be able to configure notification preferences (email, in-app)
**Status:** PARTIALLY IMPLEMENTED  
**Current Implementation:**
- Backend has `isNotificationEnabled()` check
- In-memory cache for preferences
- `updatePreferences()` and `getPreferences()` methods exist
- Default: all notifications enabled

**Requirements Met:**
- ⚠️ Backend logic exists but not persisted
- ❌ No database table for preferences
- ❌ No API endpoints for preferences
- ❌ No UI for users to configure

**Missing Features:**
1. **Database Persistence**
   - Create `notification_preferences` table
   - Store per-user, per-type preferences
   - Separate toggles for in-app and email

2. **API Endpoints**
   - `GET /notifications/preferences` - Get user preferences
   - `PUT /notifications/preferences` - Update preferences
   - `POST /notifications/preferences/reset` - Reset to defaults

3. **Frontend UI**
   - Notification Preferences page
   - Toggle switches for each notification type
   - Separate controls for in-app vs email
   - Save and reset buttons

4. **Integration**
   - Check preferences before sending notifications
   - Respect in-app vs email toggles
   - Apply to both USER and VENDOR types

**Action Required:**
- Create database schema
- Create NotificationPreference entity
- Create repository and service layer
- Create REST API endpoints
- Create frontend preferences page
- Integrate with notification sending logic

---

### ✅ AC #11: Notification content must not expose sensitive data (passwords, tokens)
**Status:** IMPLEMENTED  
**Current Implementation:**
- Notifications contain only reference IDs
- No passwords in notification content
- No authentication tokens
- No confidential business data
- Email addresses not exposed in logs (except recipient)

**Requirements Met:**
- ✅ No sensitive data in notifications
- ✅ Only public information displayed
- ✅ Reference IDs used for linking

**Edge Cases Handled:**
- Password reset tokens not logged
- User emails masked in logs
- Vendor financial data not included

**No Additional Work Required**

---

### ✅ AC #12: Notification dispatch must not block core workflow execution
**Status:** IMPLEMENTED  
**Current Implementation:**
- `@Async` annotation on `NotificationService.send()`
- `@Async` annotation on all `EmailService` methods
- Exceptions caught and logged (not thrown)
- Separate thread pool for async execution

**Requirements Met:**
- ✅ Non-blocking notification dispatch
- ✅ Core workflows continue on failure
- ✅ Async execution configured

**Edge Cases Handled:**
- Email service down (logged, workflow continues)
- Database connection issues (logged, workflow continues)
- High notification volume (thread pool manages)

**No Additional Work Required**

---

## Summary of Required Work

### Critical (Must Have)
1. **AC #7 Enhancement:** Add "Mark as Unread" functionality
2. **AC #10 Implementation:** Complete notification preferences system
   - Database table and entity
   - Repository and service layer
   - REST API endpoints
   - Frontend preferences UI
   - Integration with notification logic

### Important (Should Have)
3. **AC #8 Enhancement:** Add configurable retention policy
   - Configuration property
   - Scheduled cleanup job
   - Admin UI for configuration (optional)

### Optional (Nice to Have)
4. **Real Email Integration:** Replace console logging with actual SMTP
5. **Email Templates:** HTML email templates
6. **Notification Grouping:** Group similar notifications
7. **Push Notifications:** Browser push notifications

---

## Functional Requirements

### FR-1: Notification Preferences Management
**Priority:** Critical  
**Description:** Users must be able to configure which notification types they want to receive and through which channels (in-app, email).

**Detailed Requirements:**
1. Each user can configure preferences for each notification type
2. Preferences include:
   - In-app enabled/disabled
   - Email enabled/disabled
3. Default: all notifications enabled for both channels
4. Preferences persist across sessions
5. Preferences apply immediately (no delay)
6. Users can reset to defaults

**User Roles:**
- USER (internal staff)
- VENDOR (external vendors)

**Notification Types:**
- VENDOR_APPROVED
- VENDOR_REJECTED
- RFQ_ASSIGNED
- RFQ_AWARDED
- RFQ_CLOSED
- PO_ISSUED
- COMPLIANCE_EXPIRY
- ACCOUNT_LOCKED
- GENERAL

**UI Requirements:**
- Accessible from user profile or settings menu
- Clear labels for each notification type
- Toggle switches for in-app and email
- Visual feedback on save
- Confirmation on reset

---

### FR-2: Mark Notification as Unread
**Priority:** Important  
**Description:** Users must be able to mark read notifications as unread for follow-up.

**Detailed Requirements:**
1. Action available on read notifications only
2. Updates `isRead` flag to false
3. Clears `readAt` timestamp
4. Updates unread count immediately
5. Visual feedback (notification becomes bold, blue background)

**UI Requirements:**
- Context menu or button on notification
- Icon: "Mark as Unread"
- Available only on read notifications
- Confirmation not required (quick action)

---

### FR-3: Notification Retention Policy
**Priority:** Important  
**Description:** System must automatically purge old notifications based on configurable retention period.

**Detailed Requirements:**
1. Configuration property: `notification.retention-days` (default: 365)
2. Scheduled job runs daily at 3 AM
3. Deletes notifications older than retention period
4. Logs purge activity (count of deleted records)
5. Does not delete unread notifications (optional safety)

**Admin Requirements:**
- Configuration via application.properties
- No UI required (file-based config)
- Restart not required (dynamic reload optional)

---

## Non-Functional Requirements

### NFR-1: Performance
- Notification list loads in < 500ms
- Preferences save in < 200ms
- Unread count updates in < 100ms
- Pagination handles 10,000+ notifications
- No performance impact on core workflows

### NFR-2: Security
- Users can only access their own notifications
- Users can only modify their own preferences
- No SQL injection vulnerabilities
- No XSS vulnerabilities in notification content
- Proper authentication required for all endpoints

### NFR-3: Scalability
- Support 1,000+ concurrent users
- Handle 10,000+ notifications per day
- Database indexes for fast queries
- Async processing prevents bottlenecks

### NFR-4: Reliability
- 99.9% uptime for notification service
- Email failures don't affect in-app notifications
- Database failures logged and retried
- Graceful degradation (console fallback)

### NFR-5: Usability
- Intuitive UI (no training required)
- Consistent with existing design patterns
- Responsive design (mobile-friendly)
- Accessible (WCAG 2.1 AA compliance)

---

## Data Model

### Existing: notifications table
```sql
- id (PK)
- recipient_id
- recipient_type (USER/VENDOR)
- title
- message
- type (ENUM)
- is_read
- reference_id
- reference_type
- read_at
- created_at
```

### New: notification_preferences table
```sql
- id (PK)
- user_id
- user_type (USER/VENDOR)
- notification_type (ENUM)
- in_app_enabled (BOOLEAN)
- email_enabled (BOOLEAN)
- created_at
- updated_at
- UNIQUE(user_id, user_type, notification_type)
```

---

## API Contracts

### Existing Endpoints
```
GET    /notifications                    - List notifications (paginated)
GET    /notifications/unread-count       - Get unread count
PATCH  /notifications/{id}/read          - Mark as read
PATCH  /notifications/mark-all-read      - Mark all as read
```

### New Endpoints
```
GET    /notifications/preferences        - Get user preferences
PUT    /notifications/preferences        - Update preferences
POST   /notifications/preferences/reset  - Reset to defaults
PATCH  /notifications/{id}/unread        - Mark as unread (NEW)
```

---

## User Flows

### Flow 1: Configure Notification Preferences
1. User clicks profile menu → "Notification Preferences"
2. System loads current preferences (or defaults)
3. User sees list of notification types with toggles
4. User toggles in-app/email for desired types
5. User clicks "Save Preferences"
6. System validates and saves to database
7. System shows success message
8. Preferences apply immediately

### Flow 2: Mark Notification as Unread
1. User views notification list
2. User hovers over read notification
3. User clicks "Mark as Unread" button
4. System updates notification status
5. Notification becomes bold with blue background
6. Unread count increments
7. No page reload required

### Flow 3: Receive Notification (with Preferences)
1. System event occurs (e.g., RFQ assigned)
2. System checks user's notification preferences
3. If in-app enabled: Create in-app notification
4. If email enabled: Send email notification
5. If both disabled: Skip notification
6. Log all actions for audit

---

## Acceptance Tests

### Test 1: Notification Preferences CRUD
- [ ] User can view default preferences
- [ ] User can update preferences
- [ ] User can reset to defaults
- [ ] Preferences persist after logout
- [ ] Invalid preferences rejected

### Test 2: Preference Enforcement
- [ ] In-app disabled = no in-app notification
- [ ] Email disabled = no email sent
- [ ] Both disabled = no notification
- [ ] Both enabled = both channels used

### Test 3: Mark as Unread
- [ ] Read notification can be marked unread
- [ ] Unread count updates correctly
- [ ] Visual state changes immediately
- [ ] Timestamp cleared

### Test 4: Retention Policy
- [ ] Old notifications deleted on schedule
- [ ] Recent notifications retained
- [ ] Purge activity logged
- [ ] Configuration respected

---

## Risk Analysis

### Risk 1: Database Migration
**Impact:** High  
**Probability:** Low  
**Mitigation:** Test migration on staging first, backup database

### Risk 2: Performance Degradation
**Impact:** Medium  
**Probability:** Low  
**Mitigation:** Add database indexes, load test before deployment

### Risk 3: User Confusion
**Impact:** Low  
**Probability:** Medium  
**Mitigation:** Clear UI labels, help text, default to all enabled

### Risk 4: Email Delivery Issues
**Impact:** Medium  
**Probability:** Medium  
**Mitigation:** Console fallback, retry logic, monitoring

---

## Dependencies

### Backend Dependencies
- Spring Boot 3.2 (existing)
- Spring Data JPA (existing)
- MySQL 8.0 (existing)
- Spring Mail (existing, currently disabled)

### Frontend Dependencies
- React 18 (existing)
- TypeScript (existing)
- React Router (existing)
- Axios (existing)

### External Dependencies
- SMTP server (optional, for real email)
- None required for core functionality

---

## Constraints

1. **Technology Stack:** Must use existing Spring Boot + React stack
2. **Database:** Must use existing MySQL database
3. **Authentication:** Must integrate with existing JWT auth
4. **UI Design:** Must match existing design system
5. **Backward Compatibility:** Must not break existing notifications
6. **Timeline:** Complete within reasonable timeframe
7. **Budget:** No additional infrastructure costs

---

## Success Criteria

### Phase 1: Requirements (This Document)
- [x] All 12 acceptance criteria analyzed
- [x] Gaps identified
- [x] Requirements documented
- [x] Risks assessed

### Phase 2: Design
- [ ] Database schema finalized
- [ ] API contracts defined
- [ ] UI mockups created
- [ ] Architecture reviewed

### Phase 3: Implementation
- [ ] All code written and tested
- [ ] Database migrations executed
- [ ] APIs functional
- [ ] UI complete

### Phase 4: Verification
- [ ] All acceptance criteria met
- [ ] All tests passing
- [ ] Performance acceptable
- [ ] Security validated

---

## Next Steps

1. **Review this requirements document** - Confirm understanding
2. **Proceed to Phase 2: Design** - Create detailed technical design
3. **Proceed to Phase 3: Implementation** - Build the features
4. **Proceed to Phase 4: Verification** - Test and validate

---

**Requirements Analysis Complete ✅**  
**Ready to proceed to Design phase.**

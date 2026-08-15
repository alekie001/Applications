# Phase 3 Task 3: Fix Push Notifications - IMPLEMENTATION PLAN

**Status:** IN PROGRESS  
**Date:** June 5, 2026  
**Estimated Duration:** 8-10 hours  
**Priority:** CRITICAL (blocks production deployment)

---

## Overview

Task 3 fixes critical gaps in Firebase Cloud Messaging (FCM) implementation to enable reliable push notifications. This task directly addresses Phase 2 recriticism findings (Task 11 issues #1-5).

---

## Critical Issues to Fix

### 🔴 BLOCKER #1: No Auto-Topic Subscription
**Impact:** Users get ZERO notifications after install  
**Current State:** Subscription methods exist but are never called  
**Fix:** Add auto-subscription to `onNewToken()` and app initialization  
**Effort:** 1-2 hours

### 🔴 BLOCKER #2: Missing Runtime Permission Request
**Impact:** App crashes on Android 13+ when posting notifications  
**Current State:** Permission declared in manifest but no runtime request  
**Fix:** Add POST_NOTIFICATIONS permission request in MainActivity  
**Effort:** 1-2 hours

### ⚠️ HIGH PRIORITY #3: No Payload Validation
**Impact:** Malformed payloads crash notification service  
**Current State:** Raw data extraction with silent defaults  
**Fix:** Add validation utility for all payload types  
**Effort:** 2 hours

### ⚠️ HIGH PRIORITY #4: No Notification Grouping
**Impact:** Poor UX with 5+ notifications scattered in shade  
**Current State:** All notifications show individually  
**Fix:** Add notification group keys and grouping logic  
**Effort:** 1-2 hours

### 📊 MEDIUM PRIORITY #5: No Analytics Tracking
**Impact:** Can't measure notification effectiveness  
**Current State:** No analytics events recorded  
**Fix:** Add Firebase Analytics events for notification interactions  
**Effort:** 1-2 hours

---

## Implementation Plan

### Phase 1: Auto-Topic Subscription (1-2 hours)

**1.1 Update VisionBoardMessagingService.onNewToken()**
```kotlin
override fun onNewToken(token: String) {
    Log.d(TAG, "Refreshed token: $token")
    // Auto-subscribe to all topics on token refresh
    subscribeToEventReminders()
    subscribeToVisionUpdates()
    subscribeToSyncStatus()
}
```

**1.2 Update VisionBoardApplication to Subscribe on Launch**
- In `onCreate()`, call subscription methods
- Or defer to first auth success

**Deliverable:** Topic subscriptions happen automatically

### Phase 2: Runtime Permission Request (1-2 hours)

**2.1 Update MainActivity.kt**
- Add runtime permission request for POST_NOTIFICATIONS (API 33+)
- Use ActivityCompat.requestPermissions()
- Handle permission callback in onRequestPermissionsResult()

**2.2 Update AndroidManifest.xml if needed**
- Verify POST_NOTIFICATIONS permission is declared
- Verify targetSdkVersion >= 33

**Deliverable:** App requests notification permission on Android 13+

### Phase 3: Payload Validation (2 hours)

**3.1 Create NotificationPayloadValidator.kt**
- Validate required fields for each notification type
- Type checking for string→int, string→boolean conversions
- Return structured validation result (success/error)

**3.2 Update VisionBoardMessagingService.handleData()**
- Use validator before routing to handlers
- Log validation errors for debugging
- Show user-friendly error notifications on validation failure

**Deliverable:** All payloads validated before processing

### Phase 4: Notification Grouping (1-2 hours)

**4.1 Update NotificationService for All 4 Methods**
- Add `groupKey` parameter to each show*() method
- Set `.setGroup(groupKey)` on all notifications
- Set `.setGroupSummary(false)` for individual notifications
- Create summary notification with `.setGroupSummary(true)`

**4.2 Update VisionBoardMessagingService.handleData()**
- Pass group keys based on notification type:
  - `"event_reminders"` for event notifications
  - `"vision_updates"` for vision notifications
  - `"sync_status"` for sync notifications
  - `"general"` for general notifications

**Deliverable:** Related notifications grouped in notification shade

### Phase 5: Analytics Tracking (1-2 hours)

**5.1 Create NotificationAnalyticsLogger.kt**
- Log events: notification_received, notification_opened, notification_dismissed
- Include: type, title, timestamp, action

**5.2 Update VisionBoardMessagingService**
- Log notification_received in onMessageReceived()
- Log notification_opened when intent is clicked
- Log notification_dismissed when swiped away

**5.3 Update NotificationService**
- Log analytics when showing notifications
- Include payload type and title

**Deliverable:** Firebase Analytics tracks all notification interactions

---

## Files to Create

### New Files (2)
1. `data/notification/NotificationPayloadValidator.kt` - Payload validation utility
2. `notifications/NotificationAnalyticsLogger.kt` - Analytics event logging

---

## Files to Modify

### Modified Files (3)
1. `notifications/VisionBoardMessagingService.kt` - Add auto-subscription, validation, grouping, analytics
2. `MainActivity.kt` - Add runtime permission request
3. `notifications/NotificationService.kt` - Add grouping support to all show*() methods

---

## Testing Strategy

### Unit Tests
- [ ] NotificationPayloadValidator validates all payload types
- [ ] Invalid payloads return proper error states
- [ ] Type conversions handled safely

### Integration Tests
- [ ] Auto-subscription called on token refresh
- [ ] Notification channel created successfully
- [ ] Notifications display with correct group key

### Manual Tests
- [ ] Send test notification, verify appears
- [ ] Send 5 notifications, verify grouped in shade
- [ ] Check Analytics Dashboard for events
- [ ] Test on Android 13+ with/without permission granted
- [ ] Test deep link notification opens correct screen

---

## Success Criteria

| Criterion | Status | Details |
|-----------|--------|---------|
| Auto-subscription on token refresh | ⏳ | `onNewToken()` calls subscribe methods |
| Runtime permission request | ⏳ | POST_NOTIFICATIONS requested on API 33+ |
| Payload validation | ⏳ | All types validated before processing |
| Notification grouping | ⏳ | Related notifications grouped by type |
| Analytics tracking | ⏳ | Firebase Analytics events recorded |
| No crashes on malformed payloads | ⏳ | Validation prevents crashes |
| Backward compatibility | ⏳ | Works with existing notification format |

---

## Deployment Notes

### Pre-Deployment Checklist
- [ ] Test on Android 12 and 13+ devices
- [ ] Verify analytics events appear in Firebase console
- [ ] Test notification deep links
- [ ] Check for memory leaks with Profiler
- [ ] Verify battery impact (low priority channels)

### Rollout Plan
1. Internal testing (1-2 days)
2. Beta release with analytics monitoring (1 week)
3. Monitor crash rates and analytics
4. Full production release

---

## Next Steps After Task 3

**Task 4: Add Unit & Integration Tests** (12-15 hours)
- Test all auth operations
- Test notification handling
- Test repository sync operations

**Task 5: Improve Error Messages & UX** (3-4 hours)
- Create ErrorMapper for Firebase errors
- Show user-friendly error messages

**Task 6: Add Analytics Foundation** (6-8 hours)
- Track user journeys
- Monitor feature usage

---

**Ready to begin Phase 1 implementation? Y/N**

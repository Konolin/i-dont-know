# 0029 – Reminders use Android's alarms and notifications, in `core/notifications`

- Status: Proposed (accepted by merging)
- Date: 2026-12-29
- Decided by: Claude, from spec 004 that Cata approved
- Model-sensitive: no
- Revisit when: a ringing alarm is wanted; Google Play lets this app use `USE_EXACT_ALARM`; a second addon needs more than alarms and notifications

## Context and problem

Spec 004 shows a notification at a time the user picked, again after a restart, and deletes old proof once a day without the app being opened.

## Options considered

1. **`AlarmManager` and the platform's `Notification.Builder`** – no new library, exact times where the user allows them. Cons: we set alarms again after a restart ourselves.
2. **WorkManager** – survives restarts by itself. Cons: a new library with its own database, and its times are not exact.
3. **`androidx.core` `NotificationCompat`** – nicer builder. Cons: nothing we need, since the minimum is Android 10.

## Decision

Option 1, behind `core/notifications` interfaces (`Alarms`, `Notifications`, a permission launcher), with fakes in `core/testing`.

- Exact: `setExactAndAllowWhileIdle` when `canScheduleExactAlarms()`, otherwise `setAndAllowWhileIdle`. The daily deletion is always the second.
- `SCHEDULE_EXACT_ALARM` is asked for on Android's page (spec 004 AC-97). `USE_EXACT_ALARM` is only for alarm and calendar apps.
- There is no global Koin, so a receiver reaches the app through a host interface in `core/notifications` that `ShellApplication` implements.
- Receivers (alarm, restart, time and zone change, app updated, notification buttons) are not exported. An alarm or a button carries an addon id, a kind and a record id, nothing else.
- A tap that opens a screen goes to an activity that is not exported, which hands the kind and the id to the shell inside the process and then shows the app. The launcher activity reads no extras, so no other app can open a check (spec 004 AC-115).

## Consequences

- Good: nothing new ships; reminders work offline.
- Bad / accepted trade-offs: without the exact permission a reminder can be an hour late or more; some phone makers stop alarms of apps they think unused.
- Follow-ups: new permissions `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`; store declarations (DEC-0010); iOS in `ios-later.md`.

## Privacy impact

Notifications say only that it is time, or how many things are left, and never name the list or a thing. The spec wants the same words on a locked screen (AC-87, AC-99), so they are posted as `VISIBILITY_PUBLIC`: whoever sees the locked phone can read them. Android holds pending alarms with ids only.

Added 2027-01-02 (004 T10, decided by Claude): the buttons also work on a locked phone, without unlocking it. "In 10 minutes" and "Not today" are only worth having there, and the most someone else can do with them is move or silence a reminder.

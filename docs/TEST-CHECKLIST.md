# Test Checklist

## Authentication

- Register a new user with a valid password.
- Reject duplicate usernames.
- Reject passwords shorter than six characters.
- Login as the admin and a normal user.
- Reject disabled users.

## Reservation

- Reject quantity less than one.
- Reject an end time earlier than the start time.
- Reject a start time in the past.
- Reject overlapping reservations when the time-slot quantity is exhausted.
- Allow a user to cancel only a pending reservation.
- Allow completion only for an approved reservation.
- Confirm approval and rejection create notifications.

## Authorization

- Anonymous users can only access login and registration.
- Normal users cannot add, edit, or remove equipment.
- Normal users cannot approve or reject reservations.
- Normal users cannot access dashboard, users, or operation logs.
- A normal user cannot read another user's reservations.

## Collaboration

- Add a device comment.
- Reply to a comment.
- Like and dislike a comment.
- Switch from like to dislike without double counting.
- Send messages between two normal users.
- Send messages between a normal user and an administrator.

## Administration

- View dashboard statistics.
- Search equipment by name, model, lab, and description.
- Edit and take equipment offline.
- Enable and disable normal user accounts.
- Review operation logs.
- Export reservation CSV data.

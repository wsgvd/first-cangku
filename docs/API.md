# Lab Reservation API

Base URL: `/api`

## Authentication

- `POST /user/login` - Login with `username` and `password`.
- `POST /user/register` - Register with `username`, `password`, and optional `phone`.
- `GET /user/me` - Get the current user's ID, nickname, avatar, role, and account information.
- `PUT /user/me` - Update the current user's `nickname` and `avatar`.
- Send the returned token as `Authorization: Bearer <token>`.

## Equipment

- `GET /equipment/list` - List available equipment.
- `GET /equipment/{id}` - Get equipment details.
- `POST /equipment/add` - Admin: add equipment.
- `PUT /equipment/update` - Admin: update equipment.
- `DELETE /equipment/{id}` - Admin: take equipment offline.

## Reservations

- `POST /reservation/create` - Create a reservation for the current user.
- `GET /reservation/user/{userId}` - Get reservations for the current user; admins may inspect another user.
- `GET /reservation/pending` - Admin: list pending reservations.
- `PUT /reservation/approve/{id}?approverId={id}` - Admin: approve.
- `PUT /reservation/reject/{id}?approverId={id}&reason={reason}` - Admin: reject.
- `PUT /reservation/cancel/{id}` - Cancel a pending reservation.
- `PUT /reservation/complete/{id}` - Mark an approved reservation complete.

## Collaboration

- `GET /comments/equipment/{equipmentId}` - List comments and replies.
- `POST /comments` - Add a comment or reply with `equipmentId`, optional `parentId`, and `content`.
- `POST /comments/{id}/vote?type=LIKE|DISLIKE` - Like or dislike a comment.
- `GET /chat/conversation?otherUserId={id}` - Read a conversation.
- `POST /chat/send` - Send a message with `receiverId` and `content`.

## Administration

- `GET /dashboard/overview` - Admin dashboard statistics.
- `GET /user/list` - Admin user list without password fields.
- `PUT /user/{id}/status?status=0|1` - Admin enable or disable a user.
- `GET /operation-logs` - Admin operation logs.
- `GET /notifications/user/{userId}` - Read user notifications.

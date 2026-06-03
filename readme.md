# De

`De` is a campus discussion app demo built by `404 Sleep Not Found`.

It combines a student forum with moderation tools and a playful school-token market. Users can switch between campus channels, post content with images, browse threaded replies, and interact with activity-driven rankings and tokens.

## What It Does

- Multi-campus discussion channels with distinct visual styles
- Post creation with optional image attachments
- Expandable and collapsible comment threads
- Member mode and admin mode
- Report queue for admins to review reported replies
- Hide and restore moderation actions for inappropriate content
- School tokens powered by a daily heat index
- Leaderboard based on token performance
- Daily balance reset so the market stays playable

## Demo Flow

- Log in with the demo account
- Choose `Member` or `Admin`
- Browse posts in different school channels
- Report replies as a member
- Open the moderation queue as an admin
- Trade school tokens and check the leaderboard

## Demo Account

- Username: `1234`
- Password: `1234`

## Tech Stack

- Java
- Android SDK
- Gradle
- Custom moderation and data-structure modules

## Project Structure

- `android/` Android app source and resources
- `android/app/src/main/java/com/example/myapplication/` UI, pages, and app logic
- `android/app/src/main/java/moderation/` report, hide, and queue logic
- `app/src/` original course-side Java modules kept in the repository

## Run

1. Open `android/` in Android Studio.
2. Sync Gradle.
3. Run the app on an emulator or Android device.

You can also build from the command line:

```bash
cd android
./gradlew assembleDebug
```

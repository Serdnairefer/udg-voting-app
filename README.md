# UDG Student Council Online Voting App

An Android mobile application built for **Universidad de Guadalajara (UDG)** student council elections, enabling secure voter authentication, single-vote enforcement, and real-time ballot tracking.

## Tech Stack
* **Language:** Java
* **Platform:** Android SDK (Android Studio)
* **Backend & Cloud Services:** Google Firebase (Firebase Authentication, Cloud Firestore)

## Key Features & Architecture

### 1. Asynchronous Voter Authentication
* Uses **Firebase Authentication** (`signInWithEmailAndPassword`) to verify eligible student credentials.
* Implements chained asynchronous `Task` callbacks with dedicated `OnSuccessListener` and `OnFailureListener` handlers to manage session state, route authenticated voters to the active ballot, and surface clear error feedback on failed logins.

### 2. Vote Integrity & Duplication Prevention
* Stores cast ballots in a **Cloud Firestore** `votes` collection where every document ID is explicitly mapped to the authenticated voter's unique identifier (`user.getUid()`).
* Before submitting a ballot, the client queries the `votes` collection for an existing document matching the user's UID—enforcing a strict **one-person, one-vote** rule and blocking duplicate submissions at the application and database levels.
* Server side validation enforces vote duplication prevention by applying (`request.auth != null && request.auth.uid == userId && !exists(/databases/$(database)/documents/votes/$(userId))`)

### 3. Real-Time Ballot & Tally Management
* Leverages Cloud Firestore's document-oriented data model for low-latency vote persistence and structured candidate data retrieval.

## Screenshots
| Login Screen | Active Ballot | Vote Confirmation / Results |
| :---: | :---: | :---: |
| ![Login](docs/screenshots/login.PNG) | ![Ballot](docs/screenshots/voting.PNG) | ![Confirmation](docs/screenshots/results.PNG) |

## Getting Started

### Prerequisites
* Android Studio (Ladybug or newer recommended)
* Android SDK (API Level 24+)
* A Firebase project with **Email/Password Authentication** and **Cloud Firestore** enabled

### Local Setup
1. **Clone the repository:**
   ```bash
   git clone [https://github.com/your-username/udg-voting-app.git](https://github.com/your-username/udg-voting-app.git)
   cd udg-voting-app

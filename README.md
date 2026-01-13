# Railway Management App - Android

An Android application for railway ticket booking and management, migrated from a JavaFX desktop application.

## Features

### User Features
- **User Registration & Login**: Firebase Authentication with email/password
- **Train Search**: Search trains by source, destination, and travel date
- **Seat Selection**: Interactive seat grid with class selection (AC1, AC2, AC3, Sleeper)
- **Booking**: Book multiple seats with real-time availability updates
- **PDF Tickets**: Generate and share PDF tickets after booking

### Admin Features
- **Admin Login**: Secure admin access with hardcoded credentials
- **Train Management**: Add and delete trains from the system
- **Seat Monitoring**: View seat occupancy for any train on any date

## Tech Stack

- **Language**: Java 11
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: MVVM (Model-View-ViewModel)
- **UI**: Material Design 3, ViewBinding
- **Navigation**: Jetpack Navigation Component with SafeArgs
- **Backend**: Firebase (Authentication + Firestore)
- **PDF Generation**: Android PdfDocument API

## Project Structure

```
app/src/main/java/com/example/railwaymanagementapp/
├── data/
│   ├── model/
│   │   ├── User.java
│   │   ├── Train.java
│   │   └── Booking.java
│   └── repository/
│       ├── AuthRepository.java
│       ├── TrainRepository.java
│       └── BookingRepository.java
├── ui/
│   ├── adapter/
│   │   ├── TrainAdapter.java
│   │   ├── AdminTrainAdapter.java
│   │   ├── SeatAdapter.java
│   │   └── SeatViewAdapter.java
│   ├── admin/
│   │   ├── AdminLoginFragment.java
│   │   ├── AdminDashboardFragment.java
│   │   ├── AdminDashboardViewModel.java
│   │   ├── TrainSeatsFragment.java
│   │   └── TrainSeatsViewModel.java
│   ├── auth/
│   │   ├── LoginFragment.java
│   │   ├── LoginViewModel.java
│   │   ├── RegisterFragment.java
│   │   └── RegisterViewModel.java
│   └── user/
│       ├── UserDashboardFragment.java
│       ├── UserDashboardViewModel.java
│       ├── SeatSelectionFragment.java
│       └── SeatSelectionViewModel.java
├── util/
│   ├── Constants.java
│   ├── Result.java
│   └── PdfGenerator.java
└── MainActivity.java
```

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### Firebase Setup

1. **Create Firebase Project**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Click "Add project" and follow the setup wizard
   - Enable Google Analytics (optional)

2. **Add Android App to Firebase**
   - In Firebase Console, click "Add app" → Android
   - Package name: `com.example.railwaymanagementapp`
   - Download `google-services.json`
   - Place it in `app/` directory

3. **Enable Authentication**
   - In Firebase Console → Authentication → Sign-in method
   - Enable "Email/Password" provider

4. **Create Firestore Database**
   - In Firebase Console → Firestore Database
   - Click "Create database"
   - Start in test mode (for development)
   - Choose a region close to your users

5. **Firestore Security Rules** (for production)
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       // Users can read/write their own data
       match /users/{userId} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
       
       // Anyone authenticated can read trains
       match /trains/{trainId} {
         allow read: if request.auth != null;
         allow write: if false; // Admin only via backend
       }
       
       // Users can read/write their own bookings
       match /bookings/{bookingId} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```

### Build & Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Ensure `google-services.json` is in `app/` folder
4. Run on emulator or physical device

## Admin Credentials

Default admin login:
- **Username**: `admin`
- **Password**: `admin123`

> ⚠️ Change these credentials in `Constants.java` for production use.

## Firestore Data Structure

### Collections

**users**
```json
{
  "userId": "firebase_uid",
  "name": "John Doe",
  "email": "john@example.com",
  "mobile": "1234567890",
  "nid": "NID123456"
}
```

**trains**
```json
{
  "trainId": "auto_generated",
  "name": "Express 101",
  "from": "Dhaka",
  "to": "Chittagong",
  "departureTime": "08:00"
}
```

**bookings**
```json
{
  "bookingId": "auto_generated",
  "trainId": "train_id",
  "trainName": "Express 101",
  "userId": "user_id",
  "userName": "John Doe",
  "from": "Dhaka",
  "to": "Chittagong",
  "seats": ["AC1-1", "AC1-2"],
  "seatClass": "AC1",
  "pricePerSeat": 500,
  "totalPrice": 1000,
  "travelDate": "2024-01-15",
  "departureTime": "08:00",
  "bookingDate": "2024-01-10T14:30:00"
}
```

## Seat Classes & Pricing

| Class | Price (BDT) | Seats |
|-------|-------------|-------|
| AC1   | 500         | 20    |
| AC2   | 400         | 20    |
| AC3   | 300         | 20    |
| Sleeper | 200       | 20    |

Total seats per train: 80 (20 per class)

## License

This project is for educational purposes.

## Migration Notes

This app was migrated from a JavaFX desktop application with the following changes:
- JavaFX FXML → Android XML Layouts
- SceneSwitcher → Navigation Component
- Firebase REST API → Firebase Android SDK
- Platform.runLater → LiveData observers
- iTextPDF → Android PdfDocument API

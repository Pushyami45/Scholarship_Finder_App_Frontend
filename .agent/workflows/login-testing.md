---
description: How to test the login functionality of the ScholarshipFinder app
---

# Login Testing Workflow

This workflow documents the complete app navigation flow and how to test the login functionality.

## App Navigation Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    APP LAUNCH                               │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   SplashActivity                            │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ Is User Logged In?                                  │   │
│  │   YES + Profile Complete → HomeActivity             │   │
│  │   YES + Profile Incomplete → BasicProfileActivity   │   │
│  │   NO → Show Splash Screen with 3 Options            │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  3 Options:                                                 │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐          │
│  │ Get Started │ │   Login     │ │ Admin Login │          │
│  └─────────────┘ └─────────────┘ └─────────────┘          │
│         │               │               │                   │
└─────────│───────────────│───────────────│───────────────────┘
          │               │               │
          ▼               │               │
┌─────────────────────┐   │               │
│ EnterDetailsActivity│   │               │
│ (Enter Details      │   │               │
│  Splash Screen)     │   │               │
└─────────────────────┘   │               │
          │ Next          │               │
          ▼               │               │
┌─────────────────────┐   │               │
│SmartFilteringActivity│  │               │
│ (Smart Filtering     │  │               │
│  Splash Screen)      │  │               │
└─────────────────────┘   │               │
          │ Click to      │               │
          │ Login         │               │
          ▼               ▼               ▼
┌─────────────────────────────────────────────────────────────┐
│                    RegisterActivity                         │
│                    (Registration Page)                      │
└─────────────────────────────────────────────────────────────┘
          │                               
          │ Already have account? Login   
          ▼                               
┌─────────────────────────────────────────────────────────────┐
│                     LoginActivity                           │
│            (Student toggle / Admin toggle)                  │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│               Profile Complete?                             │
│   YES → HomeActivity                                        │
│   NO  → BasicProfileActivity → ... → HomeActivity           │
└─────────────────────────────────────────────────────────────┘
```

## Onboarding Flow (Get Started Path)

1. **SplashActivity** - Welcome screen with app logo
   - Click "Get Started" → EnterDetailsActivity

2. **EnterDetailsActivity** - Enter Details splash screen
   - Click "Next" → SmartFilteringActivity
   - Click "Back" → Returns to SplashActivity

3. **SmartFilteringActivity** - Smart Filtering splash screen
   - Click "Click to Login" → RegisterActivity
   - Click "Back" → Returns to EnterDetailsActivity

4. **RegisterActivity** - User registration form
   - Fill form and register → BasicProfileActivity
   - Click "Already have account? Login" → LoginActivity

## Prerequisites

1. **Backend Server Running**: Ensure XAMPP/WAMP is running with Apache and MySQL services started
2. **Database Setup**: The `scholarshipfinder` database must exist with the `students` and `admins` tables
3. **PHP Files Deployed**: Copy all files from `app/src/phpfiles/` to your XAMPP htdocs folder under `scholarshipfinder/`

## Building the App

// turbo
1. Build the debug APK:
```bash
.\gradlew.bat assembleDebug
```

// turbo
2. Install on connected device:
```bash
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Testing App Flow

### Test Case 1: Complete Onboarding Flow
1. Fresh install / Clear app data
2. Launch app → SplashActivity appears
3. Click "Get Started" → EnterDetailsActivity appears
4. Click "Next" → SmartFilteringActivity appears
5. Click "Click to Login" → RegisterActivity appears
6. **Expected**: Complete onboarding journey works

### Test Case 2: Direct Login (Existing User)
1. From SplashActivity, click "Login"
2. **Expected**: LoginActivity opens with Student toggle selected
3. Enter credentials and login

### Test Case 3: Admin Login
1. From SplashActivity, click "Admin Login"
2. **Expected**: LoginActivity opens with Admin toggle pre-selected

### Test Case 4: Already Logged In
1. Login successfully with complete profile
2. Close and reopen app
3. **Expected**: Skips to HomeActivity directly

### Test Case 5: Back Navigation
1. Go through: Splash → EnterDetails → SmartFiltering
2. Click Back on SmartFiltering → Returns to EnterDetails
3. Click Back on EnterDetails → Returns to Splash
4. **Expected**: Back navigation works correctly

## Key Files

| Screen | Activity File | Layout File |
|--------|---------------|-------------|
| Splash | `SplashActivity.kt` | `activity_splash.xml` |
| Enter Details | `EnterDetailsActivity.kt` | `activity_enter_details.xml` |
| Smart Filtering | `SmartFilteringActivity.kt` | `activity_smart_filtering.xml` |
| Register | `RegisterActivity.kt` | `activity_register.xml` |
| Login | `LoginActivity.kt` | `activity_login.xml` |
| Home | `HomeActivity.kt` | `activity_home.xml` |

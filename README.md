Pocket Vault: Your All-in-One Pocket Application
✨ Overview
Pocket Vault is a secure, all-in-one Android application designed to help users manage and organize their important digital assets and personal finance records in a single, safe place. The application provides dedicated modules for securing photos, documents (PDFs), bills/receipts, and tracking income and expenses.

🔑 Features
This application combines multiple utilities into one secure platform, focusing on organization and financial tracking:

📸 Photos & Receipts Management
Secure Storage: Upload and store personal images and photos with descriptive titles and descriptions.
CRUD Operations: Full functionality to view, upload (UplaodActivity), edit (UpdateActivity), and delete (DetailActivity) saved photos.
Search Functionality: Easily search through saved images by title.

📄 Documents (PDFs) Storage
PDF Upload: Upload PDF files with an associated description to Firebase Storage.
PDF Listing & Viewing: View a list of all uploaded PDFs (AllPdfsActivity), search through them, and view/download the file via a dedicated PDF Viewer.
Bulk Deletion: Supports selecting and deleting multiple PDFs at once.

🧾 Bills Tracking
Bill Entry: Record bills/receipts including an image of the receipt, name, amount, date, and description.
Management: View all bills in a scrollable list, view details (BillDetailActivity), and perform updates or deletions (BillUpdateActivity).

💰 Financial Tracking & Analysis
Income/Expense Logging: Dedicated module to record financial transactions as either "Income" or "Expense".
Visualization: Displays a Pie Chart summary of total income vs. total expense on the main account screen.
Date Range Analysis: Provides an AnalysisActivity to query and calculate total income or total expense within a specific start and end date range.

👤 User & Security
Authentication: Uses Firebase Authentication for secure email/password signup and login.
Email Verification: Enforces email verification before a user can log in.
Profile Management: Users can update their phone number, gender, and profile picture within the settings.

🛠️ Technology Stack
Platform: Android (Java)
Backend & Database:
Firebase Authentication: User sign-up, sign-in, and security.
Firebase Realtime Database: Used for storing metadata related to Photos, Bills, and Documents.
Firebase Cloud Firestore: Used for storing and querying financial tracking data (Income/Expense).
Firebase Storage: Used for storing large media files like images and PDF documents.

Key Libraries:
Glide: Efficient image loading and caching for photos and receipts.
MPAndroidChart (Inferred): Used for rendering the Pie Chart visualization in the financial tracking module.
FloatingActionButton (clans.fab): For nested floating action buttons used in detail views.

⚙️ Setup and Installation
Prerequisites
Android Studio (Latest Version)

A Firebase Project with:
Firebase Authentication (Email/Password Sign-in enabled).
Firebase Realtime Database enabled.
Firebase Cloud Firestore enabled.
Firebase Storage enabled.

The google-services.json file placed in the app/ directory.

Steps
Clone the repository:

Bash

git clone [your-repo-url]
cd PocketVault
Open in Android Studio: Open the project directory in Android Studio.
Sync Gradle: Allow Android Studio to sync the project with the required dependencies.
Run: Build and run the app on an emulator or physical device.
 

🧑‍💻 Developer
Developed by: Alisha Khan Version: 1.0 Source code structure indicates development in Java for Android.

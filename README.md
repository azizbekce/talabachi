<div align="center">
  <h1>🎓 Talabachi</h1>
  <p><strong>A simple offline student companion app for Uzbekistan</strong></p>

  <img src="https://via.placeholder.com/800x400/3F51B5/FFFFFF?text=Talabachi+App" alt="Talabachi Banner" width="800"/>

  <p>
    <a href="https://github.com/azizbekce/talabachi/releases/latest">
      <img src="https://img.shields.io/github/v/release/azizbekce/talabachi?color=3F51B5" alt="Latest Release">
    </a>
    <a href="https://github.com/azizbekce/talabachi/stargazers">
      <img src="https://img.shields.io/github/stars/azizbekce/talabachi?style=social" alt="Stars">
    </a>
  </p>

  <p>
    Uzbek / Russian / English • Dark Mode • Notifications • No Ads
  </p>
</div>

## About Talabachi

**Talabachi** is a lightweight, completely offline mobile app designed to make student life easier in Uzbekistan.

It helps you:
- Build and view your weekly class timetable
- Save teachers with direct calling
- Set assignment reminders with exact-time notifications
- Switch between 3 languages
- Use dark mode
- Clear all data when needed

The app starts completely empty — you fill it with your own schedule and teachers. No internet, no ads, no tracking.

## Key Features

- **Timetable**  
  Weekly schedule with 4 pairs (08:30–14:50)  
  Swipe between days + week navigation buttons  
  Notifications: 5 minutes before class + when class starts

- **Teachers**  
  Save name, subject, type (lecture/practice/lab), phone  
  One-tap call button  
  Delete teachers

- **Reminders**  
  Add assignments with subject, note, date & time  
  Notifications at the exact time  
  Red badge on tab when new reminders exist

- **Settings**  
  Language: Uzbek / Русский / English  
  Dark mode toggle  
  Clear all data (with confirmation)

## Tech Stack

- Language: Java  
- Minimum SDK: Android 8.0 (API 26)  
- UI: Material 3 + View Binding  
- Navigation: Jetpack Navigation + Bottom Navigation View  
- Storage: SQLite (local database)  
- Notifications: AlarmManager  
- Localization: 3 languages (uz, ru, en)  
- Theme: DayNight support

## Installation

1. Clone the repo
   ```bash
   git clone https://github.com/azizbekce/talabachi.git

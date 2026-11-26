# 🎓 TAMS: Teaching Assistant Management System

![Java](https://img.shields.io/badge/Java-19-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-19-007396?style=flat-square)
![JFoenix](https://img.shields.io/badge/UI-JFoenix-blueviolet?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)

**TAMS** is a desktop app for managing **teaching assistants (TAs)** at a university. Students apply to become TAs, faculty pick TAs for their course sections, and the admin runs the whole process: accounts, sections and when TA selection is open. 🧑‍🏫👩‍🎓

It's built with **JavaFX + JFoenix** on top of **MySQL**, sends **email notifications** through Gmail, and even has a small built-in **chat** between the admin and faculty.

---

## 👥 Three roles

### 🛡️ Admin
- Create **student** and **faculty** accounts (with profile photo), and the new user gets an email
- Enter **section data**: course, title, section, time and number of students
- Turn **TA selection time** ON or OFF and add other administrators
- Chat with faculty

### 👨‍🏫 Faculty
- See their sections and **select a TA** for each one
- Candidate students are listed **by CGPA**, with completed credits and whether they want to be a TA
- Chat with the admin

### 🧑‍🎓 Student
- **Apply for TA**, or withdraw the application
- See TA status and details once selected

### 🔐 For everyone
- Login with ID and password
- **Forgot password** flow: a recovery code is emailed, then you set a new password
- **Profile page** with photo and **change password** (with an email confirmation)

## 🛠️ Tech stack

| Area | Tools |
| ---- | ----- |
| Language | Java 19 |
| UI | JavaFX 19 + FXML, JFoenix |
| Database | MySQL (JDBC, MySQL Connector/J 8) |
| Email | JavaMail (Gmail SMTP) |
| Chat | Java TCP sockets |
| Build | Maven |
| Config | `.env` file read by a small `Env` helper class |

## 🚀 Getting started

**Requirements:** JDK 19+, Maven and a running MySQL server.

1. Clone the repo:

   ```bash
   git clone https://github.com/abdullahaljubayer-101/teaching-assistant-management-system.git
   cd teaching-assistant-management-system
   ```

2. Create your `.env` in the project root:

   ```bash
   cp .env.example .env
   ```

   ```env
   DB_URL=jdbc:mysql://localhost:3307/tams
   DB_USERNAME=root
   DB_PASSWORD=

   MAIL_USERNAME=you@gmail.com
   MAIL_PASSWORD=your_gmail_app_password
   ```

   > 💡 For Gmail, use an [App Password](https://support.google.com/accounts/answer/185833), not your normal password.

3. Create a MySQL database called `tams` with the `admin`, `faculty`, `student` and `classes` tables. *(The SQL schema isn't in the repo yet.)*

4. Open the project in **IntelliJ IDEA**, add the jars in `lib/` (JFoenix, JavaMail, Activation, MySQL Connector) as a project library, and run `Login.java`. Keep the working directory set to the project root so the app can find `.env`.

   > ⚠️ The jars in `lib/` aren't listed in `pom.xml` yet, so a plain `mvn javafx:run` won't build on its own.

## 📁 Project structure

```text
src/main/
├── java/com/tams/tams/
│   ├── Login.java                    # App entry point
│   ├── LoginController.java, ResetController.java
│   ├── AdminController.java, CreateStudentACController.java, CreateFacultyACController.java,
│   │   SectionDataEntryController.java, TAAdminController.java
│   ├── FacultyController.java, TAFacultyController.java
│   ├── StudentController.java, ApplyForTAController.java, TAStudentController.java
│   ├── *ProfileController.java       # Profiles + change password
│   ├── Server.java, Client.java      # Chat over sockets
│   ├── DBConnection.java             # MySQL helper
│   ├── EmailSender.java              # Gmail notifications
│   └── Env.java                      # Reads .env
└── resources/com/tams/tams/          # FXML screens
lib/                                  # Extra jars
.env.example
```

---

Made by **Abdullah Al Jubayer** · [GitHub](https://github.com/abdullahaljubayer-101) · [Portfolio](https://abdullahaljubayer.com)

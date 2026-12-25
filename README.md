# 🎓 Teaching Assistant Management System

<p>
  <img alt="Java 21+" src="https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="JavaFX" src="https://img.shields.io/badge/desktop_app-JavaFX-B84F14?style=for-the-badge">
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-optional-4479A1?style=for-the-badge&logo=mysql&logoColor=white">
  <img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-3FB950?style=for-the-badge">
</p>

A desktop app that helps a university choose teaching assistants (TAs). Students apply, a faculty member picks one TA for each class, and the admin runs the whole process.

I built the first version around the end of 2022. Later I rebuilt it with safer passwords, a cleaner design and no setup.

### 🔗 [Try the live demo](https://tams-javafx.vercel.app)

It runs in your browser, nothing to install. It works best on a computer, and the first start can take up to a minute. The free demo starts fresh after 5 to 10 minutes.

| Log in as | ID | Password |
| --- | --- | --- |
| Admin | `admin` | `1234` |
| Faculty | `faculty1` | `1234` |
| Student | `student3` | `1234` |

All people in the app are made up.

## 📸 Screenshots

![Sections page with courses, class times and their teaching assistants](screenshots/sections.png)

| Picking a TA | Chat |
| --- | --- |
| ![Faculty member choosing a section and a student](screenshots/faculty.png) | ![Chat between the admin and a faculty member](screenshots/chat.png) |

## ✨ What it does

**🛡️ Admin**

- Create student and faculty accounts, with a photo
- Add course sections and see who their TAs are
- Open or close the TA selection, and choose who picks the TAs

**👩‍🏫 Faculty**

- See the students who applied, with the best CGPA first
- Pick one TA for each section

**🧑‍🎓 Student**

- Apply for TA with a CGPA of 3.50 or more and at least 80 credits
- See the section after being picked

**🔐 Everyone**

- Change the password, or reset it with a code from an email
- Chat between the admin and a faculty member

## 🚀 Run it on your computer

You need [Java 21 or newer](https://adoptium.net). Everything else is downloaded the first time.

```bash
git clone https://github.com/abdullahaljubayer-101/teaching-assistant-management-system.git
cd teaching-assistant-management-system
./mvnw javafx:run
```

On Windows, use `mvnw.cmd javafx:run` for the last line.

Log in with an account from the table above. To try the chat, press **Open another window** on the login page and log in as the admin in one window and `faculty1` in the other.

Your data is saved in the `data` folder. Delete that folder to start again with the sample data.

<details>
<summary><b>Optional: MySQL and real emails</b></summary>

<br>

The app has its own small database, and it shows emails on the screen instead of sending them. To use MySQL or send real emails from Gmail, copy the settings file and fill in what you need:

```bash
cp .env.example .env
```

For Gmail, use an [app password](https://support.google.com/accounts/answer/185833), not your normal password.

</details>

## 📂 What's inside

```text
teaching-assistant-management-system/
├── src/main/
│   ├── java/tams/
│   │   ├── Main.java      # starts the app
│   │   ├── ui/            # what happens on each screen
│   │   ├── store/         # reads and writes the database
│   │   ├── chat/          # the chat
│   │   ├── mail/          # sends emails
│   │   └── model/         # students, faculty and sections
│   └── resources/tams/    # how the screens look, and the database tables
├── web/                   # puts the same app on a web page
└── screenshots/
```

## 🧠 What I practiced

- Giving every role its own pages and rules
- Working with an SQL database from Java
- Saving passwords as hashes, so nobody can read them
- Sending messages between two windows with sockets

The live demo runs the real app on a small server and shows it in the browser with [noVNC](https://novnc.com).

## 📄 License

[MIT](LICENSE). You are free to use, change and share this code.

---

Made by **Abdullah Al Jubayer** · [GitHub](https://github.com/abdullahaljubayer-101) · [Portfolio](https://abdullahaljubayer.com)

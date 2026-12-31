# ChatApp – Real-Time Chat Application

A full-stack real-time messaging application developed using **React.js, Spring Boot, and MySQL**. ChatApp enables users to connect, exchange private messages, and communicate in groups through a secure and interactive messaging platform.

## Overview

ChatApp is designed to provide a seamless communication experience with user authentication, private conversations, group messaging, and real-time updates. The application follows a frontend-backend architecture, with React handling the user interface and Spring Boot managing backend operations and APIs.

## Key Features

- **User Registration & Login:** User signup and login functionality.
- **JWT Authentication:** Secure authentication and protected application access.
- **One-to-One Messaging:** Private conversations between individual users.
- **Group Chat:** Create and participate in group conversations.
- **Real-Time Messaging:** WebSocket-based communication.
- **Online/Offline Status:** Displays user availability.
- **Message Read Receipts:** Indicates message-reading status.
- **Profile Management:** Manage user profile information.

## Technology Stack

| Category | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML5, CSS3 |
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT |
| Communication | WebSocket |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Version Control | Git, GitHub |

## Project Architecture

The application is divided into two main parts:

**Frontend**
- Built with React.js.
- Handles user interaction and application UI.
- Communicates with backend services.

**Backend**
- Developed using Spring Boot.
- Handles authentication, business logic, and messaging operations.
- Uses MySQL for persistent data storage.
- Supports real-time communication through WebSocket.

## Project Structure

```text
ChatApp/
│
├── Backend/
│   ├── src/
│   ├── pom.xml
│   └── ...
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── ...
│
├── .gitignore
└── README.md
```

## Getting Started

Follow these instructions to run the project locally.

### Prerequisites

Make sure the following tools are installed:

- Java JDK
- Node.js and npm
- MySQL Server
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/bhavana30122005/ChatApp.git
cd ChatApp
```

### 2. Database Configuration

1. Start your MySQL server.
2. Create a database named `chat_app_backend`.
3. Configure the database connection in `Backend/src/main/resources/application.properties`.
4. Set the `DB_PASSWORD` environment variable to your MySQL password.

**Note:** Keep database credentials private. Do not commit passwords or other sensitive information to GitHub.

### 3. Run the Backend

Open the `Backend` folder in IntelliJ IDEA or your preferred IDE.

Run the Spring Boot application.

Alternatively, from the Backend directory, use:

```bash
.\mvnw.cmd spring-boot:run
```

### 4. Run the Frontend

Open a new terminal:

```bash
cd frontend
npm install
npm start
```

Open the local URL displayed in the terminal to access the application.

## Future Enhancements

The following features are planned for future development:

- **File Sharing:** Share images and documents within conversations.
- **Typing Indicators:** Display when another user is typing.
- **Push Notifications:** Notify users about incoming messages.
- **Message Search:** Search messages within conversations.
- **Message Editing and Deletion:** Provide options to edit or delete sent messages.
- **Emoji Reactions:** React to messages using emojis.
- **Dark Mode:** Add theme customization.
- **Voice and Video Calling:** Introduce audio and video communication.

## Learning Outcomes

Through this project, I explored and practised:

- Full-stack application development.
- REST API development using Spring Boot.
- Authentication and authorization using JWT.
- Database integration using MySQL and JPA.
- Real-time communication using WebSocket.
- Frontend and backend integration.

## Author

**Bhavana Gupta**

GitHub: [@bhavana30122005](https://github.com/bhavana30122005)


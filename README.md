# PlanEase

PlanEase is a web-based event planning and management system designed primarily for weddings, but adaptable for any type of event.  
The platform allows users to efficiently organize every aspect of their event — from guest lists and vendor management to seating arrangements and budget tracking — all in one intuitive interface.

---

## Overview

PlanEase simplifies the complex process of event organization by providing a structured and visual platform for planning.  
Users can register, create personalized events, manage guest attendance, track expenses, visualize budgets, and even generate reminders — all within a clean, modern web interface.

---

## Current Features

- **User Authentication** – registration and login pages with validation.  
- **Guest Management** – add, edit, and remove guests; track RSVP status (attending, not attending, pending).  
- **Vendor Management** – add, update, and view event vendors such as photographers, florists, and DJs.  
- **Expense Management** – record, edit, and delete expenses; organize them by category; view total and remaining budgets.  
- **Visual Summary Dashboard** – dynamic charts summarizing spending, attendance, and category breakdowns.  
- **Event Checklist** – track tasks and event progress.  
- **Seating Arrangement** – (in progress) an interactive interface to design and view seating plans for each event.  
---

## Future Plans:
    - Finalize seating arrangement module.
    - Integrate Twilio for automated SMS reminders.
    - Add event timeline visualization.
    - Connect to MySQL database for persistent storage

## Tech Stack

- **Language:** Java 17  
- **Framework:** Spring Boot (MVC, Thymeleaf)  
- **Frontend:** HTML, CSS, JavaScript  
- **Build Tool:** Maven  
- **IDE:** Visual Studio Code / Eclipse  
- **Version Control:** Git & GitHub  

---

## Installation and Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/yourusername/PlanEase.git
   cd PlanEase

2. **Build and run the Spring Boot application:**
    mvn clean install
    mvn spring-boot:run
3. **Access the web application:**
    Once the build completes successfully, open your browser and go to:
    http://localhost:8080
    




## Project Structure

PlanEase/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/planease/        # Backend logic (controllers, services, models)
 │   │   └── resources/                # Templates (Thymeleaf), application.properties
 │   └── test/                         # Unit tests
 ├── pom.xml                           # Maven dependencies
 ├── README.md                         # Project documentation
 └── .gitignore



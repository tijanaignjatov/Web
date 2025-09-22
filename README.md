# RAF Event Booker

**RAF Event Booker** is an online platform for **Event Management (EMS)** and **public event browsing**.  
This project was developed as part of the **Web Programming course at RAF**.  

---

## Project Overview

The platform consists of two parts:

1. **Event Management System (EMS)** – available only to authenticated users with specific roles:
   - **Event Creator** – can create, edit, and delete events, as well as manage comments.
   - **Admin** – has all event creator permissions, plus full user management.

2. **Public Event Platform** – available to all visitors:
   - Browse all events, details, categories, and tags.
   - Search and filter events.
   - Comment, like/dislike.
   - RSVP for events (if capacity is defined).

---

## Entities

- **User** – first name, last name, email, user type (*event creator*, *admin*), status, password (hashed).  
- **Category** – unique name and description (e.g., concert, workshop, conference).  
- **Event** – title, description, date, location, category, author, tags, capacity, view count.  
- **Tag** – keywords describing the event.  
- **Comment** – author’s name, text, date, like/dislike count.  
- **RSVP** – user registration for an event with timestamp.  

---

## Features

### EMS (for authenticated users)
- Authentication and authorization.  
- Manage categories (add, edit, delete).  
- Manage events (create, edit, delete, search).  
- Manage users (admin only).  

### Public Platform
- Browse events (latest, most viewed, by category, by tags).  
- Detailed event view.  
- Comments and reactions (like/dislike).  
- RSVP with optional capacity limit.  
- “Read more…” section with related events by tags.  
- Sidebar block with top 3 events by reactions.  

---

## Technologies

- **Frontend**: React (Vite), HTML, CSS  
- **Backend**: Java (JAX-RS / Spring Boot) or NodeJS/SparkJava (depending on implementation)  
- **Database**: MySQL / PostgreSQL (relational database)  
- **Tools**: Maven, IntelliJ IDEA, Git, GitHub  


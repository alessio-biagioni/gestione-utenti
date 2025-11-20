# 📘 Gestione Utenti – Applicazione Full Stack  
_Sviluppato da Alessio Biagioni_

## 📖 Panoramica
Gestione Utenti è un’applicazione **full-stack** composta da:

- **Backend**: Spring Boot 3.5.x  
- **Frontend**: HTML/CSS/JavaScript  
- **Database**: MySQL  
- **Documentazione API**: Swagger (OpenAPI 3)  
- **Autenticazione**: Basic Auth con ruoli `ADMIN` e `USER`

L’app permette di gestire utenti tramite CRUD completo, ricerca avanzata, validazioni e una UI moderna in dark mode.

## 🧩 Struttura del progetto

```
gestione-utenti/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/alessio/...  → Backend
 │   │   ├── resources/
 │   │   │   ├── static/
 │   │   │   │   ├── html/         → login.html, index.html
 │   │   │   │   ├── css/          → style.css
 │   │   │   │   ├── js/           → script.js
 │   │   │   └── application.yml
 │   └── test/
 ├── database.sql
 └── README.md
```

## 🛢 Database

### 📌 Nome Database
```
gestioneutenti
```

### 📦 Script SQL (GestioneUtenti.sql)

Contenuto:

- Drop e creazione database  
- Creazione tabella `utenti`  
- Vincoli: NOT NULL, UNIQUE, AUTO_INCREMENT  
- Codice fiscale case-insensitive  
- Timestamp automatici (`creation_date`, `last_modify_date`)  
- Inserimenti di esempio  

### Estratto del file:

```sql
DROP DATABASE IF EXISTS gestioneutenti;

CREATE DATABASE gestioneutenti
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE gestioneutenti;

CREATE TABLE utenti (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nome VARCHAR(50) NOT NULL,
    cognome VARCHAR(50) NOT NULL,
    codice_fiscale VARCHAR(16) COLLATE utf8mb4_unicode_ci NOT NULL,
    data_nascita DATE NOT NULL,
    creation_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modify_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_codice_fiscale (codice_fiscale)
);
```

## 🔑 Credenziali di accesso

| Ruolo   | Username | Password   |
|---------|----------|------------|
| ADMIN   | admin    | admin123   |
| USER    | user     | user123    |

- ADMIN → CRUD completo  
- USER → sola lettura  

Autenticazione via **Basic Auth**.

## 🚀 Istruzioni di avvio

### 1️⃣ Requisiti
- Java 17+
- Maven 3+
- MySQL 8+
- Browser moderno

### 2️⃣ Import database  
Da MySQL Workbench o CLI:

```
source GestioneUtenti.sql;
```

### 3️⃣ Configurazione `application.yml`

```properties
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/gestioneutenti?useSSL=false&serverTimezone=UTC
    username: root
    password: root

  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        format_sql: true

server:
  error:
    include-message: always
    include-binding-errors: always
    include stacktrace: never
    include-exception: false

```

### 4️⃣ Avvio dell’app

```
mvn clean install
mvn spring-boot:run
```

## 🌐 Frontend

### 🔐 Login
```
http://localhost:8080/html/login.html
```

### 📋 Dashboard
(redirect automatico dopo login)

```
http://localhost:8080/html/index.html
```

Funzionalità:

- CRUD utenti  
- Paginazione  
- Ricerca in tempo reale  
- Ricerca full-text  
- Match esatto codice fiscale  
- Eliminazione con conferma  
- Modal dettagli  
- UI dark mode  

## 📘 Documentazione API (Swagger)

Swagger UI:
```
http://localhost:8080/swagger-ui/index.html
```

API Docs JSON:
```
http://localhost:8080/v3/api-docs
```

## 🧮 Endpoints principali

### 🔵 GET `/utenti`
Lista paginata.

### 🔵 GET `/utenti/{id}`
Dettagli utente.

### 🟣 GET `/utenti/fulltext?query=...`
Ricerca in nome/cognome/codice fiscale.

### 🟣 GET `/utenti/searchExact?codiceFiscale=...`
Match esatto CF.

### 🟢 POST `/utenti`
Creazione (ADMIN).

### 🟡 PUT `/utenti/{id}`
Modifica (ADMIN).

### 🔴 DELETE `/utenti/{id}`
Eliminazione (ADMIN).

## 🔒 Sicurezza

- Basic Auth  
- Ruoli: ADMIN / USER  
- CORS configurato  
- Gestione errori globali via `@RestControllerAdvice`  

## 🧾 Deliverables inclusi

- Backend completo Spring Boot  
- Frontend HTML/CSS/JS  
- Script SQL (`GestioneUtenti.sql`)  
- Documentazione API (Swagger)  
- README.md (questo file)  
- Gestione ruoli  
- Ricerca avanzata  
- Validazioni e gestione eccezioni  

## 👨‍💻 Autore
**Alessio Biagioni**  
Sviluppatore software appassionato di backend e frontend moderni.

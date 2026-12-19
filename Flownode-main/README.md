# Flownode 🌊

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?style=for-the-badge&logo=spring-boot)
![React](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3.4-38B2AC?style=for-the-badge&logo=tailwind-css)
![Ollama](https://img.shields.io/badge/Ollama-Local_LLM-000000?style=for-the-badge&logo=meta)
![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker)

**Flownode** is an advanced, visually stunning Agentic AI Workflow Engine. It allows users to build, orchestrate, and execute complex graphs of AI-driven nodes, executing them autonomously via a robust Spring Boot engine powered by Spring AI and local Ollama models.

---

## 🚀 Quick Start

The entire Flownode stack (Frontend, Backend, and AI Model Engine) is completely containerized. You can spin up the full platform with a single command.

### Prerequisites
- [Docker](https://www.docker.com/) and Docker Compose installed.
- At least 8GB of RAM (for running local Ollama LLMs).

### Run the Platform
1. Clone the repository:
   ```bash
   git clone https://github.com/your-org/flownode.git
   cd flownode
   ```
2. Start the stack:
   ```bash
   docker-compose up --build -d
   ```
3. Access the applications:
   - **Flownode UI (Frontend):** [http://localhost:3000](http://localhost:3000)
   - **API Swagger Docs (Backend):** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
   - **Ollama Engine:** `http://localhost:11434`

---

## 🏗️ Architecture

Flownode is built using a modern, decoupled microservices architecture:

1. **The Backend Engine (Java / Spring Boot 3.2)**
   - Acts as the central orchestrator for Directed Acyclic Graphs (DAGs).
   - Powered by **Spring AI** to seamlessly integrate with LLMs.
   - Handles API Key generation, request authentication, and node execution traces.
   - Built with high-performance async processing using WebFlux and Java 21 Virtual Threads.

2. **The Frontend Platform (React + Vite)**
   - A highly responsive, glassmorphic UI built with TailwindCSS.
   - Features a **Playground** with an integrated Monaco code editor to test workflows.
   - Interactive Node Visualizer to render workflow DAGs dynamically.
   - Secure API Key generation and management interface.

3. **The AI Layer (Ollama)**
   - Completely local, private, and free AI execution.
   - Runs models like `llama3.2` completely offline, ensuring data privacy for corporate workflows.

---

## 📂 Project Structure

```text
flownode/
├── backend/                  # Java Spring Boot application
│   ├── src/main/java/...     # Core Engine, Controllers, Auth Filters
│   ├── pom.xml               # Maven dependencies
│   └── Dockerfile            # Multi-stage JDK 21 build
├── frontend/                 # React SPA
│   ├── src/                  # Pages, Components, Tailwind CSS
│   ├── index.html            # Entry point
│   ├── vite.config.js        # Vite configuration
│   ├── nginx.conf            # Custom Nginx routing configuration
│   └── Dockerfile            # Multi-stage Nginx Alpine build
├── docker-compose.yml        # Orchestrates the DB, API, UI, and Ollama
└── DOCUMENTATION.md          # Comprehensive User Guide
```

---

## 📖 Documentation

For a comprehensive guide on **how to use Flownode**, its vision, and its features, please refer to the [DOCUMENTATION.md](./DOCUMENTATION.md) file.

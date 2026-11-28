# ⚡ PC Bottleneck & Hardware Telemetry Calculator

A full-stack hardware benchmarking web application that calculates and visualizes compute bottlenecks between CPUs and GPUs using normalized performance metrics, real-time animated speedometer telemetry, and dynamic e-commerce upgrade recommendations.

---

## 🚀 Live Demo & Features
- **Skeuomorphic Speedometer UI**: Real-time CSS-animated dial with smooth gradient transitions (Safe / Warning / Critical bottleneck zones).
- **Interactive Component Search**: Dynamic searchable selection filters for CPU and GPU models across 1,000+ benchmark entries.
- **Intelligent Upgrade Recommendation Engine**: Analyzes compute disparities and suggests the top 3 closest upgrade models to eliminate bottlenecking within $\pm10\%$.
- **Live Inventory Telemetry**: Scrapes Indian PC retailers (MDComputers, Vedant) in real-time using Jsoup and generates direct store search queries for Amazon and Flipkart.
- **RESTful API Architecture**: Decoupled backend architecture powered by Java Spring Boot.

---

## 🛠️ Tech Stack
- **Backend**: Java 21, Spring Boot (Spring Web MVC), Jsoup, Gradle
- **Frontend**: HTML5, Skeuomorphic CSS3 (conic-gradients, inset shadows, CSS transforms), Vanilla JavaScript (ES6+ async/fetch)
- **Deployment**: Docker (Multi-stage build), Render / Railway

---

## ⚙️ Running Locally

### Prerequisites
- JDK 21+
- Gradle (Wrapper included)

### Steps
1. **Clone the repository:**
   ```bash
   git clone https://github.com/<YOUR_USERNAME>/pc-bottleneck-calculator.git
   cd pc-bottleneck-calculator
   ```

2. **Run via Gradle:**
   - **Windows:**
     ```powershell
     .\gradlew.bat bootRun
     ```
   - **Linux / macOS:**
     ```bash
     chmod +x gradlew
     ./gradlew bootRun
     ```

3. **Open in Browser:**
   Navigate to [http://localhost:8080](http://localhost:8080)

---

## 🐳 Running with Docker

```bash
# Build the Docker image
docker build -t bottleneck-calculator .

# Run the container
docker run -p 8080:8080 bottleneck-calculator
```
Access at [http://localhost:8080](http://localhost:8080).

---

## 📐 Bottleneck Formula
$$\text{Norm\_CPU} = \frac{\text{CPU Score}}{\text{Max CPU Score}}, \quad \text{Norm\_GPU} = \frac{\text{GPU Score}}{\text{Max GPU Score}}$$

$$\text{Bottleneck \%} = \left( \frac{|\text{Norm\_CPU} - \text{Norm\_GPU}|}{\max(\text{Norm\_CPU}, \text{Norm\_GPU})} \right) \times 100$$

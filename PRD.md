# Product Requirement Document (PRD)
## Project: Jal Sanchay Tracker (Rainwater Harvesting & Sustainability Analytics)

---

### **Document Control**
| **Field** | **Details** |
| :--- | :--- |
| **Project Name** | Jal Sanchay Tracker |
| **Author** | Sudeep |
| **Target Platform** | Android (Kotlin, Jetpack, Room DB) |
| **Status** | Approved / Ready for Reference |
| **Version** | 1.0.0 |
| **Date** | May 21, 2026 |

---

## 1. Executive Summary & Problem Statement

### **1.1 Background**
Water conservation is one of the most critical sustainability goals globally, and particularly in India. While many households install rainwater harvesting systems to capture precipitation, they lack the tools to measure their systems' efficiency or visualize their real-world impact.

### **1.2 The Problem Statement**
Many households have rainwater harvesting structures installed but have **no tangible way to track if they are effective**. Without empirical data on water collected, daily savings, or system capacity, conservation feels abstract, reducing user motivation to maintain and optimize their rainwater harvesting setups.

### **1.3 The Solution (The Vision)**
**Jal Sanchay Tracker** turns rainwater harvesting into a measurable, gamified, and highly educational daily goal. By entering local rainfall levels and their home's rooftop catchment characteristics, users can:
- Instantly calculate and track their **"Water Wealth"** (liters saved).
- Monitor active **Water Tank Capacity** in real-time.
- View their ecological footprint via a personalized **"Impact Score"** that translates savings into equivalent household usage days.
- Analyze monthly trends to plan future resource consumption.

---

## 2. Product Goals & Target Audience

### **2.1 Core Product Goals**
*   **Water Security at Household Level:** Direct contribution to domestic conservation goals by making water accumulation explicit and actionable.
*   **Sustainability Education:** Demystify hydrological terms such as *"Runoff Coefficient"* and *"Catchment Area"* for everyday citizens.
*   **Data-Driven Planning:** Empower users with historical data to inform garden irrigation, greywater recycling, and backup household water planning.

### **2.2 Target Persona**
*   **Primary User:** Homeowners with existing rainwater harvesting systems or those planning to install one.
*   **Secondary User:** Students, environmental enthusiasts, and teachers using the application as a practical tool for sustainability education.

---

## 3. Functional Specifications & User Flows

### **3.1 Setup & Configuration**
Upon starting the application (or via Settings), the user configures their harvesting profile. This profile must be persisted locally using `SharedPreferences`.

*   **Rooftop Catchment Area:** Entered in **Square Feet (sq. ft.)**.
*   **Tank Capacity:** Entered in **Liters**.
*   **Daily Household Water Requirement:** Entered in **Liters/day** (used to calculate the Impact Score).
*   **Runoff Coefficient:** Standardized default of `0.85` (representing typical concrete rooftop efficiency, customizable in advanced settings).

---

### **3.2 Core Dashboard & Live Visuals**
The primary screen serves as the operational hub, providing immediate feedback on active savings and water availability.

*   **Visual Water Tank:**
    *   A custom-styled progress indicator that mimics a physical water tank.
    *   Fills up dynamically in real-time based on the calculated percentage of current water savings relative to the user's defined **Tank Capacity**.
*   **Key Dashboard Metrics:**
    *   **Liters Saved Today:** Shows water harvested from the most recent rainfall entry.
    *   **Total Savings:** Lifetime cumulative water saved by the system.
    *   **Current Water Level:** Active calculated water remaining/stored (resets or consumes relative to usage).

---

### **3.3 Rainfall Logging (Data Entry)**
Users manually record rainfall data to update their savings dashboard.

*   **Rainfall Amount:** Entered manually in **Millimeters (mm)**.
*   **Robust Input Validation:**
    *   Must reject negative numbers, letters, special characters, and empty submissions gracefully.
    *   Display helpful inline error hints when values are invalid.
    *   Automatically clear inputs upon successful logging to enable a clean state.

---

### **3.4 The Impact Score**
To make water saving relatable, raw volume is translated into a human-centric metric:
$$\text{Impact Score (Household Water Days)} = \frac{\text{Total Water Saved (Liters)}}{\text{Average Daily Household Water Requirement (Liters/Day)}}$$

*   *Example:* If a household saves 1,500 liters of water and averages a daily usage of 300 liters, their Impact Score is **5 Days** of complete water self-sufficiency.

---

### **3.5 Historical Analytics & Monthly Reports**
A dedicated reporting interface allows users to review their long-term impact.

*   **Room Database Integration:** Persists every rainfall log entry with:
    *   Unique ID (Primary Key)
    *   Date/Timestamp
    *   Rainfall amount (mm)
    *   Calculated water saved (Liters)
*   **Monthly Aggregate Breakdowns:**
    *   Sum of water saved categorized by month.
    *   Detailed daily list showing history in reverse chronological order (newest first).

---

### **3.6 Sustainability Tips & Best Practices**
An interactive section educating users on maximizing their collection efficiency:
*   Pre-filtration maintenance (cleaning leaves and debris off rooftops).
*   First-flush guidelines (discarding the first 10-15 minutes of rainfall).
*   Storage sterilization techniques.
*   Optimal methods for recycling water in gardening, sanitation, and laundry.

---

## 4. Technical Implementation & Calculations

### **4.1 Mathematical Calculation Engine**
The harvesting calculations are built on standard environmental engineering equations:

$$\text{Water Harvested (Liters)} = \text{Catchment Area (sq. ft.)} \times \text{Rainfall (mm)} \times 0.092903 \times \text{Runoff Coefficient}$$

*   **Conversion Coefficient ($0.092903$):** Converts Rooftop Area from square feet to square meters, ensuring dimensional consistency with rainfall measured in millimeters to output volume directly in liters ($1 \text{ sq. m.} \times 1 \text{ mm} = 1 \text{ Liter}$).
*   **Default Runoff Coefficient ($\text{Cr}$):** set at `0.85` to account for standard concrete roof evaporation and absorption loss.

---

### **4.2 Tech Stack Architecture**
```mermaid
graph TD
    UI[Activity / XML Layouts] --> VM[ViewModel & Calculations]
    VM --> SP[SharedPreferences / Setup Config]
    VM --> Repo[Repository Layer]
    Repo --> Room[Room SQLite Database]
```

*   **Framework:** Native Android, Kotlin
*   **Data Persistence:**
    *   `SharedPreferences` for user metadata (Area, Capacity, Daily Usage).
    *   `Room Database` for time-series rainfall records and calculated savings.
*   **UI Architecture:** XML-based Layouts with standard material components. Highly aesthetic colors, elegant UI elements, and custom progress drawables for the water tank.

---

## 5. Success Criteria & Quality Assurance

*   **Dynamic Visuals:** The progress bar must fill accurately based on real percentage calculations and must adjust automatically if the user modifies their capacity configuration in settings.
*   **Reliable Math Calculations:** Absolute defense against division by zero (e.g., if a user inputs `0` for tank capacity or daily water requirement) and non-numeric inputs.
*   **Clean Transitions:** Instant screen updates when new rainfall data is submitted.
*   **Analytics Integrity:** Correct monthly grouping and sorting within the history view.

---

*Document drafted by **Sudeep** for the development of **Jal Sanchay Tracker**.*

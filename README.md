# Doctor-Patient Matchmaking Service

A Scala Play Framework application that provides intelligent matchmaking between doctors and patients based on various criteria.

## Features

- **Doctor Management**: Create, read, update doctor profiles with specialization, availability, location, and ratings
- **Patient Management**: Manage patient profiles with medical conditions, preferences, and urgency levels
- **Intelligent Matchmaking**: AI-powered matching algorithm considering:
    - Medical specialization compatibility
    - Geographic proximity
    - Budget constraints
    - Doctor ratings and experience
    - Patient urgency levels
    - Time slot availability

## Tech Stack

- **Framework**: Scala Play Framework 2.8
- **Language**: Scala 2.13
- **Database**: PostgreSQL (with in-memory fallback for demo)
- **Build Tool**: SBT
- **Testing**: ScalaTest

## Getting Started

### Prerequisites
- Java 11 or higher
- SBT 1.8+
- PostgreSQL (optional for production)

### Installation

1. Extract the project files
2. Navigate to project directory:
   ```bash
   cd doctor-patient-matchmaking
   ```

3. Run the application:
   ```bash
   sbt run
   ```

4. Access the API at `http://localhost:9000`

## API Endpoints

### Health Check
- `GET /health` - Health status

### Doctors
- `GET /api/doctors` - List all doctors
- `POST /api/doctors` - Create new doctor
- `GET /api/doctors/:id` - Get doctor by ID
- `PUT /api/doctors/:id` - Update doctor

### Patients
- `GET /api/patients` - List all patients
- `POST /api/patients` - Create new patient
- `GET /api/patients/:id` - Get patient by ID
- `PUT /api/patients/:id` - Update patient

### Matchmaking
- `POST /api/matches/find` - Find matches for patient
- `POST /api/matches` - Create a match
- `GET /api/matches/patient/:id` - Get patient's matches
- `GET /api/matches/doctor/:id` - Get doctor's matches

## Example Usage

### Create a Doctor
```bash
curl -X POST http://localhost:9000/api/doctors \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dr. John Smith",
    "email": "john.smith@hospital.com",
    "specialization": "Cardiology",
    "yearsOfExperience": 15,
    "location": "New York",
    "availableSlots": ["9:00-10:00", "14:00-15:00"],
    "consultationFee": 200.0,
    "rating": 4.8
  }'
```

### Create a Patient
```bash
curl -X POST http://localhost:9000/api/patients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Doe",
    "email": "jane.doe@email.com",
    "age": 35,
    "gender": "Female",
    "location": "New York",
    "medicalCondition": "Chest pain",
    "urgencyLevel": "HIGH",
    "preferredSpecialization": "Cardiology",
    "maxBudget": 250.0,
    "preferredTimeSlots": ["9:00-10:00", "10:00-11:00"]
  }'
```

### Find Matches
```bash
curl -X POST http://localhost:9000/api/matches/find \
  -H "Content-Type: application/json" \
  -d '{"patientId": 1}'
```

## Matching Algorithm

The system uses a sophisticated scoring algorithm that considers:

1. **Specialization Match (40%)**: Exact or partial match with required specialization
2. **Location Proximity (20%)**: Same city/area preference
3. **Budget Compatibility (15%)**: Doctor's fee within patient's budget
4. **Doctor Rating (10%)**: Professional reputation score
5. **Experience (10%)**: Years of medical practice
6. **Urgency Factor (5%)**: Priority boost for critical cases

## Testing: NOT YET SUPPORTED

Run tests with:
```bash
sbt test
```
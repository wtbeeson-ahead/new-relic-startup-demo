# Weather Data API - boot-small

A lightweight, production-ready Weather Data API designed for performance validation and testing.

## Overview

This application simulates a realistic weather information service that provides current weather conditions and forecasts for 50 major cities worldwide. It demonstrates typical production patterns including database operations, caching, validation, and scheduled tasks.

## Startup Time

**~3.1 seconds** - Optimized for fast startup with minimal dependencies.

## Features

- **50 Cities Worldwide** - Pre-seeded data covering all major regions
- **Real-time Weather Data** - Temperature, humidity, pressure, wind speed, conditions
- **Caching** - Spring Cache for improved read performance
- **Database** - H2 in-memory database with JPA/Hibernate
- **Validation** - Bean validation on API inputs
- **Scheduled Updates** - Weather data refreshes every 5 minutes
- **Geographic Queries** - Search by city name, coordinates, or region

## API Endpoints

### Weather Endpoints

#### Get Weather by City
```bash
GET /api/weather/city/{cityName}

Example:
curl http://localhost:8080/api/weather/city/London
```

#### Get Weather by Coordinates
```bash
GET /api/weather/coordinates?lat={latitude}&lon={longitude}

Example:
curl "http://localhost:8080/api/weather/coordinates?lat=40.7128&lon=-74.0060"
```

#### Get Weather by Region
```bash
GET /api/weather/region/{region}

Example:
curl http://localhost:8080/api/weather/region/Europe
```

### City Endpoints

#### Get All Cities
```bash
GET /api/cities

Example:
curl http://localhost:8080/api/cities
```

#### Get Cities by Region
```bash
GET /api/cities/region/{region}

Example:
curl http://localhost:8080/api/cities/region/Asia
```

#### Search Cities
```bash
GET /api/cities/search?q={query}

Example:
curl "http://localhost:8080/api/cities/search?q=New"
```

## Response Examples

### Weather Response
```json
{
  "id": 6,
  "city": {
    "id": 6,
    "name": "London",
    "country": "UK",
    "region": "Europe",
    "latitude": 51.5074,
    "longitude": -0.1278,
    "timezone": "Europe/London",
    "population": 8982000
  },
  "temperatureCelsius": 10.4,
  "temperatureFahrenheit": 50.7,
  "humidity": 70,
  "pressureHpa": 1024.02,
  "windSpeedKmh": 5.62,
  "windDirectionDegrees": 107,
  "conditions": "Cloudy",
  "description": "Scattered clouds with mild temperatures",
  "timestamp": "2026-08-04T15:13:05.473595Z"
}
```

### City Response
```json
{
  "id": 1,
  "name": "New York",
  "country": "USA",
  "region": "North America",
  "latitude": 40.7128,
  "longitude": -74.006,
  "timezone": "America/New_York",
  "population": 8336817
}
```

## Available Regions

- **North America** - 7 cities (New York, Los Angeles, Chicago, Houston, Miami, Toronto, Vancouver, Mexico City)
- **Europe** - 21 cities (London, Paris, Berlin, Madrid, Rome, Moscow, Amsterdam, etc.)
- **Asia** - 8 cities (Tokyo, Beijing, Shanghai, Mumbai, Delhi, Seoul, Bangkok, Singapore, Dubai)
- **Oceania** - 3 cities (Sydney, Melbourne, Auckland)
- **South America** - 5 cities (São Paulo, Rio de Janeiro, Buenos Aires, Lima, Bogotá)
- **Africa** - 4 cities (Cairo, Lagos, Johannesburg, Nairobi)

## Technical Stack

- **Spring Boot 4.1.0**
- **Spring Data JPA** - Database access
- **Spring Cache** - Caching layer
- **Spring Validation** - Input validation
- **Spring Scheduling** - Periodic tasks
- **H2 Database** - In-memory database
- **Java 17**

## Performance Characteristics

### Caching Strategy
- **weatherByCity** - Cached by city name
- **weatherByCoordinates** - Cached by lat/lon coordinates
- **weatherByRegion** - Cached by region name
- **allCities** - Cached list of all cities
- **citiesByRegion** - Cached by region
- **citySearch** - Cached by search query

Cache is automatically evicted every 5 minutes when weather data updates.

### Database Indexes
- City name (for fast lookups)
- City country
- City region
- Weather city_id (for joins)
- Weather timestamp

### Scheduled Tasks
- **Weather Update** - Runs every 5 minutes (300,000ms)
  - Updates all weather readings with realistic variations
  - Evicts all weather caches
  - Simulates real-world data changes

## Running the Application

### Build
```bash
mvn clean compile
```

### Run
```bash
mvn spring-boot:run
```

The application will start on port 8080.

### Test Endpoints
```bash
# Get all cities
curl http://localhost:8080/api/cities | jq .

# Get weather for London
curl http://localhost:8080/api/weather/city/London | jq .

# Get weather by coordinates (New York)
curl "http://localhost:8080/api/weather/coordinates?lat=40.7128&lon=-74.0060" | jq .

# Get all weather in Europe
curl http://localhost:8080/api/weather/region/Europe | jq .

# Search for cities
curl "http://localhost:8080/api/cities/search?q=New" | jq .
```

## Configuration

Configuration is in `src/main/resources/application.properties`:

```properties
spring.application.name=boot-small

# Database Configuration
spring.datasource.url=jdbc:h2:mem:weatherdb;DB_CLOSE_DELAY=-1
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Cache Configuration
spring.cache.type=simple

# Scheduling
spring.task.scheduling.pool.size=2
```

## Use Cases for Performance Testing

1. **Read-Heavy Workload** - Most requests are GET operations (typical of APIs)
2. **Cache Hit/Miss Testing** - Test performance with and without cache
3. **Database Query Performance** - Indexed lookups, joins, geographic queries
4. **Concurrent Request Handling** - Multiple users querying different cities
5. **Scheduled Task Impact** - Measure impact of periodic cache eviction
6. **Response Time Baseline** - Establish baseline for simple CRUD operations
7. **Memory Usage** - In-memory database and cache behavior
8. **Startup Time Optimization** - Minimal dependencies for fast startup

## Project Structure

```
src/main/java/com/ahead/newrelictest/small/
├── BootSmallApplication.java          # Main application class
├── config/
│   └── DataSeeder.java                # Seeds initial data
├── controller/
│   ├── CityController.java            # City endpoints
│   └── WeatherController.java         # Weather endpoints
├── dto/
│   ├── CityResponse.java              # City response DTO
│   └── WeatherResponse.java           # Weather response DTO
├── entity/
│   ├── City.java                      # City entity
│   └── WeatherReading.java            # Weather reading entity
├── repository/
│   ├── CityRepository.java            # City data access
│   └── WeatherReadingRepository.java  # Weather data access
├── scheduler/
│   └── WeatherUpdateScheduler.java    # Periodic weather updates
└── service/
    ├── CityService.java               # City business logic
    └── WeatherService.java            # Weather business logic
```

## Why This Application for Performance Testing?

1. **Realistic Patterns** - Mimics real production API patterns
2. **Predictable Load** - Known data set (50 cities) for consistent testing
3. **Multiple Query Types** - Different access patterns (by ID, name, coordinates, region)
4. **Caching Layer** - Test cache effectiveness
5. **Database Operations** - Realistic persistence layer
6. **Minimal External Dependencies** - No external APIs or services
7. **Fast Startup** - Quick iteration for testing
8. **Reproducible** - Same data every time for consistent benchmarks
9. **Scalable Testing** - Can simulate multiple concurrent users
10. **Observable** - Clear metrics on cache hits, DB queries, response times

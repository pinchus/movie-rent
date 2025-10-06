# Movies Store API

A Spring Boot REST API for managing a movies store with functionality to manage movies and clients, including comprehensive CRUD operations, search capabilities, and robust validation.

## Features

### Movies Management
- Add new movies to the database
- List all available movies
- Search movies by various criteria (title, genre, director, release year, price range)
- Update existing movies
- Delete movies

### Client Management
- Add new clients to the database
- List all clients
- Retrieve client by email address
- Comprehensive input validation for client data

### Technical Features
- Input validation and error handling
- PostgreSQL database with Docker support
- Comprehensive unit testing with JUnit 5 and Mockito
- CORS support for cross-origin requests
- Sample data pre-loaded for both movies and clients
- Multi-stage Docker builds for optimized deployment

## Technologies Used

- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- PostgreSQL Database
- Maven with Maven Wrapper
- Bean Validation (Jakarta Validation)
- JUnit 5 for testing
- Mockito for mocking
- Docker & Docker Compose
- CORS support

## Getting Started

### Prerequisites

#### For Local Development:
- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher installed and running

#### For Docker Deployment:
- Docker 20.10 or higher
- Docker Compose 2.0 or higher

### Database Setup

1. Install PostgreSQL on your system if not already installed:
   - **macOS**: `brew install postgresql`
   - **Ubuntu/Debian**: `sudo apt install postgresql postgresql-contrib`
   - **Windows**: Download from [PostgreSQL official website](https://www.postgresql.org/download/windows/)

2. Start PostgreSQL service:
   ```bash
   # macOS (with Homebrew)
   brew services start postgresql
   
   # Ubuntu/Debian
   sudo systemctl start postgresql
   
   # Windows - PostgreSQL should start automatically after installation
   ```

3. Create the database and user:
   ```bash
   # Connect to PostgreSQL as superuser
   sudo -u postgres psql
   
   # Or on macOS/Windows
   psql -U postgres
   ```

   Then run these SQL commands:
   ```sql
   CREATE DATABASE moviesdb;
   CREATE USER movies_user WITH PASSWORD 'movies_password';
   GRANT ALL PRIVILEGES ON DATABASE moviesdb TO movies_user;
   \q
   ```

### Running the Application

1. Navigate to the project directory:
   ```bash
   cd movies-api
   ```

2. Make sure PostgreSQL is running and the database is created (see Database Setup above)

3. Run the application using Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```

   Or build and run the JAR:
   ```bash
   ./mvnw clean package
   java -jar target/movies-api-1.0.0.jar
   ```

4. The application will start on `http://localhost:8080`

### Maven Wrapper

This project includes Maven Wrapper (`mvnw` and `mvnw.cmd`) which ensures consistent builds across different environments. The wrapper automatically downloads and uses the correct Maven version specified in the project.

**Benefits:**
- No need to install Maven locally
- Consistent Maven version across all environments
- Simplified CI/CD pipeline setup
- Docker-friendly builds

## 🐳 Docker Deployment

### Quick Start with Docker Compose

The easiest way to run the application is using Docker Compose, which will start both the API and PostgreSQL database:

```bash
# Clone and navigate to the project
cd movies-api

# Start the application and database
docker-compose up -d

# View logs (optional)
docker-compose logs -f movies-api

# Stop the application
docker-compose down
```

The application will be available at `http://localhost:8080`.

### Docker Compose Services

- **movies-api**: The Spring Boot application (port 8080)
- **postgres**: PostgreSQL database (port 5432)
- **pgadmin**: Database management UI (port 5050) - *optional*

To include pgAdmin for database management:
```bash
docker-compose --profile admin up -d
```
Access pgAdmin at `http://localhost:5050` with:
- Email: `admin@movies.com`
- Password: `admin123`

### Building and Running Docker Image Manually

#### Build the Docker Image
```bash
# Build the image
docker build -t movies-api:latest .

# Or with a specific tag
docker build -t movies-api:1.0.0 .
```

#### Run with External PostgreSQL
```bash
# Run the container (requires external PostgreSQL)
docker run -d \
  --name movies-api \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/moviesdb \
  -e SPRING_DATASOURCE_USERNAME=movies_user \
  -e SPRING_DATASOURCE_PASSWORD=movies_password \
  movies-api:latest
```

#### Run with Docker Network
```bash
# Create a network
docker network create movies-network

# Run PostgreSQL
docker run -d \
  --name postgres \
  --network movies-network \
  -e POSTGRES_DB=moviesdb \
  -e POSTGRES_USER=movies_user \
  -e POSTGRES_PASSWORD=movies_password \
  -p 5432:5432 \
  postgres:15-alpine

# Run the API
docker run -d \
  --name movies-api \
  --network movies-network \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/moviesdb \
  -p 8080:8080 \
  movies-api:latest
```

### Docker Environment Variables

The Docker image supports the following environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `docker` | Spring profile to use |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/moviesdb` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `movies_user` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | `movies_password` | Database password |
| `JAVA_OPTS` | `-Xmx512m -Xms256m` | JVM options |

### Health Checks

The Docker image includes health checks:
- **Application**: `http://localhost:8080/actuator/health`
- **Database**: PostgreSQL ready check

### Docker Image Features

- ✅ **Multi-stage build** for smaller final image
- ✅ **Non-root user** for security
- ✅ **Health checks** for container orchestration
- ✅ **Optimized JVM settings** for containers
- ✅ **Layer caching** for faster builds
- ✅ **Security best practices**

### Production Deployment

For production deployment, consider these additional configurations:

#### Docker Compose Override for Production
Create a `docker-compose.prod.yml` file:

```yaml
version: '3.8'

services:
  postgres:
    restart: always
    environment:
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - /var/lib/postgresql/data:/var/lib/postgresql/data

  movies-api:
    restart: always
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
```

Deploy with:
```bash
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

#### Environment Variables for Production
```bash
# Set secure passwords
export DB_PASSWORD=your_secure_password_here

# Optional: Custom database configuration
export SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/moviesdb
export SPRING_DATASOURCE_USERNAME=your_db_user
```

### Database Access

The application uses a PostgreSQL database. You can connect to it using:
- **Host**: `localhost`
- **Port**: `5432`
- **Database**: `moviesdb`
- **Username**: `movies_user`
- **Password**: `movies_password`

You can use any PostgreSQL client like pgAdmin, DBeaver, or command line:
```bash
psql -h localhost -p 5432 -U movies_user -d moviesdb
```

### Configuration Customization

If you need to customize the database connection, you can modify the `src/main/resources/application.properties` file:

```properties
# Change these values according to your PostgreSQL setup
spring.datasource.url=jdbc:postgresql://localhost:5432/moviesdb
spring.datasource.username=movies_user
spring.datasource.password=movies_password
```

You can also override these properties using environment variables:
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://your-host:5432/your-database
export SPRING_DATASOURCE_USERNAME=your-username
export SPRING_DATASOURCE_PASSWORD=your-password
mvn spring-boot:run
```

## API Endpoints

### Client Management

#### Get All Clients
```
GET /api/clients
```
Returns a list of all clients in the database.

#### Get Client by Email
```
GET /api/clients/{email}
```
Returns a specific client by their email address.

#### Add New Client
```
POST /api/clients
Content-Type: application/json

{
    "email": "client@example.com",
    "firstName": "John",
    "lastName": "Doe"
}
```

### Movies Management

#### Get All Movies
```
GET /api/movies
```
Returns a list of all movies in the database.

#### Get Movie by ID
```
GET /api/movies/{id}
```
Returns a specific movie by its ID.

#### Add New Movie
```
POST /api/movies
Content-Type: application/json

{
    "title": "Movie Title",
    "description": "Movie description",
    "genre": "Action",
    "releaseYear": 2023,
    "director": "Director Name",
    "durationMinutes": 120,
    "price": 15.99
}
```

#### Update Movie
```
PUT /api/movies/{id}
Content-Type: application/json

{
    "title": "Updated Movie Title",
    "description": "Updated description",
    "genre": "Drama",
    "releaseYear": 2023,
    "director": "Director Name",
    "durationMinutes": 125,
    "price": 16.99
}
```

#### Delete Movie
```
DELETE /api/movies/{id}
```

### Search and Filter

#### Search by Title
```
GET /api/movies/search?title=movie_title
```

#### Filter by Genre
```
GET /api/movies/genre/{genre}
```

#### Filter by Director
```
GET /api/movies/director/{director}
```

#### Filter by Release Year
```
GET /api/movies/year/{year}
```

#### Filter by Price Range
```
GET /api/movies/price?min=5.00&max=15.00
```

#### Advanced Search
```
GET /api/movies/advanced-search?title=movie&genre=action&year=2023
```

## Sample API Calls

### Client Operations

#### Adding a Client
```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

#### Getting All Clients
```bash
curl http://localhost:8080/api/clients
```

#### Getting Client by Email
```bash
curl http://localhost:8080/api/clients/john.doe@example.com
```

### Movie Operations

#### Adding a Movie
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Avengers: Endgame",
    "description": "The Avengers assemble once more to reverse the damage caused by Thanos.",
    "genre": "Action",
    "releaseYear": 2019,
    "director": "Anthony and Joe Russo",
    "durationMinutes": 181,
    "price": 14.99
  }'
```

### Getting All Movies
```bash
curl http://localhost:8080/api/movies
```

### Searching Movies
```bash
curl "http://localhost:8080/api/movies/search?title=Matrix"
```

## Data Models

### Movie Model

The Movie entity contains the following fields:

- `id` (Long) - Auto-generated primary key
- `title` (String) - Movie title (required)
- `description` (String) - Movie description
- `genre` (String) - Movie genre (required)
- `releaseYear` (Integer) - Release year (required, must be > 1900)
- `director` (String) - Director name (required)
- `durationMinutes` (Integer) - Movie duration in minutes
- `price` (Double) - Movie price (required, must be >= 0)
- `createdAt` (LocalDateTime) - Creation timestamp
- `updatedAt` (LocalDateTime) - Last update timestamp

### Client Model

The Client entity contains the following fields:

- `email` (String) - Primary key, client's email address (required, must be valid email format)
- `firstName` (String) - Client's first name (required, cannot be blank)
- `lastName` (String) - Client's last name (required, cannot be blank)
- `createdAt` (LocalDateTime) - Creation timestamp
- `updatedAt` (LocalDateTime) - Last update timestamp

## Error Handling

The API includes comprehensive error handling:

- **400 Bad Request** - Invalid input data or validation errors
- **404 Not Found** - Resource not found (movie, client, etc.)
- **500 Internal Server Error** - Server errors

### Validation Rules

#### Movies
- Title, genre, director are required
- Release year must be greater than 1900
- Price must be non-negative
- Email validation for client operations

#### Clients
- Email must be valid format and unique
- First name and last name are required and cannot be blank
- Email serves as the primary key

## Sample Data

The application comes with:
- **10 pre-loaded movies** including classics like "The Shawshank Redemption", "The Godfather", "The Dark Knight", and more
- **5 sample clients** with realistic data for testing

## Development

### Project Structure
```
src/
├── main/
│   ├── java/com/example/moviesapi/
│   │   ├── MoviesApiApplication.java
│   │   ├── controller/
│   │   │   ├── MovieController.java
│   │   │   └── ClientController.java
│   │   ├── model/
│   │   │   ├── Movie.java
│   │   │   └── Client.java
│   │   ├── repository/
│   │   │   ├── MovieRepository.java
│   │   │   └── ClientRepository.java
│   │   └── service/
│   │       ├── MovieService.java
│   │       └── ClientService.java
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       ├── application-docker.properties
│       ├── application-prod.properties
│       └── data.sql
└── test/
    └── java/com/example/moviesapi/
        ├── controller/
        │   ├── MovieControllerTest.java
        │   └── ClientControllerTest.java
        └── service/
            ├── MovieServiceTest.java
            └── ClientServiceTest.java
```

### Building
```bash
./mvnw clean compile
```

### Testing
```bash
# Run all tests
./mvnw test

# Run specific test classes
./mvnw test -Dtest="ClientServiceTest,ClientControllerTest"

# Run tests with coverage (if configured)
./mvnw test jacoco:report
```

## Testing

The project includes comprehensive unit tests:

### Test Coverage
- **ClientService**: 10 test methods covering all service functionality
- **ClientController**: 11 test methods covering all REST endpoints
- **MovieService**: Full test coverage for movie operations
- **MovieController**: Complete controller testing

### Test Technologies
- **JUnit 5** - Modern testing framework
- **Mockito** - Mocking framework for isolated testing
- **Spring Boot Test** - Integration testing support
- **WebMvcTest** - Focused controller testing

### Running Tests
```bash
# Run all tests
./mvnw test

# Run with Docker (if local Java not available)
docker run --rm -v $(pwd):/app -w /app openjdk:17-jdk-slim ./mvnw test
```

## Future Enhancements

- Add user authentication and authorization
- Implement movie ratings and reviews
- Add movie categories and tags
- Implement file upload for movie posters
- Add pagination for large datasets
- Add connection pooling optimization
- Add caching with Redis
- Implement API documentation with Swagger/OpenAPI
- Add client-movie relationship management
- Implement booking/reservation system
- Add email notifications for clients

## Recent Updates

### Version 1.1.0 - Client Management & Testing
- ✅ **Added Client Management**: Complete CRUD operations for client entities
- ✅ **Comprehensive Testing**: 21 unit tests with 100% pass rate
- ✅ **Maven Wrapper**: Added `mvnw` for consistent builds across environments
- ✅ **Docker Improvements**: Fixed Maven wrapper integration in Docker builds
- ✅ **Enhanced Validation**: Improved input validation for both movies and clients
- ✅ **CORS Support**: Added cross-origin request support
- ✅ **Updated Base Images**: Migrated to current OpenJDK images
- ✅ **Sample Data**: Added realistic client data for testing

### Technical Improvements
- Fixed Docker build issues with Maven wrapper
- Updated base Docker images from deprecated Debian Buster
- Enhanced error handling and validation
- Improved project structure and documentation
- Added comprehensive test coverage for new features

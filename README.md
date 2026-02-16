Implementation Plan

(DONE) Phase 1: Define the OpenAPI / Swagger Specification
Design the API contract before writing any business logic.

Proposed Endpoints:

Method	Path	Description
POST	/tasks	Create a new task
GET	/tasks	List all tasks (with optional filters)
GET	/tasks/{id}	Retrieve a single task by ID
PUT	/tasks/{id}	Update an existing task
DELETE	/tasks/{id}	Delete a task

(DONE) Phase 2: Add infastructure classes

Phase 3: Implement each endpoint with unit tests

Phase 4: Integrate front-end and backend


You should be able to run `./gradlew build` to start with to ensure it builds successfully. Then from that you
can run the service in IntelliJ (or your IDE of choice) or however you normally would.
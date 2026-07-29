# Blog Platform V2 Backend API

A robust, secure, and fully-featured RESTful API for a modern Blog Platform built with Spring Boot 3.

## 🚀 Technologies & Architecture

* **Framework:** Java 17+, Spring Boot 3 (Web, Data JPA, Security)
* **Database:** MySQL
* **Security:** Spring Security + JSON Web Tokens (JWT)
* **Utilities:** Lombok (boilerplate reduction), ModelMapper (DTO-Entity mapping)
* **Build Tool:** Maven

## 🧩 Modules & Features

The application is structured around several core domain modules:

1. **Authentication & Users**
    * Secure user registration and login.
    * JWT generation and validation.
    * Role-based access control (`USER` and `ADMIN`).
2. **Categories**
    * Full CRUD operations for managing blog categories.
    * `ADMIN` role required for modifications.
3. **Posts**
    * Create, read, update, and delete blog posts.
    * Links posts to authors (users) and categories.
    * Ownership authorization for updates and deletions.
4. **Comments**
    * Users can add comments to posts.
    * Ownership authorization for comment modification.
    * Admins and comment owners can delete comments.

## 📊 Entity Relationships

* **User** `1 : N` **Post** (A user can author many posts)
* **User** `1 : N` **Comment** (A user can write many comments)
* **Category** `1 : N` **Post** (A category contains many posts)
* **Post** `1 : N` **Comment** (A post has many comments)

## 📡 API Endpoints

### Authentication & Users
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/register` | Register a new user | Public |
| POST | `/login` | Authenticate and get JWT | Public |
| GET | `/users` | Get all users | Authenticated |
| GET | `/users/{id}` | Get user by ID | Authenticated |
| PUT | `/users/{id}` | Update user details | Authenticated |
| DELETE | `/users/{id}` | Delete user | `ADMIN` |

### Categories
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/categories` | Get all categories | Public |
| GET | `/categories/{id}` | Get category by ID | Public |
| POST | `/categories` | Create a new category | `ADMIN` |
| PUT | `/categories/{id}` | Update a category | `ADMIN` |
| DELETE | `/categories/{id}` | Delete a category | `ADMIN` |

### Posts
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/posts` | Get all posts | Public |
| GET | `/posts/{id}` | Get post by ID | Public |
| POST | `/posts` | Create a new post | Authenticated |
| PUT | `/posts/{id}` | Update a post | Owner |
| DELETE | `/posts/{id}` | Delete a post | Owner |

### Comments
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/posts/{postId}/comments`| Get comments for a post | Public |
| POST | `/posts/{postId}/comments`| Add comment to a post | Authenticated |
| PUT | `/comments/{id}` | Update a comment | Owner |
| DELETE | `/comments/{id}` | Delete a comment | Owner / `ADMIN` |

## 🛠️ Setup & Installation

1. **Clone the repository:**
   ```bash
   git clone <repository-url>
   cd blog-platform-v2
   ```

2. **Database Configuration:**
   Update `src/main/resources/application.properties` (or `.yml`) with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/blog_db
   spring.datasource.username=root
   spring.datasource.password=yourpassword
   spring.jpa.hibernate.ddl-auto=update
   ```

3. **Build the Application:**
   ```bash
   ./mvnw clean compile
   ```

4. **Run the Application:**
   ```bash
   ./mvnw spring-boot:run
   ```

The application will start on `http://localhost:8080`.

## 🔒 Security Implementation Notes

* All secure endpoints require an `Authorization: Bearer <token>` header.
* DTOs are strictly used for input/output to protect internal entity structures and prevent over-posting vulnerabilities.
* The application enforces method-level security using `@PreAuthorize`.

# BIT235 Wiki – Content Management and Admin Console

Assessment 2 – Part B (Spring Boot MVC + Thymeleaf).

A small but complete wiki application: visitors can browse articles and categories,
and an administrator can log in and manage the articles (full CRUD), the
categories and the administrator accounts.

---

## 1. How to run

**Requirements:** JDK 21 (JDK 17+ works) and Maven. Both are already installed on this machine.

### Option A – from VS Code
1. Open the folder `bit235-wiki` in VS Code.
2. Make sure the *Extension Pack for Java* is installed.
3. Open `src/main/java/com/bit235/wiki/WikiApplication.java` and press **Run**.
4. Open <http://localhost:8080> in a browser.

### Option B – from a terminal
```bash
cd bit235-wiki
mvn spring-boot:run
```

### Option C – from the packaged jar
```bash
mvn clean package
java -jar target/bit235-wiki-1.0.0.jar
```

### Run the tests
```bash
mvn test
```

---

## 2. Test accounts

| Username | Password | Note |
|---|---|---|
| `1` | `1` | Test account required by the brief (password stored as a BCrypt hash) |
| `admin` | `admin123` | Friendlier account for the live demonstration |

New accounts can also be created on the **Register** page – the password is hashed before saving.

---

## 3. Pages

| URL | Access | Purpose |
|---|---|---|
| `/` and `/home` | public | Home page – hero plus the three newest articles (150-character preview + “Read more”) |
| `/articles` | public | All articles; optional `?q=` search and `?category=` filter |
| `/articles/{id}` | public | Single article: title, created date, category link, body |
| `/categories` | public | All categories as tiles |
| `/categories/{id}` | public | All articles inside one category (same search box) |
| `/login`, `/register` | public | Login / registration form |
| `/logout` | admin | Ends the session |
| `/admin` | admin only | Admin console – “Manage articles”: table of every article + console buttons |
| `/admin/articles` | admin only | Same table (kept for bookmarks) |
| `/admin/articles/new` | admin only | Create article form |
| `/admin/articles/{id}/edit` | admin only | Edit article form |
| `/admin/articles/delete` | admin only | “Delete articles” list with a red Delete button per row |
| `/admin/articles/{id}/delete` | admin only | Delete confirmation page (“Are you sure…”) |
| `/admin/categories` | admin only | Category list, showing which categories are in use |
| `/admin/categories/new` | admin only | Create category form |
| `/admin/categories/delete` | admin only | Delete categories (empty ones only) |
| `/admin/users` | admin only | “Manage accounts” – list of administrators |
| `/admin/users/{id}/delete` | admin only | Confirm deletion of an account (your own account is protected) |
| `/admin/register` | admin only | “Register an Admin” – create another administrator |
| `/admin/account` | admin only | “Change your password” for the account that is signed in |

Anything under `/admin/**` redirects to `/login` when no session exists.

---

## 4. MVC flow (the story to tell during the demonstration)

Example: the admin saves a new article.

1. **Browser** – the admin fills in `admin/article-form.html` and posts to `/admin/articles/save`.
2. **Interceptor** – `LoginInterceptor.preHandle()` runs first and checks the session attribute `loggedInAdmin`.
3. **Controller** – `AdminArticleController.save()` receives the form parameters.
4. **Service** – `ArticleService.save()` validates the title/content/category and builds the entity.
5. **Repository** – `ArticleRepository.save()` (Spring Data JPA) writes the row into H2.
6. **Redirect + flash message** – the controller redirects to `/admin/articles` with a success message.
7. **View** – Thymeleaf renders `admin/articles.html`, reading the list from the model.

The same pattern is used everywhere: **Controller → Service → Repository → database → model → Thymeleaf**.

---

## 5. Project structure

```
bit235-wiki
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/bit235/wiki
    │   │   ├── WikiApplication.java          # entry point
    │   │   ├── config
    │   │   │   ├── LoginInterceptor.java      # protects /admin/**
    │   │   │   ├── WebConfig.java             # registers the interceptor
    │   │   │   └── DataSeeder.java            # test admin (1/1) + sample content
    │   │   ├── controller
    │   │   │   ├── HomeController.java
    │   │   │   ├── ArticleController.java      # public article pages
    │   │   │   ├── CategoryController.java     # public category pages
    │   │   │   ├── AuthController.java         # login / register / logout
    │   │   │   ├── AdminConsoleController.java # /admin – manage articles
    │   │   │   ├── AdminArticleController.java # article CRUD
    │   │   │   ├── AdminCategoryController.java
    │   │   │   └── AdminUserController.java   # accounts: list / add / delete
    │   │   ├── model
    │   │   │   ├── Admin.java                  # hashed password
    │   │   │   ├── Category.java               # one category -> many articles
    │   │   │   └── Article.java                # many articles -> one category
    │   │   ├── repository
    │   │   │   ├── AdminRepository.java
    │   │   │   ├── CategoryRepository.java
    │   │   │   └── ArticleRepository.java
    │   │   └── service
    │   │       ├── AdminService.java           # hashing + login + password change
    │   │       ├── PageResult.java             # tiny paging helper
    │   │       ├── ArticleService.java         # article rules
    │   │       └── CategoryService.java
    │   └── resources
    │       ├── application.properties
    │       ├── templates
    │       │   ├── fragments/layout.html       # head / header / footer fragments
    │       │   ├── home.html, articles.html, article.html
    │       │   ├── categories.html, category.html
    │       │   ├── login.html, register.html
    │       │   └── admin/{articles, article-form, delete-articles, delete-article, account,
    │       │            categories, category-form, users, confirm-delete-user, register}.html
    │       └── static
    │           ├── css/style.css
    │           ├── js/validation.js
    │           └── images/logo.svg
    └── test/java/com/bit235/wiki/service
        ├── AdminServiceTest.java               # 5 tests
        └── ArticleServiceTest.java             # 5 tests
```

---

## 6. Database

The project uses **H2 in-memory** (`jdbc:h2:mem:wikidb`), so it starts with
**no database installation, no SQL script and no configuration** – the marker can
unzip and run it immediately. Tables are created by Hibernate from the entity
classes, and `DataSeeder` inserts two admins, five categories and twenty-five articles
(five articles per category) the first time the application starts.

A database browser is available at <http://localhost:8080/h2-console>
(JDBC URL `jdbc:h2:mem:wikidb`, user `sa`, empty password).

> Because the database lives in memory, all edits are lost when the application stops.
> To keep the data between restarts, change the URL in `application.properties` to
> `jdbc:h2:file:./data/wikidb` – nothing else needs to change.

### Switching to MySQL (optional)
1. Add the MySQL driver to `pom.xml`.
2. In `application.properties` set
   `spring.datasource.url=jdbc:mysql://localhost:3306/bit235_wiki`,
   `spring.datasource.username=...`, `spring.datasource.password=...`.
3. Export the schema with MySQL Workbench and include the `.sql` file plus these
   instructions in the ZIP, as the brief requires.

---

## 6b. Extra features (beyond the minimum brief)

| Feature | Where |
|---|---|
| View counter on every article + a Views column in the admin table | `Article.views`, `ArticleService.recordView()` |
| Paging on the article list (6 per page, keeps the search/category filter) | `ArticleService.searchPage()`, `PageResult`, `articles.html` |
| “Change my password” for the signed-in administrator (BCrypt re-hash) | `/admin/account`, `AdminService.changePassword()` |
| Friendly 404 / error page instead of the White Label page | `templates/error.html` |
| Combined keyword + category filtering | `/articles?q=…`, `/articles?category=…` |

---

## 7. Brief checklist

| Requirement | Where it is implemented |
|---|---|
| Navigation on every page (Home, Articles, Categories, Admin, Logout) | `templates/fragments/layout.html` |
| Home page with 120–150 character previews + “Read more” | `home.html` + `Article.preview()` |
| Single article page with created date and category link | `article.html` |
| Admin area only after login, otherwise redirect to login | `LoginInterceptor` + `WebConfig` |
| Complete CRUD workflow | Articles (create / read / update / delete) |
| Guests can read but not edit | `articles.html` only renders actions when a session exists |
| Confirmation before saving and deleting | `static/js/validation.js` + `admin/delete-article.html` |
| Password hashing (BCrypt), no plain text | `AdminService` + `Admin.passwordHash` |
| Service + Repository layers | `service/`, `repository/` |
| Thymeleaf fragments for header/footer | `fragments/layout.html` |
| Test admin account 1 / 1, stored hashed | `DataSeeder` |
| Student name as “web master” in the footer | `fragments/layout.html` |
| HTML validation + JavaScript validation | form attributes + `static/js/validation.js` |
| At least two meaningful JUnit tests | `AdminServiceTest`, `ArticleServiceTest` (16 tests) |
| Admin / Category / Article models with one-to-many | `model/` |
| External CSS, logo image, css/images/js folders | `static/css`, `static/images`, `static/js` |
| Basic security (sessions, hashing, JPA parameter binding, escaped output) | interceptor, BCrypt, Spring Data JPA, `th:text` |

---

## 8. Before you submit

1. Replace `Web master: Ziyan Guo` in `src/main/resources/templates/fragments/layout.html`
   with your own name if it is different.
2. Delete the `target/` folder (or simply zip the source, not the build output).
3. Take the screenshots required by the report template (login, home, articles,
   categories, single category, admin console pages, VS Code project tree).
4. Push the project to GitHub and paste the link into the report cover page.
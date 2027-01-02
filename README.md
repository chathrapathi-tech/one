# RebelX Shop — Customer Accounts

Version: 8.8.7

## Customer login and registration

The account feature is a Java Servlet/JSP service backed by MySQL.

- Register with a name, email address and password.
- Sign in and sign out using an HTTP session.
- Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes, never plaintext.
- Email addresses are unique and database operations use prepared statements.

## Database setup

Create a MySQL database, then run the schema:

```sh
mysql -u YOUR_DB_USER -p YOUR_DATABASE < database/schema.sql
```

Configure these environment variables for the Tomcat process (do not commit real credentials):

- `DB_URL`: for example `jdbc:mysql://localhost:3306/rebelx_shop?useSSL=true&serverTimezone=UTC`
- `DB_USER`: database account with access to the customers table
- `DB_PASSWORD`: database password

The application intentionally does not contain a default database password.

## Build and deploy

Requires Maven and a Java 8-compatible runtime. Build the WAR:

```sh
mvn clean test package
```

Deploy `target/myweb.war` to a compatible Tomcat 8.5+/9 server, set the database environment variables for Tomcat, and restart the service. Then open `/myweb/auth.jsp`.

## Production notes

- Use HTTPS in production so passwords and session cookies are protected in transit.
- Use a least-privilege MySQL account and keep credentials in the deployment secret store.
- Configure secure, HttpOnly and SameSite session cookies at the container/proxy level.
- Add rate limiting, account recovery and email verification before exposing registration publicly.

# Build Fix — ExceptionInInitializerError / TypeTag UNKNOWN

## Root Cause

`com.sun.tools.javac.code.TypeTag :: UNKNOWN` is thrown when:

1. **Lombok version is too old** for Java 21 (need 1.18.34+)
2. **MapStruct annotation processor** conflicts with Lombok's processor ordering
3. **IntelliJ's built-in Lombok plugin** uses a different internal version than Maven

The `pom.xml` has already been fixed (Spring Boot 3.3.5 + Lombok 1.18.34, MapStruct removed).

---

## Step-by-Step Fix in IntelliJ IDEA

### Step 1 — Reload Maven

```
Right-click pom.xml → Maven → Reload project
```

Or use the Maven panel (right side) → click the **Reload** (↻) icon.

---

### Step 2 — Enable annotation processing

```
File → Settings → Build, Execution, Deployment
  → Compiler → Annotation Processors
```

Make sure:
- ✅ **Enable annotation processing** is checked
- ✅ **Obtain processors from project classpath** is selected (NOT "Processor path")

Click **Apply → OK**.

---

### Step 3 — Install / update the Lombok IntelliJ plugin

```
File → Settings → Plugins → Marketplace
```

Search for **"Lombok"** — install or update it to the latest version.

After installing: **restart IntelliJ**.

---

### Step 4 — Invalidate caches and restart

```
File → Invalidate Caches → Invalidate and Restart
```

This clears IntelliJ's internal javac state which holds the stale TypeTag reference.

---

### Step 5 — Set Project SDK to Java 21

```
File → Project Structure → Project
```

- **SDK**: Java 21 (must be exact — not 17, not 22)
- **Language level**: 21

Also check:
```
File → Project Structure → Modules → school-erp → Sources
```
- Language level: 21

---

### Step 6 — Build

```
Build → Rebuild Project
```

Or from terminal inside the project folder:

```bash
mvn clean package -DskipTests
```

---

## Alternative: Run from terminal (bypasses IntelliJ entirely)

If IntelliJ continues to have issues, run directly from the terminal:

```bash
# Make sure JAVA_HOME points to Java 21
java -version   # should show openjdk 21.x.x

# Build
mvn clean package -DskipTests

# Run
cp .env.example .env   # edit with your values first
source .env
java -jar target/school-erp-1.0.0.jar
```

---

## Versions confirmed working

| Component        | Version  |
|------------------|----------|
| Java             | 21       |
| Spring Boot      | 3.3.5    |
| Lombok           | 1.18.34  |
| jjwt             | 0.12.5   |
| IntelliJ IDEA    | 2024.1+  |
| Lombok plugin    | Latest   |

---

## If you still see errors

Run this diagnostic command in the terminal and share the output:

```bash
mvn clean compile -e 2>&1 | grep -A5 "ERROR\|ExceptionIn\|TypeTag"
```

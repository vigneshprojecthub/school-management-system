#!/usr/bin/env bash
# ============================================================
# School ERP - Local Setup Script
# Usage: bash setup.sh
# Requirements: Java 21+, Maven 3.8+, MySQL 8
# ============================================================

set -e
RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; BLUE='\033[0;34m'; NC='\033[0m'

info()    { echo -e "${BLUE}[INFO]${NC}  $1"; }
success() { echo -e "${GREEN}[OK]${NC}    $1"; }
warning() { echo -e "${YELLOW}[WARN]${NC}  $1"; }
error()   { echo -e "${RED}[ERROR]${NC} $1"; exit 1; }

echo ""
echo "============================================"
echo "  School ERP — Setup Script"
echo "============================================"
echo ""

# ── Check prerequisites ────────────────────────────────────────────────────────

info "Checking prerequisites..."

if ! command -v java &>/dev/null; then
    error "Java not found. Install Java 21+: https://adoptium.net"
fi
JAVA_VER=$(java -version 2>&1 | head -1 | grep -oP '(?<=")\d+' | head -1)
if [ "$JAVA_VER" -lt 21 ]; then
    error "Java 21+ required. Found Java $JAVA_VER"
fi
success "Java $JAVA_VER found"

if ! command -v mvn &>/dev/null; then
    error "Maven not found. Install Maven 3.8+: https://maven.apache.org/download.cgi"
fi
success "Maven found: $(mvn --version | head -1)"

if ! command -v mysql &>/dev/null; then
    warning "MySQL client not found in PATH. Make sure MySQL 8 is running."
else
    success "MySQL client found"
fi

# ── Environment file ──────────────────────────────────────────────────────────

if [ ! -f ".env" ]; then
    info "Creating .env from .env.example..."
    cp .env.example .env
    warning ".env created. Please edit it with your actual values before continuing."
    echo ""
    echo "  Required values to set:"
    echo "    DB_PASSWORD      - your MySQL root password"
    echo "    JWT_SECRET       - run: openssl rand -hex 32"
    echo "    GOOGLE_CLIENT_ID - from Google Cloud Console"
    echo "    RAZORPAY_KEY     - from Razorpay Dashboard (test mode)"
    echo "    GEMINI_API_KEY   - from Google AI Studio"
    echo ""
    read -p "Press ENTER after editing .env to continue..."
fi

# ── Load env vars ─────────────────────────────────────────────────────────────

info "Loading environment variables..."
set -a
source .env
set +a
success "Environment loaded"

# ── Database setup ────────────────────────────────────────────────────────────

info "Setting up database..."

if command -v mysql &>/dev/null; then
    mysql -u "${DB_USERNAME:-root}" -p"${DB_PASSWORD}" \
        -e "CREATE DATABASE IF NOT EXISTS ${DB_NAME:-school_erp} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" \
        2>/dev/null && success "Database '${DB_NAME:-school_erp}' ready" || \
        warning "Could not auto-create database. Please create it manually."

    info "Running schema.sql..."
    mysql -u "${DB_USERNAME:-root}" -p"${DB_PASSWORD}" "${DB_NAME:-school_erp}" \
        < src/main/resources/schema.sql \
        2>/dev/null && success "Schema applied" || \
        warning "Schema may already be applied or there was an error. Check manually."
else
    warning "MySQL client not available. Run schema manually:"
    echo "  mysql -u root -p school_erp < src/main/resources/schema.sql"
fi

# ── Create upload directory ───────────────────────────────────────────────────

UPLOAD_DIR="${FILE_UPLOAD_DIR:-./uploads}"
mkdir -p "$UPLOAD_DIR"
success "Upload directory: $UPLOAD_DIR"

# ── Build ─────────────────────────────────────────────────────────────────────

info "Building project (skipping tests for first build)..."
mvn clean package -DskipTests -q && success "Build successful" || error "Build failed. Check output above."

# ── Done ──────────────────────────────────────────────────────────────────────

echo ""
echo "============================================"
echo -e "  ${GREEN}Setup complete!${NC}"
echo "============================================"
echo ""
echo "  To start the server:"
echo -e "    ${YELLOW}source .env && java -jar target/school-erp-1.0.0.jar${NC}"
echo ""
echo "  Or with Maven:"
echo -e "    ${YELLOW}mvn spring-boot:run${NC}"
echo ""
echo "  Swagger UI: http://localhost:8080/swagger-ui.html"
echo ""
echo "  Default admin login:"
echo "    Email:    admin@school.com"
echo "    Password: Admin@123"
echo ""
echo "  To run tests (after server is up):"
echo -e "    ${YELLOW}mvn test${NC}"
echo ""

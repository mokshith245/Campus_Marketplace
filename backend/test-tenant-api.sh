#!/bin/bash

# Campus Marketplace - Tenant Management API Testing Script
# This script demonstrates how to test the tenant management endpoints

echo "🏫 Campus Marketplace - Tenant Management API Testing"
echo "================================================="

# API Base URL
BASE_URL="http://localhost:8080/api"

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}Base URL: $BASE_URL${NC}"
echo ""

# Function to check if the server is running
check_server() {
    echo -e "${BLUE}🔍 Checking if server is running...${NC}"
    if curl -s "$BASE_URL/actuator/health" > /dev/null; then
        echo -e "${GREEN}✅ Server is running!${NC}"
        return 0
    else
        echo -e "${RED}❌ Server is not running. Please start the application first.${NC}"
        echo "Run: mvn spring-boot:run"
        return 1
    fi
}

# Function to create a tenant
create_tenant() {
    local tenant_id=$1
    local university_name=$2
    local domain=$3
    local email_domain=$4
    local admin_email=$5
    
    echo -e "${BLUE}🏗️  Creating tenant: $tenant_id${NC}"
    
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/tenants" \
        -H "Content-Type: application/json" \
        -d "{
            \"tenantId\": \"$tenant_id\",
            \"universityName\": \"$university_name\",
            \"domain\": \"$domain\",
            \"emailDomain\": \"$email_domain\",
            \"adminEmail\": \"$admin_email\",
            \"contactEmail\": \"$admin_email\",
            \"timezone\": \"America/New_York\",
            \"locale\": \"en_US\"
        }")
    
    # Extract response body and status code
    response_body=$(echo "$response" | head -n -1)
    status_code=$(echo "$response" | tail -n 1)
    
    if [ "$status_code" = "201" ]; then
        echo -e "${GREEN}✅ Tenant '$tenant_id' created successfully!${NC}"
        echo "$response_body" | jq '.'
    else
        echo -e "${RED}❌ Failed to create tenant '$tenant_id' (Status: $status_code)${NC}"
        echo "$response_body" | jq '.'
    fi
    echo ""
}

# Function to get tenant
get_tenant() {
    local tenant_id=$1
    
    echo -e "${BLUE}📋 Getting tenant: $tenant_id${NC}"
    
    response=$(curl -s -w "\n%{http_code}" "$BASE_URL/tenants/$tenant_id")
    response_body=$(echo "$response" | head -n -1)
    status_code=$(echo "$response" | tail -n 1)
    
    if [ "$status_code" = "200" ]; then
        echo -e "${GREEN}✅ Tenant found:${NC}"
        echo "$response_body" | jq '.'
    else
        echo -e "${RED}❌ Tenant not found (Status: $status_code)${NC}"
        echo "$response_body"
    fi
    echo ""
}

# Function to list all tenants
list_tenants() {
    echo -e "${BLUE}📝 Listing all tenants...${NC}"
    
    response=$(curl -s -w "\n%{http_code}" "$BASE_URL/tenants")
    response_body=$(echo "$response" | head -n -1)
    status_code=$(echo "$response" | tail -n 1)
    
    if [ "$status_code" = "200" ]; then
        tenant_count=$(echo "$response_body" | jq '. | length')
        echo -e "${GREEN}✅ Found $tenant_count tenants:${NC}"
        echo "$response_body" | jq '.'
    else
        echo -e "${RED}❌ Failed to list tenants (Status: $status_code)${NC}"
        echo "$response_body"
    fi
    echo ""
}

# Function to test tenant resolution with subdomain
test_subdomain_resolution() {
    local tenant_id=$1
    local subdomain="$tenant_id.localhost:8080"
    
    echo -e "${BLUE}🌐 Testing subdomain resolution: $subdomain${NC}"
    
    # Add to /etc/hosts if not exists (requires manual step)
    echo -e "${YELLOW}⚠️  Make sure to add this to your /etc/hosts file:${NC}"
    echo "127.0.0.1   $subdomain"
    echo ""
    
    # Test with subdomain (this will work after hosts file is updated)
    response=$(curl -s -w "\n%{http_code}" "http://$subdomain/api/tenants/$tenant_id/status")
    response_body=$(echo "$response" | head -n -1)
    status_code=$(echo "$response" | tail -n 1)
    
    if [ "$status_code" = "200" ]; then
        echo -e "${GREEN}✅ Subdomain resolution working!${NC}"
        echo "$response_body" | jq '.'
    else
        echo -e "${YELLOW}⚠️  Subdomain resolution test (Status: $status_code)${NC}"
        echo "This might fail if /etc/hosts is not configured or server is not running"
    fi
    echo ""
}

# Function to test tenant resolution with header
test_header_resolution() {
    local tenant_id=$1
    
    echo -e "${BLUE}📤 Testing header-based resolution: X-Tenant-ID=$tenant_id${NC}"
    
    response=$(curl -s -w "\n%{http_code}" "$BASE_URL/tenants/$tenant_id/status" \
        -H "X-Tenant-ID: $tenant_id")
    
    response_body=$(echo "$response" | head -n -1)
    status_code=$(echo "$response" | tail -n 1)
    
    if [ "$status_code" = "200" ]; then
        echo -e "${GREEN}✅ Header resolution working!${NC}"
        echo "$response_body" | jq '.'
    else
        echo -e "${RED}❌ Header resolution failed (Status: $status_code)${NC}"
        echo "$response_body"
    fi
    echo ""
}

# Main execution
main() {
    echo "Starting tenant management API tests..."
    echo ""
    
    # Check if jq is installed
    if ! command -v jq &> /dev/null; then
        echo -e "${YELLOW}⚠️  jq is not installed. Install it for better JSON formatting:${NC}"
        echo "macOS: brew install jq"
        echo "Ubuntu/Debian: sudo apt-get install jq"
        echo ""
    fi
    
    # Check server
    if ! check_server; then
        exit 1
    fi
    echo ""
    
    # List existing tenants
    list_tenants
    
    # Create demo tenants
    echo -e "${YELLOW}🏗️  Creating demo tenants...${NC}"
    create_tenant "demo" "Demo University" "demo.localhost:8080" "demo.edu" "admin@demo.edu"
    create_tenant "stonybrook" "Stony Brook University" "stonybrook.localhost:8080" "stonybrook.edu" "admin@stonybrook.edu"
    create_tenant "ucla" "UCLA" "ucla.localhost:8080" "ucla.edu" "admin@ucla.edu"
    
    # Get specific tenant
    get_tenant "stonybrook"
    
    # List all tenants again
    list_tenants
    
    # Test tenant resolution
    echo -e "${YELLOW}🧪 Testing tenant resolution...${NC}"
    test_header_resolution "stonybrook"
    test_subdomain_resolution "stonybrook"
    
    echo -e "${GREEN}🎉 Testing completed!${NC}"
    echo ""
    echo -e "${BLUE}📚 Next steps:${NC}"
    echo "1. Add entries to /etc/hosts for subdomain testing:"
    echo "   127.0.0.1   demo.localhost"
    echo "   127.0.0.1   stonybrook.localhost"
    echo "   127.0.0.1   ucla.localhost"
    echo ""
    echo "2. Test subdomain access:"
    echo "   http://stonybrook.localhost:8080/api/tenants/stonybrook/status"
    echo ""
    echo "3. View API documentation:"
    echo "   http://localhost:8080/api/swagger-ui.html"
}

# Run main function
main "$@"
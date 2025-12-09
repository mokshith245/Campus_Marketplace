#!/bin/bash

# Test script for User Promotion/Demotion APIs
# Prerequisites: 
# 1. Application is running
# 2. You have registered a student user and an admin user
# 3. Replace the tokens and user IDs below

BASE_URL="http://localhost:8080/api"
TENANT_ID="sjsu"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"

echo -e "${BLUE}========================================${NC}\n"

# STEP 1: Register a student user
echo -e "${BLUE}1. Register a student user...${NC}"
REGISTER_RESPONSE=$(curl -s -X POST "${BASE_URL}/auth/register" \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: ${TENANT_ID}" \
  -d '{
    "email": "student@sjsu.edu",
    "password": "Password123!",
    "firstName": "John",
    "lastName": "Student",
    "phone": "+14085551111"
  }')

echo "$REGISTER_RESPONSE" | jq '.'

# Extract student ID and token
STUDENT_ID=$(echo "$REGISTER_RESPONSE" | jq -r '.user.userId')
STUDENT_TOKEN=$(echo "$REGISTER_RESPONSE" | jq -r '.token')

echo -e "\n${GREEN}✓ Student registered with ID: ${STUDENT_ID}${NC}\n"

# STEP 2: Register an admin user (we'll promote this one)
echo -e "${BLUE}2. Register another student (will be promoted to admin)...${NC}"
ADMIN_REGISTER_RESPONSE=$(curl -s -X POST "${BASE_URL}/auth/register" \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: ${TENANT_ID}" \
  -d '{
    "email": "futureadmin@sjsu.edu",
    "password": "Password123!",
    "firstName": "Jane",
    "lastName": "Admin",
    "phone": "+14085552222"
  }')

echo "$ADMIN_REGISTER_RESPONSE" | jq '.'

# Extract future admin ID
FUTURE_ADMIN_ID=$(echo "$ADMIN_REGISTER_RESPONSE" | jq -r '.user.userId')

echo -e "\n${GREEN}✓ Future admin registered with ID: ${FUTURE_ADMIN_ID}${NC}\n"

# STEP 3: Manually create a real admin user in database
echo -e "${RED}⚠️  MANUAL STEP REQUIRED!${NC}"
echo -e "Run this SQL to create an admin user:"
echo -e "${BLUE}UPDATE users SET role = 'ADMIN', status = 'ACTIVE', email_verified = true WHERE id = ${STUDENT_ID};${NC}\n"
echo "Press Enter after running the SQL..."
read

# STEP 4: Login as admin
echo -e "${BLUE}3. Login as admin...${NC}"
ADMIN_LOGIN_RESPONSE=$(curl -s -X POST "${BASE_URL}/auth/login" \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: ${TENANT_ID}" \
  -d "{
    \"email\": \"student@sjsu.edu\",
    \"password\": \"Password123!\"
  }")

echo "$ADMIN_LOGIN_RESPONSE" | jq '.'

ADMIN_TOKEN=$(echo "$ADMIN_LOGIN_RESPONSE" | jq -r '.token')

echo -e "\n${GREEN}✓ Admin logged in successfully${NC}\n"

# STEP 5: View user before promotion
echo -e "${BLUE}4. View user before promotion...${NC}"
curl -s -X GET "${BASE_URL}/users/${FUTURE_ADMIN_ID}" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}" | jq '.'

echo ""

# STEP 6: Promote user to admin
echo -e "${BLUE}5. Promote user to admin...${NC}"
PROMOTE_RESPONSE=$(curl -s -X POST "${BASE_URL}/users/${FUTURE_ADMIN_ID}/promote" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}")

echo "$PROMOTE_RESPONSE" | jq '.'

if echo "$PROMOTE_RESPONSE" | grep -q "promoted to admin successfully"; then
  echo -e "${GREEN}✓ User promoted successfully${NC}\n"
else
  echo -e "${RED}✗ Promotion failed${NC}\n"
fi

# STEP 7: View user after promotion
echo -e "${BLUE}6. View user after promotion...${NC}"
curl -s -X GET "${BASE_URL}/users/${FUTURE_ADMIN_ID}" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}" | jq '.'

echo ""

# STEP 8: Try to promote already admin user (should fail)
echo -e "${BLUE}7. Try to promote already admin user (should fail)...${NC}"
curl -s -X POST "${BASE_URL}/users/${FUTURE_ADMIN_ID}/promote" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}" | jq '.'

echo ""

# STEP 9: Demote user back to student
echo -e "${BLUE}8. Demote user back to student...${NC}"
DEMOTE_RESPONSE=$(curl -s -X POST "${BASE_URL}/users/${FUTURE_ADMIN_ID}/demote" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}")

echo "$DEMOTE_RESPONSE" | jq '.'

if echo "$DEMOTE_RESPONSE" | grep -q "demoted to student successfully"; then
  echo -e "${GREEN}✓ User demoted successfully${NC}\n"
else
  echo -e "${RED}✗ Demotion failed${NC}\n"
fi

# STEP 10: View user after demotion
echo -e "${BLUE}9. View user after demotion...${NC}"
curl -s -X GET "${BASE_URL}/users/${FUTURE_ADMIN_ID}" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}" | jq '.'

echo ""

# STEP 11: Try to demote already student user (should fail)
echo -e "${BLUE}10. Try to demote already student user (should fail)...${NC}"
curl -s -X POST "${BASE_URL}/users/${FUTURE_ADMIN_ID}/demote" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "X-Tenant-ID: ${TENANT_ID}" | jq '.'

echo ""

# STEP 12: Try to promote as non-admin (should fail)
echo -e "${BLUE}11. Try to promote as non-admin user (should fail with 403)...${NC}"
# Login as the demoted user
STUDENT_LOGIN=$(curl -s -X POST "${BASE_URL}/auth/login" \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: ${TENANT_ID}" \
  -d "{
    \"email\": \"futureadmin@sjsu.edu\",
    \"password\": \"Password123!\"
  }")

STUDENT_TOKEN_NEW=$(echo "$STUDENT_LOGIN" | jq -r '.token')

curl -s -X POST "${BASE_URL}/users/${FUTURE_ADMIN_ID}/promote" \
  -H "Authorization: Bearer ${STUDENT_TOKEN_NEW}" \
  -H "X-Tenant-ID: ${TENANT_ID}" | jq '.'

echo ""

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}All tests completed!${NC}"
echo -e "${GREEN}========================================${NC}"

#!/bin/bash

# Image Upload Testing Script
# Tests the complete image upload workflow with S3

BASE_URL="http://localhost:8080/api"
TENANT_ID="sjsu"

GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Image Upload Feature Testing${NC}"
echo -e "${BLUE}========================================${NC}\n"

# Check if test images directory exists
if [ ! -d "test-images" ]; then
    echo "Creating test-images directory..."
    mkdir -p test-images
    echo -e "${BLUE}Please add some test images (JPG, PNG) to the test-images/ directory${NC}"
    echo -e "${BLUE}Then run this script again.${NC}"
    exit 1
fi

# Count images
IMAGE_COUNT=$(ls test-images/*.{jpg,jpeg,png,gif} 2>/dev/null | wc -l)
if [ $IMAGE_COUNT -eq 0 ]; then
    echo -e "${RED}No test images found in test-images/ directory${NC}"
    echo -e "${BLUE}Please add some JPG, PNG, or GIF images and try again.${NC}"
    exit 1
fi

echo -e "${GREEN}Found $IMAGE_COUNT test image(s)${NC}\n"

# Login to get token
echo -e "${BLUE}1. Logging in...${NC}"
LOGIN_RESPONSE=$(curl -s -X POST "${BASE_URL}/auth/login" \
    -H "Content-Type: application/json" \
    -H "X-Tenant-ID: ${TENANT_ID}" \
    -d '{
        "email": "testuser@sjsu.edu",
        "password": "Test@123"
    }')

if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    USER_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    echo -e "${GREEN}✓ Login successful${NC}"
    echo "Token: ${USER_TOKEN:0:50}..."
else
    echo -e "${RED}✗ Login failed. Please ensure user exists.${NC}"
    exit 1
fi
echo ""

# Create a test listing
echo -e "${BLUE}2. Creating test listing...${NC}"
CREATE_LISTING=$(curl -s -X POST "${BASE_URL}/listings" \
    -H "Content-Type: application/json" \
    -H "X-Tenant-ID: ${TENANT_ID}" \
    -H "Authorization: Bearer ${USER_TOKEN}" \
    -d '{
        "title": "Test Product with Images",
        "description": "Testing image upload functionality",
        "price": 25.00,
        "categoryId": 1,
        "condition": "GOOD",
        "availableQuantity": 1
    }')

if echo "$CREATE_LISTING" | grep -q '"id"'; then
    LISTING_ID=$(echo "$CREATE_LISTING" | grep -o '"id":[0-9]*' | cut -d':' -f2)
    echo -e "${GREEN}✓ Listing created with ID: $LISTING_ID${NC}"
else
    echo -e "${RED}✗ Failed to create listing${NC}"
    echo "$CREATE_LISTING"
    exit 1
fi
echo ""

# Upload single image
echo -e "${BLUE}3. Testing single image upload...${NC}"
FIRST_IMAGE=$(ls test-images/*.{jpg,jpeg,png,gif} 2>/dev/null | head -1)
if [ -f "$FIRST_IMAGE" ]; then
    echo "Uploading: $FIRST_IMAGE"
    UPLOAD_RESPONSE=$(curl -s -X POST "${BASE_URL}/listings/${LISTING_ID}/images/single" \
        -H "X-Tenant-ID: ${TENANT_ID}" \
        -H "Authorization: Bearer ${USER_TOKEN}" \
        -F "file=@${FIRST_IMAGE}")
    
    if echo "$UPLOAD_RESPONSE" | grep -q "imageUrl"; then
        echo -e "${GREEN}✓ Single image uploaded successfully${NC}"
        IMAGE_URL=$(echo "$UPLOAD_RESPONSE" | grep -o '"imageUrl":"[^"]*' | cut -d'"' -f4)
        echo "Image URL: $IMAGE_URL"
    else
        echo -e "${RED}✗ Single image upload failed${NC}"
        echo "$UPLOAD_RESPONSE"
    fi
else
    echo -e "${RED}✗ No image file found${NC}"
fi
echo ""

# Upload multiple images
echo -e "${BLUE}4. Testing multiple image upload...${NC}"
UPLOAD_CMD="curl -s -X POST \"${BASE_URL}/listings/${LISTING_ID}/images\" \
    -H \"X-Tenant-ID: ${TENANT_ID}\" \
    -H \"Authorization: Bearer ${USER_TOKEN}\""

# Add up to 3 images
COUNT=0
for img in test-images/*.{jpg,jpeg,png,gif} 2>/dev/null; do
    if [ -f "$img" ] && [ $COUNT -lt 3 ]; then
        UPLOAD_CMD="$UPLOAD_CMD -F \"files=@${img}\""
        COUNT=$((COUNT + 1))
    fi
done

if [ $COUNT -gt 0 ]; then
    echo "Uploading $COUNT images..."
    MULTI_UPLOAD=$(eval $UPLOAD_CMD)
    
    if echo "$MULTI_UPLOAD" | grep -q '"images"'; then
        echo -e "${GREEN}✓ Multiple images uploaded successfully${NC}"
        echo "$MULTI_UPLOAD" | grep -o '"https://[^"]*' | cut -d'"' -f2 | while read url; do
            echo "  - $url"
        done
    else
        echo -e "${RED}✗ Multiple image upload failed${NC}"
        echo "$MULTI_UPLOAD"
    fi
else
    echo -e "${RED}✗ No images to upload${NC}"
fi
echo ""

# Get listing details with images
echo -e "${BLUE}5. Retrieving listing with images...${NC}"
LISTING_DETAILS=$(curl -s -X GET "${BASE_URL}/listings/${LISTING_ID}" \
    -H "X-Tenant-ID: ${TENANT_ID}" \
    -H "Authorization: Bearer ${USER_TOKEN}")

if echo "$LISTING_DETAILS" | grep -q '"images"'; then
    echo -e "${GREEN}✓ Listing retrieved successfully${NC}"
    echo "Images in listing:"
    echo "$LISTING_DETAILS" | grep -o '"https://[^"]*' | cut -d'"' -f2 | while read url; do
        echo "  - $url"
    done
    
    # Extract first image URL for deletion test
    FIRST_IMAGE_URL=$(echo "$LISTING_DETAILS" | grep -o '"https://[^"]*\.s3\.[^"]*' | head -1)
else
    echo -e "${RED}✗ Failed to retrieve listing${NC}"
fi
echo ""

# Test delete image
if [ ! -z "$FIRST_IMAGE_URL" ]; then
    echo -e "${BLUE}6. Testing image deletion...${NC}"
    echo "Deleting: $FIRST_IMAGE_URL"
    
    DELETE_RESPONSE=$(curl -s -X DELETE "${BASE_URL}/listings/${LISTING_ID}/images?imageUrl=${FIRST_IMAGE_URL}" \
        -H "X-Tenant-ID: ${TENANT_ID}" \
        -H "Authorization: Bearer ${USER_TOKEN}")
    
    if echo "$DELETE_RESPONSE" | grep -q '"id"'; then
        echo -e "${GREEN}✓ Image deleted successfully${NC}"
    else
        echo -e "${RED}✗ Image deletion failed${NC}"
        echo "$DELETE_RESPONSE"
    fi
    echo ""
fi

# Test set primary image
echo -e "${BLUE}7. Testing set primary image...${NC}"
LISTING_IMAGES=$(curl -s -X GET "${BASE_URL}/listings/${LISTING_ID}" \
    -H "X-Tenant-ID: ${TENANT_ID}" \
    -H "Authorization: Bearer ${USER_TOKEN}")

SECOND_IMAGE_URL=$(echo "$LISTING_IMAGES" | grep -o '"https://[^"]*\.s3\.[^"]*' | sed -n '2p')

if [ ! -z "$SECOND_IMAGE_URL" ]; then
    echo "Setting primary image: $SECOND_IMAGE_URL"
    
    PRIMARY_RESPONSE=$(curl -s -X PUT "${BASE_URL}/listings/${LISTING_ID}/images/primary?imageUrl=${SECOND_IMAGE_URL}" \
        -H "X-Tenant-ID: ${TENANT_ID}" \
        -H "Authorization: Bearer ${USER_TOKEN}")
    
    if echo "$PRIMARY_RESPONSE" | grep -q '"id"'; then
        echo -e "${GREEN}✓ Primary image set successfully${NC}"
    else
        echo -e "${RED}✗ Set primary image failed${NC}"
        echo "$PRIMARY_RESPONSE"
    fi
else
    echo -e "${BLUE}No second image available to set as primary${NC}"
fi
echo ""

# Summary
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Testing Complete!${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "\nImage Upload Features Tested:"
echo "  1. Single image upload"
echo "  2. Multiple image upload"
echo "  3. Image retrieval in listing"
echo "  4. Image deletion from S3"
echo "  5. Set primary image"
echo ""
echo -e "${BLUE}Note: This test requires AWS S3 credentials configured.${NC}"
echo -e "${BLUE}Check IMAGE-UPLOAD-GUIDE.md for setup instructions.${NC}"

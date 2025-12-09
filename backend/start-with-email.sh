#!/bin/bash

# Email Configuration
export MAIL_HOST="smtp.gmail.com"
export MAIL_PORT="587"
export MAIL_USERNAME="campusmarket794@gmail.com"
export MAIL_PASSWORD="lgec jvrl tsui txng"
export EMAIL_FROM="campusmarket794@gmail.com"
export EMAIL_FROM_NAME="Campus Marketplace"

# Stop any running instance
lsof -ti:8080 | xargs kill -9 2>/dev/null

# Start application
cd /Users/mokshith/Documents/team-project-cmpe202-03-fall2025-spartantechies/backend
mvn clean package -DskipTests && java -jar target/campus-marketplace-backend-1.0.0.jar

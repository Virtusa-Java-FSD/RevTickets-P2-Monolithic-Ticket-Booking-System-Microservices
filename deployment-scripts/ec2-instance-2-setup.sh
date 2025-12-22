#!/bin/bash

# EC2 Instance 2 Setup Script
# Business Services (Auth, Catalog, Booking, Payment)

set -e

echo "=========================================="
echo "EC2 Instance 2 Setup - Starting..."
echo "=========================================="

# Update system
echo "Step 1: Updating system..."
sudo yum update -y

# Install Java 17
echo "Step 2: Installing Java 17..."
sudo yum install java-17-amazon-corretto -y
java -version

# Install Git
echo "Step 3: Installing Git..."
sudo yum install git -y

# Install Maven
echo "Step 4: Installing Maven..."
sudo yum install maven -y
mvn --version

# Install MongoDB (Optional - or use MongoDB Atlas)
echo "Step 5: Installing MongoDB..."
sudo tee /etc/yum.repos.d/mongodb-org-6.0.repo <<EOF
[mongodb-org-6.0]
name=MongoDB Repository
baseurl=https://repo.mongodb.org/yum/amazon/2023/mongodb-org/6.0/x86_64/
gpgcheck=1
enabled=1
gpgkey=https://www.mongodb.org/static/pgp/server-6.0.asc
EOF

sudo yum install -y mongodb-org
sudo systemctl start mongod
sudo systemctl enable mongod

# Create application directory
echo "Step 6: Creating application directory..."
mkdir -p /home/ec2-user/revtickets
cd /home/ec2-user/revtickets

echo "=========================================="
echo "Setup completed!"
echo "Next steps:"
echo "1. Clone your repository: git clone <your-repo-url>"
echo "2. Run: ./deploy-instance-2.sh"
echo "=========================================="


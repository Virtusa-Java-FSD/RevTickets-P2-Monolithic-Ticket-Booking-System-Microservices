# Deployment Scripts

## Scripts Overview

### Setup Scripts
- `ec2-instance-1-setup.sh` - Initial setup for EC2 Instance 1 (dependencies)
- `ec2-instance-2-setup.sh` - Initial setup for EC2 Instance 2 (dependencies)

### Deployment Scripts
- `deploy-instance-1.sh` - Deploy all services on EC2 Instance 1
- `deploy-instance-2.sh` - Deploy all services on EC2 Instance 2

### Management Scripts
- `start-all-services-instance-1.sh` - Start all services on Instance 1
- `start-all-services-instance-2.sh` - Start all services on Instance 2
- `check-services.sh` - Health check script

## Usage

### Step 1: Upload Scripts to EC2

```bash
# From your local machine
scp -i key.pem deployment-scripts/*.sh ec2-user@<EC2-IP>:/home/ec2-user/
```

### Step 2: Make Scripts Executable

```bash
# On EC2 instance
chmod +x *.sh
```

### Step 3: Run Setup Script

```bash
# On EC2 Instance 1
./ec2-instance-1-setup.sh

# On EC2 Instance 2
./ec2-instance-2-setup.sh
```

### Step 4: Update Configuration

Before running deployment scripts, update the configuration values:

```bash
# Edit deploy-instance-1.sh
nano deploy-instance-1.sh
# Update: EC2_2_PRIVATE_IP, RDS_ENDPOINT, RDS_PASSWORD

# Edit deploy-instance-2.sh
nano deploy-instance-2.sh
# Update: EC2_1_PRIVATE_IP, RDS_ENDPOINT, RDS_PASSWORD
```

### Step 5: Deploy

```bash
# On EC2 Instance 1
./deploy-instance-1.sh

# On EC2 Instance 2
./deploy-instance-2.sh
```

## Manual Steps

If scripts don't work, follow the manual steps in `AWS_DEPLOYMENT_GUIDE.md`

## Troubleshooting

### Script Permission Denied
```bash
chmod +x script-name.sh
```

### Service Not Starting
```bash
# Check logs
tail -f microservices/*/service.log

# Check if port is in use
sudo netstat -tlnp | grep <port>

# Kill process on port
sudo fuser -k <port>/tcp
```

### Configuration Issues
- Verify all IP addresses are correct
- Check RDS endpoint format
- Ensure security groups are configured correctly


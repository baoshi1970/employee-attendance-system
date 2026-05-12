# Employee Attendance System - Deployment Guide

This guide covers deploying the Employee Attendance System to a corporate intranet environment using Docker Compose.

## Prerequisites

- **Operating System**: Linux (Ubuntu 22.04 recommended) or Windows Server 2019+
- **Docker**: 20.10+ and Docker Compose 2.0+
- **Hardware**:
  - Minimum: 2 CPU cores, 4GB RAM, 20GB disk
  - Recommended: 4 CPU cores, 8GB RAM, 50GB disk
- **Network**: Port 80 (HTTP), 443 (HTTPS) must be accessible
- **Database**: PostgreSQL 14+ (included in Docker Compose)

## Quick Start Deployment

### 1. Clone Repository

```bash
git clone https://github.com/yourusername/employee-attendance-system.git
cd employee-attendance-system
```

### 2. Configure Environment Variables

Create `.env` file in the project root:

```bash
# Backend Configuration
DATABASE_URL=postgresql://attendance_user:CHANGE_THIS_PASSWORD@localhost:5432/attendance_db
JWT_SECRET=CHANGE_THIS_SECRET_KEY_MINIMUM_32_CHARACTERS
JWT_EXPIRATION=8h
REFRESH_TOKEN_EXPIRATION=7d
QR_CODE_SECRET=CHANGE_THIS_QR_SECRET_MINIMUM_32_CHARACTERS

# Frontend Configuration
NEXT_PUBLIC_API_URL=https://attendance.yourcompany.com
NEXTAUTH_SECRET=CHANGE_THIS_NEXTAUTH_SECRET_MINIMUM_32_CHARACTERS
NEXTAUTH_URL=https://attendance.yourcompany.com
```

### 3. Update Database Passwords

Edit `docker/docker-compose.yml` and update PostgreSQL credentials:

```yaml
environment:
  POSTGRES_DB: attendance_db
  POSTGRES_USER: attendance_user
  POSTGRES_PASSWORD: "CHANGE_THIS_PASSWORD"
```

Also update `docker/init-db.sql`:

```sql
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO attendance_user;
```

### 4. Start Services

```bash
cd docker
docker-compose up -d
```

### 5. Verify Deployment

```bash
# Check service status
docker-compose ps

# Check logs
docker-compose logs -f

# Health check
curl http://localhost:8080/actuator/health
curl http://localhost:3000
```

## SSL/HTTPS Configuration

### Option 1: Using Nginx (Recommended)

#### Generate SSL Certificates

**Self-signed certificates (for testing):**
```bash
mkdir -p docker/ssl
cd docker/ssl
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout key.pem -out cert.pem
```

**Let's Encrypt certificates (for production):**
```bash
sudo apt-get install certbot
sudo certbot certonly --standalone -d attendance.yourcompany.com
sudo cp /etc/letsencrypt/live/attendance.yourcompany.com/fullchain.pem docker/ssl/cert.pem
sudo cp /etc/letsencrypt/live/attendance.yourcompany.com/privkey.pem docker/ssl/key.pem
```

#### Enable Nginx

Update `docker-compose.yml` to enable nginx profile:

```bash
docker-compose --profile with-nginx up -d
```

### Option 2: Using Cloudflare/Traefik

Configure your reverse proxy to forward:
- `attendance.yourcompany.com` → `http://localhost:3000` (frontend)
- `attendance.yourcompany.com/api/*` → `http://localhost:8080/api/*` (backend)

## Initial Setup

### 1. Create Admin User

```bash
# Access backend container
docker exec -it attendance-backend bash

# Run initialization script (if available)
java -jar app.jar --spring.profiles.active=init-admin

# Or use API directly
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@yourcompany.com",
    "password": "CHANGE_THIS_PASSWORD",
    "name": "System Administrator",
    "employeeId": "ADMIN001",
    "roleId": "admin-uuid"
  }'
```

### 2. Configure Default Data

```bash
# Access database
docker exec -it attendance-db psql -U attendance_user -d attendance_db

# Create departments
INSERT INTO departments (name, code) VALUES
('Information Technology', 'IT'),
('Human Resources', 'HR'),
('Finance', 'FIN'),
('Operations', 'OPS');

# Verify setup
\dt
SELECT * FROM roles;
SELECT * FROM departments;
```

## Performance Tuning

### Database Optimization

Edit `docker/docker-compose.yml`:

```yaml
attendance-db:
  command: >
    postgres
    -c shared_buffers=256MB
    -c effective_cache_size=1GB
    -c maintenance_work_mem=64MB
    -c checkpoint_completion_target=0.9
    -c wal_buffers=16MB
    -c default_statistics_target=100
    -c random_page_cost=1.1
    -c effective_io_concurrency=200
    -c work_mem=1310kB
    -c min_wal_size=1GB
    -c max_wal_size=4GB
```

### Backend JVM Tuning

```yaml
attendance-backend:
  environment:
    JAVA_OPTS: >
      -Xmx1g
      -Xms512m
      -XX:+UseG1GC
      -XX:+UseStringDeduplication
      -XX:+OptimizeStringConcat
      -XX:+UseCompressedOops
      -XX:+UseCompressedClassPointers
```

### Frontend Optimization

The frontend is already optimized for production with:
- Static asset optimization
- Code splitting
- Tree shaking
- Minification

## Monitoring and Logging

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f attendance-backend
docker-compose logs -f attendance-frontend

# Last 100 lines
docker-compose logs --tail=100
```

### Log Files

Logs are persisted in Docker volumes:
- Backend: `backend_logs` → `/app/logs/`
- Database: PostgreSQL logs
- Nginx: Nginx access and error logs

### Health Monitoring

Set up monitoring for these endpoints:
- `http://your-server/actuator/health` - Backend health
- `http://your-server/api/health` - Overall health
- Database connection status
- Redis connection status

## Backup and Recovery

### Database Backup

```bash
# Backup
docker exec attendance-db pg_dump -U attendance_user attendance_db > backup.sql

# Automated backup (cron job)
0 2 * * * docker exec attendance-db pg_dump -U attendance_user attendance_db > /backups/attendance-$(date +\%Y\%m\%d).sql
```

### Database Recovery

```bash
# Stop services
docker-compose down

# Restore database
docker run --rm -v attendance_db_data:/data -v $(pwd):/backup \
  postgres:14-alpine sh -c "
    cd /data &&
    rm -rf * &&
    tar xzf /backup/attendance-backup.tar.gz
"

# Start services
docker-compose up -d
```

### Application Backup

```bash
# Backup entire deployment
docker-compose down
tar -czf attendance-backup-$(date +%Y%m%d).tar.gz .
docker-compose up -d
```

## Scaling Considerations

### Horizontal Scaling

For multiple instances:

```yaml
# docker-compose.scale.yml
services:
  attendance-backend:
    deploy:
      replicas: 3

  attendance-frontend:
    deploy:
      replicas: 2
```

### Load Balancing

Use Nginx or HAProxy for load balancing:

```nginx
upstream backend {
    server attendance-backend-1:8080;
    server attendance-backend-2:8080;
    server attendance-backend-3:8080;
}
```

## Security Hardening

### 1. Network Security

```yaml
# docker-compose.security.yml
services:
  attendance-backend:
    networks:
      - internal
    expose:
      - "8080"

  attendance-frontend:
    networks:
      - internal
      - external

networks:
  internal:
    internal: true
  external:
    driver: bridge
```

### 2. Application Security

- Change all default passwords
- Use strong JWT secrets (minimum 32 characters)
- Enable rate limiting
- Configure firewall rules
- Regular security updates

### 3. Database Security

```bash
# Restrict network access
docker exec attendance-db psql -U attendance_user -d attendance_db

-- Create read-only user for reports
CREATE USER attendance_readonly WITH PASSWORD 'readonly_password';
GRANT CONNECT ON DATABASE attendance_db TO attendance_readonly;
GRANT USAGE ON SCHEMA public TO attendance_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO attendance_readonly;
```

## Troubleshooting

### Common Issues

**1. Services won't start**
```bash
# Check logs
docker-compose logs

# Check port conflicts
netstat -tulpn | grep -E ':(3000|8080|5432|6379)'

# Check disk space
df -h
```

**2. Database connection issues**
```bash
# Verify database is running
docker-compose ps attendance-db

# Test connection
docker exec attendance-backend curl http://localhost:8080/actuator/health

# Check database logs
docker-compose logs attendance-db
```

**3. High memory usage**
```bash
# Check container resource usage
docker stats

# Reduce JVM memory
JAVA_OPTS="-Xmx512m -Xms256m"
```

### Maintenance Commands

```bash
# Update application
git pull
docker-compose build
docker-compose up -d

# Clean up old images
docker image prune -a

# Restart services
docker-compose restart

# View resource usage
docker stats
```

## Production Checklist

- [ ] Change all default passwords
- [ ] Configure SSL/HTTPS
- [ ] Set up automated backups
- [ ] Configure monitoring and alerting
- [ ] Set up log aggregation
- [ ] Configure firewall rules
- [ ] Implement rate limiting
- [ ] Test disaster recovery
- [ ] Document admin procedures
- [ ] Train users and administrators

## Support and Maintenance

For issues or questions:
1. Check logs: `docker-compose logs`
2. Check health: `curl http://localhost:8080/actuator/health`
3. Review documentation: `docs/` directory
4. Check GitHub issues: https://github.com/yourusername/employee-attendance-system/issues

## Update and Upgrade

### Regular Updates

```bash
# Update application
git pull origin main
docker-compose build
docker-compose up -d

# Database migrations (if needed)
docker exec attendance-backend npx prisma migrate deploy
```

### Version Upgrade

```bash
# Backup current version
docker-compose down
tar -czf attendance-backup.tar.gz .

# Deploy new version
git fetch --tags
git checkout v1.0.1
docker-compose build --no-cache
docker-compose up -d

# Verify deployment
curl http://localhost:8080/actuator/info
```

---

For additional help, refer to the main README.md or contact the development team.
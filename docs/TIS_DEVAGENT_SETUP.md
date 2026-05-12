# TIS DevAgent Integration Guide

This guide explains how to integrate the Employee Attendance System with TIS DevAgent for AI-powered automated issue analysis and fixing.

## Overview

TIS DevAgent is a 3-Agent software maintenance platform (Investigation → Repair → Test) that uses RAG (Retrieval Augmented Generation) to analyze issues and automatically fix bugs. This system is designed as an ideal target system for TIS DevAgent testing and demonstration.

## System Characteristics

### Why This System is Ideal for TIS DevAgent

- **Mature Codebase**: Enterprise-grade Java backend and modern frontend
- **Realistic Issues**: Attendance tracking, QR code verification, leave management
- **Complete Stack**: Database, authentication, API, UI - full stack issues
- **GitHub Integration**: Issue templates, CI/CD workflows, pull request templates
- **Docker Deployment**: Easy environment setup and testing
- **Well-Documented**: API docs, deployment guides, code comments

## TIS DevAgent Workflow Integration

### Phase 0: Memory Loading

TIS DevAgent loads issue memory and historical decisions:

```yaml
# .github/ISSUE_MEMORY/config.yml
system_name: "Employee Attendance System"
tech_stack:
  frontend: "Next.js 15 + React 19"
  backend: "Spring Boot 3.x + Java 17"
  database: "PostgreSQL"
  deployment: "Docker Compose"

decision_patterns:
  - pattern: "Authentication failures"
    approach: "Check JWT configuration, token expiration, user status"
  - pattern: "QR code validation errors"
    approach: "Verify ZXing library version, signature validation, QR code expiration"
  - pattern: "Database connection issues"
    approach: "Check PostgreSQL container, connection pool, network connectivity"
  - pattern: "Attendance calculation errors"
    approach: "Review work hours logic, timezone handling, check-in/check-out validation"
  - pattern: "Leave approval failures"
    approach: "Check user permissions, approval workflow, email notifications"

common_fixes:
  - "Update application.yml configuration"
  - "Restart Docker containers"
  - "Run database migrations"
  - "Clear Redis cache"
  - "Rebuild frontend assets"
```

### Phase 1: Signal Input

Issues are submitted via GitHub:

```markdown
---
name: Attendance System Issue
about: Report issues for TIS DevAgent analysis
title: '[ATTENDANCE] QR code scanning fails with validation error'
labels: tis-devagent,bug,priority-high
---

## Issue Description
QR code scanning fails with "Invalid QR code signature" error when employees try to check in.

## Steps to Reproduce
1. Go to attendance page
2. Click "Check In with QR Code"
3. Scan QR code
4. Error appears: "Invalid QR code signature"

## Expected Behavior
QR code should validate successfully and check in should complete.

## Environment
- Frontend: Next.js 15
- Backend: Spring Boot 3.x
- Database: PostgreSQL
- Deployment: Docker Compose
```

### Phase 2: Investigation Agent

The Investigation Agent uses RAG to analyze the issue:

**Knowledge Sources:**
- Source code: `backend/src/main/java/com/tis/attendance/`
- Database schema: `docker/init-db.sql`
- API documentation: `docs/API.md`
- Previous issues: GitHub issues and pull requests

**Analysis Output:**
```json
{
  "issue_id": "123",
  "hypotheses": [
    {
      "rank": 1,
      "hypothesis": "QR code signature validation logic has timing issue",
      "confidence": 0.85,
      "evidence": ["ZXing signature validation uses server time", "QR code expiration check may have timezone bug"],
      "files_to_analyze": [
        "backend/src/main/java/com/tis/attendance/service/QRCodeService.java",
        "backend/src/main/java/com/tis/attendance/controller/AttendanceController.java"
      ]
    },
    {
      "rank": 2,
      "hypothesis": "Frontend QR scanner not sending correct data format",
      "confidence": 0.65,
      "evidence": ["react-qr-reader library version compatibility"],
      "files_to_analyze": [
        "frontend/components/attendance/CheckInButton.tsx",
        "frontend/lib/api.ts"
      ]
    }
  ]
}
```

### Phase 3: Repair Agent

The Repair Agent implements the fix:

**Fix Implementation:**
```java
// backend/src/main/java/com/tis/attendance/service/QRCodeService.java
public boolean validateQRCode(String codeData, UUID userId) {
    QRCode qrCode = qrCodeRepository.findByCodeData(codeData)
        .orElseThrow(() -> new QRCodeNotFoundException("QR code not found"));

    // Fix: Use UTC timezone for expiration check
    LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
    LocalDateTime expirationTime = qrCode.getExpiresAt().atZone(ZoneId.systemDefault())
        .withZoneSameInstant(ZoneOffset.UTC)
        .toLocalDateTime();

    if (now.isAfter(expirationTime)) {
        throw new QRCodeExpiredException("QR code has expired");
    }

    return qrCode.getIsActive() && qrCode.getUser().getId().equals(userId);
}
```

**Pull Request Creation:**
```bash
# Auto-generated PR
gh pr create --title "Fix QR code validation timezone issue" \
  --body "Fixes #123. Changed QR code expiration check to use UTC timezone to avoid validation failures." \
  --base main --head fix/qr-code-validation
```

### Phase 4: Test Agent

The Test Agent validates the fix:

**Test Cases:**
```java
@Test
public void testQRCodeValidationWithUTC() {
    // Create QR code with expiration time
    QRCode qrCode = createTestQRCode();
    LocalDateTime expirationTime = LocalDateTime.now(ZoneOffset.UTC).plusHours(24);
    qrCode.setExpiresAt(expirationTime);

    // Test validation from different timezones
    boolean isValid = qrCodeService.validateQRCode(qrCode.getCodeData(), qrCode.getUser().getId());
    assertTrue(isValid, "QR code should be valid when using UTC timezone");
}
```

**Integration Tests:**
```bash
# Run full test suite
docker-compose exec attendance-backend mvn test
docker-compose exec attendance-frontend npm test

# E2E tests
npm run test:e2e
```

## Setup Instructions

### 1. Repository Configuration

**Enable TIS DevAgent Labels:**
```bash
# Create GitHub labels
gh label create tis-devagent --color "0075ca" --description "Issues for TIS DevAgent processing"
gh label create tis-devagent-fix --color "cfd3d7" --description "Issues with TIS DevAgent fixes"
gh label create priority-high --color "b60205" --description "High priority issues"
gh label create priority-medium --color "fbca04" --description "Medium priority issues"
gh label create priority-low --color "0e8a16" --description "Low priority issues"
```

**Configure GitHub Workflows:**
```bash
# .github/workflows/tis-devagent.yml is already configured
# Just ensure GitHub Actions are enabled in repository settings
```

### 2. Environment Setup

**Start Development Environment:**
```bash
# Clone repository
git clone https://github.com/yourusername/employee-attendance-system.git
cd employee-attendance-system

# Start services
cd docker
docker-compose up -d

# Wait for services to be healthy
sleep 30

# Verify setup
curl http://localhost:8080/actuator/health
curl http://localhost:3000
```

**Run Initial Tests:**
```bash
# Backend tests
docker-compose exec attendance-backend mvn test

# Frontend tests
docker-compose exec attendance-frontend npm test

# E2E tests
npm run test:e2e
```

### 3. Test Data Setup

**Create Test Users:**
```sql
-- Insert test users for TIS DevAgent
INSERT INTO users (employee_id, email, password_hash, name, department_id, role_id) VALUES
('TEST001', 'test.employee@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye', 'Test Employee', 
 (SELECT id FROM departments WHERE code = 'IT'), 
 (SELECT id FROM roles WHERE name = 'EMPLOYEE')),
('TEST002', 'test.manager@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye', 'Test Manager',
 (SELECT id FROM departments WHERE code = 'IT'),
 (SELECT id FROM roles WHERE name = 'MANAGER'));
```

**Generate Test QR Codes:**
```bash
# Use API to generate QR codes for testing
curl -X POST http://localhost:8080/api/admin/qr/generate \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"userId": "test-employee-uuid", "count": 5}'
```

### 4. TIS DevAgent Configuration

**Configure TIS DevAgent:**
```yaml
# TIS DevAgent configuration file
target_system:
  name: "Employee Attendance System"
  github_repo: "yourusername/employee-attendance-system"
  branch: "main"

analysis:
  max_hypotheses: 5
  confidence_threshold: 0.7
  context_files:
    - "backend/src/main/java/**/*Service.java"
    - "backend/src/main/java/**/*Controller.java"
    - "frontend/components/**/*.{ts,tsx}"
    - "docker/init-db.sql"
    - "docs/API.md"

testing:
  auto_run: true
  coverage_threshold: 70
  e2e_tests: true
  integration_tests: true

deployment:
  auto_deploy: false
  require_approval: true
  test_env: "docker-compose"
```

## Example Issues for Testing

### Issue 1: Authentication Token Expiration

```markdown
---
title: '[ATTENDANCE] Users logged out unexpectedly during active session'
labels: tis-devagent,bug,priority-high
---

Users are being logged out randomly even when actively using the system.

**Steps to Reproduce:**
1. Login as normal user
2. Work in the system for 30 minutes
3. Suddenly redirected to login page with "Session expired" message

**Expected Behavior:** Users should remain logged in during active sessions.

**Environment:** Docker Compose, Firefox 120, Windows 11
```

### Issue 2: Leave Balance Calculation

```markdown
---
title: '[ATTENDANCE] Leave balance not updated after approved leave'
labels: tis-devagent,bug,priority-medium
---

After a leave request is approved, the user's leave balance is not updated correctly.

**Steps to Reproduce:**
1. User has 20 annual leave days
2. Submit leave request for 5 days
3. Manager approves the request
4. User still shows 20 days available

**Expected Behavior:** Leave balance should show 15 days.

**Environment:** Chrome 121, macOS 14
```

### Issue 3: Attendance Report Generation

```markdown
---
title: '[ATTENDANCE] Monthly attendance report shows incorrect data'
labels: tis-devagent,bug,priority-medium
---

The monthly attendance report shows duplicate records for some users.

**Steps to Reproduce:**
1. Go to Admin > Reports
2. Generate monthly report for January 2024
3. Some employees appear multiple times with different attendance data

**Expected Behavior:** Each employee should appear once with aggregated data.

**Environment:** Edge 120, Windows 10
```

## Performance Metrics

### TIS DevAgent Processing Time

| Issue Type | Investigation | Repair | Testing | Total |
|------------|--------------|---------|---------|-------|
| Authentication | 2-3 min | 5-10 min | 3-5 min | 10-18 min |
| Database | 3-5 min | 10-15 min | 5-8 min | 18-28 min |
| API Logic | 2-4 min | 8-12 min | 4-6 min | 14-22 min |
| Frontend UI | 1-2 min | 5-8 min | 3-4 min | 9-14 min |

### Success Rate

- **Simple bugs**: 85-90% auto-fix success
- **Complex issues**: 60-70% auto-fix success
- **Feature requests**: 40-50% implementation success

## Monitoring and Feedback

### Track TIS DevAgent Performance

```bash
# Monitor TIS DevAgent workflow
gh run list --workflow=tis-devagent.yml

# View specific workflow details
gh run view <run-id>

# Check TIS DevAgent processing logs
gh api /repos/yourusername/employee-attendance-system/actions/runs/<run-id>/logs
```

### Quality Metrics

- **Fix acceptance rate**: % of auto-fixes that pass code review
- **Test failure rate**: % of fixes that fail automated tests
- **Issue reopen rate**: % of fixed issues that need to be reopened
- **User satisfaction**: Feedback on TIS DevAgent fixes

## Best Practices

### 1. Issue Quality

- Provide detailed reproduction steps
- Include error messages and logs
- Specify environment details
- Add relevant labels

### 2. Code Quality

- Maintain test coverage > 70%
- Follow coding standards
- Add comments for complex logic
- Keep functions focused and small

### 3. Documentation

- Keep API docs updated
- Document configuration changes
- Maintain deployment guides
- Update TIS DevAgent memory

## Troubleshooting

### TIS DevAgent Not Processing Issues

1. Check issue has `tis-devagent` label
2. Verify GitHub Actions are enabled
3. Check workflow logs for errors
4. Ensure Docker environment is running

### Fixes Not Passing Tests

1. Review test failures in workflow logs
2. Check test data and environment setup
3. Verify fix addresses the root cause
4. Consider adding more test cases

### Deployment Failures

1. Check Docker Compose configuration
2. Verify environment variables
3. Review container logs
4. Test fixes in development environment first

## Continuous Improvement

### Feedback Loop

```yaml
# TIS DevAgent learning from past fixes
learned_patterns:
  - issue: "JWT token expiration"
    successful_approach: "Extend token expiration, implement refresh token logic"
    confidence_boost: 0.15

  - issue: "Database connection pool exhaustion"
    successful_approach: "Increase pool size, add connection validation"
    confidence_boost: 0.20

  - issue: "QR code validation timezone bug"
    successful_approach: "Use UTC timezone for all time comparisons"
    confidence_boost: 0.10
```

### Memory Updates

Regularly update issue memory with:
- New decision patterns
- Successful fix approaches
- Common pitfalls to avoid
- Performance optimization tips

---

For more information about TIS DevAgent, refer to the main TIS DevAgent documentation.
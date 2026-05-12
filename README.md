# Employee Attendance System

A comprehensive employee attendance management system with QR code verification, leave management, and real-time dashboard. Built with Java Spring Boot backend, Next.js frontend, and PostgreSQL database.

## 🚀 Features

- **Attendance Tracking**: Check-in/check-out with QR code verification
- **Leave Management**: Submit and approve leave requests online
- **Real-time Dashboard**: View attendance statistics and reports
- **User Management**: Admin panel for employee and department management
- **Enterprise Ready**: Docker deployment for corporate intranets
- **TIS DevAgent Integration**: Designed as a target system for AI-powered maintenance

## 🏗️ Tech Stack

### Frontend
- **Next.js 15** - React framework with App Router
- **React 19** - UI library
- **TypeScript** - Type-safe JavaScript
- **shadcn/ui** - Modern component library
- **Tailwind CSS** - Utility-first CSS
- **Prisma** - Type-safe ORM
- **NextAuth.js** - Authentication

### Backend
- **Spring Boot 3.x** - Java application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database operations
- **PostgreSQL** - Primary database
- **JWT** - Token-based authentication
- **ZXing** - QR code generation

### Infrastructure
- **Docker Compose** - Container orchestration
- **GitHub** - Version control and CI/CD
- **Redis** - Session management and caching

## 📋 Prerequisites

- Docker and Docker Compose
- Java 17+
- Node.js 18+
- PostgreSQL 14+ (if not using Docker)

## 🛠️ Quick Start

### Using Docker (Recommended)

```bash
# Clone the repository
git clone https://github.com/yourusername/employee-attendance-system.git
cd employee-attendance-system

# Start all services
docker-compose up -d

# Access the application
# Frontend: http://localhost:3000
# Backend API: http://localhost:8080
# PostgreSQL: localhost:5432
```

### Manual Setup

#### Backend Setup

```bash
cd backend

# Configure database
# Edit src/main/resources/application.yml

# Build and run
mvn clean install
mvn spring-boot:run
```

#### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Configure environment
cp .env.example .env.local

# Run development server
npm run dev
```

## 📁 Project Structure

```
employee-attendance-system/
├── frontend/                    # Next.js application
│   ├── app/                    # Next.js 15 App Router
│   ├── components/             # React components
│   ├── lib/                    # Utility functions
│   ├── prisma/                 # Database schema
│   └── public/                 # Static assets
├── backend/                     # Spring Boot application
│   └── src/main/java/com/tis/attendance/
│       ├── controller/         # REST API controllers
│       ├── service/            # Business logic
│       ├── repository/         # Data access layer
│       ├── entity/             # Database entities
│       ├── dto/                # Data transfer objects
│       └── config/             # Configuration classes
├── docker/                      # Docker configuration
│   ├── docker-compose.yml      # Service orchestration
│   ├── Dockerfile.frontend     # Frontend container
│   └── Dockerfile.backend      # Backend container
├── docs/                        # Documentation
│   ├── API.md                  # API documentation
│   ├── DEPLOYMENT.md           # Deployment guide
│   └── TIS_DEVAGENT_SETUP.md   # TIS DevAgent integration
└── .github/                     # GitHub configuration
    ├── workflows/              # CI/CD pipelines
    └── ISSUE_TEMPLATE/         # Issue templates
```

## 🔐 Authentication

The system uses JWT (JSON Web Tokens) for authentication:

- User registration and login
- Token-based API access
- Role-based access control (Employee, Manager, HR, Admin)
- Refresh token mechanism for extended sessions

## 📱 Core Features

### Attendance Tracking

- **Check-in/Check-out**: Employees can check in and out using QR codes
- **QR Code Verification**: Secure QR code generation and validation
- **Attendance History**: View personal attendance records
- **Work Hours Calculation**: Automatic calculation of work hours

### Leave Management

- **Leave Requests**: Submit leave requests with reason and dates
- **Approval Workflow**: Managers can approve/reject requests
- **Leave Balance**: Track remaining leave days
- **Calendar Integration**: View leave on calendar

### Dashboard

- **Attendance Statistics**: Real-time attendance overview
- **Leave Overview**: Pending and approved leave requests
- **Reports**: Generate attendance reports
- **User Management**: Admin panel for employee management

## 🔧 API Documentation

API endpoints are documented in `docs/API.md`. Key endpoints include:

- Authentication: `/api/auth/*`
- Attendance: `/api/attendance/*`
- Leave Management: `/api/leave/*`
- Admin: `/api/admin/*`

## 🚢 Deployment

### Docker Deployment

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Manual Deployment

See `docs/DEPLOYMENT.md` for detailed deployment instructions, including:

- Server preparation
- Environment configuration
- SSL certificate setup
- Monitoring and maintenance

## 🧪 Testing

### Backend Tests

```bash
cd backend
mvn test
```

### Frontend Tests

```bash
cd frontend
npm test
```

### E2E Tests

```bash
npm run test:e2e
```

## 🤝 TIS DevAgent Integration

This system is designed as a target system for TIS DevAgent AI-powered maintenance:

- GitHub issue templates for bug reports
- Automated issue triage with labels
- CI/CD integration for automated testing
- Comprehensive documentation for AI analysis

See `docs/TIS_DEVAGENT_SETUP.md` for integration details.

## 📊 Database Schema

The system uses PostgreSQL with the following main tables:

- `users` - Employee information
- `attendance_records` - Attendance tracking
- `leave_requests` - Leave management
- `qr_codes` - QR code data
- `departments` - Organizational structure
- `roles` - User roles and permissions

## 🔒 Security

- Password hashing with BCrypt
- JWT token authentication
- Role-based access control
- Input validation and sanitization
- SQL injection prevention with JPA
- XSS protection

## 📈 Performance

- Database connection pooling
- Redis caching for sessions
- Optimized database queries
- Lazy loading for large datasets
- Pagination for list views

## 🌐 Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📧 Support

For support, please open an issue in the GitHub repository or contact the development team.

## 🎯 Roadmap

- [ ] Mobile app (React Native)
- [ ] Biometric authentication
- [ ] Advanced reporting and analytics
- [ ] Integration with payroll systems
- [ ] Multi-language support
- [ ] Offline mode support

---

**Built with ❤️ for enterprise attendance management**
export default function HomePage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-gradient-to-br from-blue-50 to-indigo-100">
      <div className="text-center space-y-4 p-8">
        <h1 className="text-4xl font-bold text-gray-900">
          Employee Attendance System
        </h1>
        <p className="text-xl text-gray-600">
          Modern attendance management with QR code verification
        </p>
        <div className="flex gap-4 justify-center pt-4">
          <a
            href="/login"
            className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
          >
            Login
          </a>
          <a
            href="/register"
            className="px-6 py-3 bg-white text-gray-900 rounded-lg hover:bg-gray-50 transition-colors border border-gray-300"
          >
            Register
          </a>
        </div>
      </div>
      <div className="absolute bottom-8 text-center text-gray-500 text-sm">
        <p>Built with Next.js 15, React 19, Spring Boot, and PostgreSQL</p>
        <p className="mt-2">© 2024 Employee Attendance System</p>
      </div>
    </div>
  );
}
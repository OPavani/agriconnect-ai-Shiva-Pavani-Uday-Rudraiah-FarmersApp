class AppConfig {
  static const String apiBaseUrl = String.fromEnvironment(
    'API_BASE_URL',
    // Default for Android emulator reaching local Spring Boot backend
    defaultValue: 'http://10.0.2.2:8080/api/v1',
  );
}

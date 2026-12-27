class ApiException implements Exception {
  final String message;
  final String code;
  final int? statusCode;

  ApiException({
    required this.message,
    this.code = 'API_ERROR',
    this.statusCode,
  });

  @override
  String toString() => message;
}

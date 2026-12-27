import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/models/agri_models.dart';
import '../../core/network/api_client.dart';
import '../../core/storage/token_storage.dart';

class AuthRepository {
  final ApiClient api;
  final TokenStorage tokenStorage;

  AuthRepository({required this.api, required this.tokenStorage});

  Future<Map<String, dynamic>> sendOtp(String phoneNumber) async {
    try {
      final res = await api.dio.post('/auth/send-otp', data: {'phoneNumber': phoneNumber});
      return res.data['data'] as Map<String, dynamic>;
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<UserModel> verifyOtp({
    required String phoneNumber,
    required String otp,
  }) async {
    try {
      final res = await api.dio.post('/auth/verify-otp', data: {
        'phoneNumber': phoneNumber,
        'otp': otp,
        'deviceInfo': 'flutter-android',
      });
      final data = res.data['data'] as Map<String, dynamic>;
      await tokenStorage.saveTokens(
        accessToken: data['accessToken'] as String,
        refreshToken: data['refreshToken'] as String,
      );
      return UserModel.fromJson(data['user'] as Map<String, dynamic>);
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<UserModel?> loadCurrentUser() async {
    final token = await tokenStorage.getAccessToken();
    if (token == null || token.isEmpty) return null;
    try {
      final res = await api.dio.get('/users/me');
      return UserModel.fromJson(res.data['data'] as Map<String, dynamic>);
    } catch (_) {
      return null;
    }
  }

  Future<void> logout() async {
    final refresh = await tokenStorage.getRefreshToken();
    try {
      await api.dio.post('/auth/logout', data: {'refreshToken': refresh});
    } catch (_) {
      // Clear local session regardless of network failure
    } finally {
      await tokenStorage.clear();
    }
  }
}

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepository(
    api: ref.watch(apiClientProvider),
    tokenStorage: ref.watch(tokenStorageProvider),
  );
});

class AuthController extends StateNotifier<AsyncValue<UserModel?>> {
  final AuthRepository _repo;

  AuthController(this._repo) : super(const AsyncValue.loading()) {
    restoreSession();
  }

  Future<void> restoreSession() async {
    state = const AsyncValue.loading();
    final user = await _repo.loadCurrentUser();
    state = AsyncValue.data(user);
  }

  Future<UserModel> verifyOtp(String phone, String otp) async {
    final user = await _repo.verifyOtp(phoneNumber: phone, otp: otp);
    state = AsyncValue.data(user);
    return user;
  }

  void setUser(UserModel user) {
    state = AsyncValue.data(user);
  }

  Future<void> logout() async {
    await _repo.logout();
    state = const AsyncValue.data(null);
  }
}

final authControllerProvider =
    StateNotifierProvider<AuthController, AsyncValue<UserModel?>>((ref) {
  return AuthController(ref.watch(authRepositoryProvider));
});

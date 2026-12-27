import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../features/auth/login_screen.dart';
import '../../features/auth/onboarding_screen.dart';
import '../../features/auth/otp_screen.dart';
import '../../features/auth/splash_screen.dart';
import '../../features/cultivation/cultivation_screens.dart';
import '../../features/dashboard/farmer_dashboard_screen.dart';
import '../../features/farm/farm_screens.dart';
import '../../features/farmer/farmer_registration_screen.dart';
import '../../features/farmer/profile_screen.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  return GoRouter(
    initialLocation: '/splash',
    routes: [
      GoRoute(path: '/splash', builder: (_, __) => const SplashScreen()),
      GoRoute(path: '/onboarding', builder: (_, __) => const OnboardingScreen()),
      GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),
      GoRoute(
        path: '/otp',
        builder: (_, state) => OtpScreen(phoneNumber: state.extra as String? ?? ''),
      ),
      GoRoute(path: '/register-farmer', builder: (_, __) => const FarmerRegistrationScreen()),
      GoRoute(path: '/dashboard', builder: (_, __) => const FarmerDashboardScreen()),
      GoRoute(path: '/profile', builder: (_, __) => const ProfileScreen()),
      GoRoute(path: '/farms', builder: (_, __) => const FarmListScreen()),
      GoRoute(path: '/farms/new', builder: (_, __) => const AddFarmScreen()),
      GoRoute(
        path: '/farms/:farmId/fields',
        builder: (_, state) => FieldListScreen(
          farmId: state.pathParameters['farmId']!,
          farmName: state.extra as String? ?? 'Fields',
        ),
      ),
      GoRoute(
        path: '/farms/:farmId/fields/new',
        builder: (_, state) => AddFieldScreen(farmId: state.pathParameters['farmId']!),
      ),
      GoRoute(
        path: '/fields/:fieldId/cultivations/new',
        builder: (_, state) => CropRegistrationScreen(
          fieldId: state.pathParameters['fieldId']!,
          usableAreaAcres: state.extra as num?,
        ),
      ),
      GoRoute(
        path: '/cultivations/:fieldCropId',
        builder: (_, state) => CultivationDetailScreen(
          fieldCropId: state.pathParameters['fieldCropId']!,
        ),
      ),
    ],
  );
});

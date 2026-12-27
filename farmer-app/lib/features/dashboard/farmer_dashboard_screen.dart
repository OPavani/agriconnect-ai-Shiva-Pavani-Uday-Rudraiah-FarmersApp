import 'package:flutter/material.dart';
import 'package:flutter_gen/gen_l10n/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/providers/locale_provider.dart';
import '../../core/repositories/agri_repository.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/common_widgets.dart';

class FarmerDashboardScreen extends ConsumerWidget {
  const FarmerDashboardScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context)!;
    final lang = ref.watch(localeProvider).languageCode;
    final dashboardAsync = ref.watch(dashboardProvider);

    return Scaffold(
      appBar: AppBar(
        title: Text(l10n.dashboard),
        actions: [
          const LanguageToggleChip(),
          IconButton(
            icon: const Icon(Icons.person),
            onPressed: () => context.push('/profile'),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async => ref.invalidate(dashboardProvider),
        child: dashboardAsync.when(
          loading: () => LoadingView(message: l10n.loading),
          error: (e, _) => ErrorView(
            message: e.toString(),
            retryLabel: l10n.retry,
            onRetry: () => ref.invalidate(dashboardProvider),
          ),
          data: (dash) => ListView(
            padding: const EdgeInsets.all(16),
            children: [
              // Greeting & farmer code
              Text(
                dash.farmerName,
                style: const TextStyle(fontSize: 22, fontWeight: FontWeight.bold),
              ),
              Text(
                dash.farmerCode,
                style: TextStyle(color: Colors.grey.shade700, fontSize: 13),
              ),
              const SizedBox(height: 16),

              // Summary metrics grid (crop-centric)
              Row(
                children: [
                  Expanded(
                    child: _StatCard(
                      icon: Icons.landscape,
                      label: l10n.totalCultivatedLand,
                      value: '${dash.totalCultivatedAcres} ${l10n.acresUnit}',
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: _StatCard(
                      icon: Icons.eco,
                      label: l10n.activeCrops,
                      value: '${dash.activeCropCount}',
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 12),
              Row(
                children: [
                  Expanded(
                    child: _StatCard(
                      icon: Icons.agriculture,
                      label: l10n.totalFarms,
                      value: '${dash.totalFarms}',
                      onTap: () => context.push('/farms'),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: _StatCard(
                      icon: Icons.grid_view,
                      label: l10n.totalFields,
                      value: '${dash.totalFields}',
                      onTap: () => context.push('/farms'),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 20),

              // Primary Action: Manage Farms / Fields / Crops
              ElevatedButton.icon(
                onPressed: () => context.push('/farms'),
                icon: const Icon(Icons.add_circle_outline),
                label: Text('${l10n.farms} • ${l10n.addCrop}'),
              ),
              const SizedBox(height: 20),

              // Reminders
              if (dash.upcomingReminders.isNotEmpty) ...[
                Text(
                  l10n.upcomingReminders,
                  style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                ),
                const SizedBox(height: 8),
                ...dash.upcomingReminders.map(
                  (r) => Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: Card(
                      color: const Color(0xFFFFF8E1),
                      child: ListTile(
                        leading: const Icon(Icons.notifications_active, color: AppTheme.warmAmber),
                        title: Text(r.message(lang), style: const TextStyle(fontWeight: FontWeight.w500)),
                        subtitle: Text(r.dueDate),
                        onTap: () => context.push('/cultivations/${r.fieldCropId}'),
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 16),
              ],

              // Active crops by field
              Text(
                l10n.activeCrops,
                style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
              ),
              const SizedBox(height: 8),
              if (dash.activeCrops.isEmpty)
                EmptyStateView(
                  icon: Icons.spa_outlined,
                  message: l10n.noActiveCrops,
                  actionLabel: l10n.addFarm,
                  onAction: () => context.push('/farms'),
                )
              else
                ...dash.activeCrops.map(
                  (crop) => Padding(
                    padding: const EdgeInsets.only(bottom: 10),
                    child: Card(
                      child: ListTile(
                        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
                        leading: CircleAvatar(
                          backgroundColor: AppTheme.primaryGreen.withOpacity(0.12),
                          child: const Icon(Icons.grass, color: AppTheme.primaryGreen),
                        ),
                        title: Text(
                          crop.cropLabel(lang),
                          style: const TextStyle(fontSize: 17, fontWeight: FontWeight.bold),
                        ),
                        subtitle: Text(
                          '${crop.farmName} → ${crop.fieldName}\n'
                          '${crop.cultivatedArea} ${crop.areaUnit} • '
                          '${crop.stageLabel(lang) ?? l10n.stage}',
                        ),
                        isThreeLine: true,
                        trailing: const Icon(Icons.chevron_right),
                        onTap: () => context.push('/cultivations/${crop.fieldCropId}'),
                      ),
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

class _StatCard extends StatelessWidget {
  final IconData icon;
  final String label;
  final String value;
  final VoidCallback? onTap;

  const _StatCard({
    required this.icon,
    required this.label,
    required this.value,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Card(
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(14),
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Icon(icon, color: AppTheme.primaryGreen),
              const SizedBox(height: 8),
              Text(value, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
              const SizedBox(height: 2),
              Text(label, style: TextStyle(fontSize: 13, color: Colors.grey.shade700)),
            ],
          ),
        ),
      ),
    );
  }
}

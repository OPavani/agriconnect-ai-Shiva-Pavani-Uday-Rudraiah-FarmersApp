import 'package:flutter/material.dart';
import 'package:flutter_gen/gen_l10n/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/models/agri_models.dart';
import '../../core/providers/locale_provider.dart';
import '../../core/repositories/agri_repository.dart';
import '../../core/widgets/common_widgets.dart';

class FarmListScreen extends ConsumerWidget {
  const FarmListScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context)!;
    final farmsAsync = ref.watch(farmsProvider);

    return Scaffold(
      appBar: AppBar(title: Text(l10n.farms)),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () async {
          await context.push('/farms/new');
          ref.invalidate(farmsProvider);
          ref.invalidate(dashboardProvider);
        },
        icon: const Icon(Icons.add),
        label: Text(l10n.addFarm),
      ),
      body: farmsAsync.when(
        loading: () => LoadingView(message: l10n.loading),
        error: (e, _) => ErrorView(
          message: e.toString(),
          retryLabel: l10n.retry,
          onRetry: () => ref.invalidate(farmsProvider),
        ),
        data: (farms) => farms.isEmpty
            ? EmptyStateView(
                icon: Icons.landscape_outlined,
                message: l10n.noFarmsYet,
                actionLabel: l10n.addFarm,
                onAction: () => context.push('/farms/new'),
              )
            : ListView.separated(
                padding: const EdgeInsets.all(16),
                itemCount: farms.length,
                separatorBuilder: (_, __) => const SizedBox(height: 10),
                itemBuilder: (_, i) {
                  final farm = farms[i];
                  return Card(
                    child: ListTile(
                      leading: const Icon(Icons.agriculture),
                      title: Text(farm.name, style: const TextStyle(fontWeight: FontWeight.bold)),
                      subtitle: Text('${farm.totalArea} ${farm.areaUnit} • ${farm.ownershipType}'),
                      trailing: const Icon(Icons.chevron_right),
                      onTap: () => context.push('/farms/${farm.id}/fields', extra: farm.name),
                    ),
                  );
                },
              ),
      ),
    );
  }
}

class AddFarmScreen extends ConsumerStatefulWidget {
  const AddFarmScreen({super.key});

  @override
  ConsumerState<AddFarmScreen> createState() => _AddFarmScreenState();
}

class _AddFarmScreenState extends ConsumerState<AddFarmScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  final _areaCtrl = TextEditingController();
  final _surveyCtrl = TextEditingController();
  String _unit = 'ACRE';
  bool _saving = false;
  String? _error;

  @override
  void dispose() {
    _nameCtrl.dispose();
    _areaCtrl.dispose();
    _surveyCtrl.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      await ref.read(agriRepositoryProvider).createFarm(
            name: _nameCtrl.text.trim(),
            totalArea: num.parse(_areaCtrl.text.trim()),
            areaUnit: _unit,
            surveyNumber: _surveyCtrl.text.trim(),
          );
      if (mounted) context.pop();
    } catch (e) {
      setState(() => _error = e.toString());
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    return Scaffold(
      appBar: AppBar(title: Text(l10n.addFarm)),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              TextFormField(
                controller: _nameCtrl,
                decoration: InputDecoration(labelText: l10n.farmName),
                validator: (v) => (v == null || v.trim().length < 2) ? l10n.farmName : null,
              ),
              const SizedBox(height: 16),
              Row(
                children: [
                  Expanded(
                    flex: 2,
                    child: TextFormField(
                      controller: _areaCtrl,
                      keyboardType: const TextInputType.numberWithOptions(decimal: true),
                      decoration: InputDecoration(labelText: l10n.totalArea),
                      validator: (v) {
                        final n = num.tryParse(v ?? '');
                        return (n == null || n <= 0) ? '> 0' : null;
                      },
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: DropdownButtonFormField<String>(
                      value: _unit,
                      decoration: InputDecoration(labelText: l10n.areaUnit),
                      items: const ['ACRE', 'HECTARE', 'CENT', 'GUNTA']
                          .map((u) => DropdownMenuItem(value: u, child: Text(u)))
                          .toList(),
                      onChanged: (v) => setState(() => _unit = v ?? 'ACRE'),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              TextFormField(
                controller: _surveyCtrl,
                decoration: InputDecoration(labelText: l10n.surveyNumber),
              ),
              if (_error != null) ...[
                const SizedBox(height: 12),
                Text(_error!, style: const TextStyle(color: Colors.redAccent)),
              ],
              const SizedBox(height: 24),
              ElevatedButton(
                onPressed: _saving ? null : _save,
                child: _saving ? const CircularProgressIndicator(color: Colors.white) : Text(l10n.save),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

final fieldsByFarmProvider =
    FutureProvider.autoDispose.family<List<FieldModel>, String>((ref, farmId) {
  return ref.watch(agriRepositoryProvider).listFields(farmId);
});

class FieldListScreen extends ConsumerWidget {
  final String farmId;
  final String farmName;
  const FieldListScreen({super.key, required this.farmId, required this.farmName});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context)!;
    final lang = ref.watch(localeProvider).languageCode;
    final fieldsAsync = ref.watch(fieldsByFarmProvider(farmId));

    return Scaffold(
      appBar: AppBar(title: Text(farmName)),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () async {
          await context.push('/farms/$farmId/fields/new');
          ref.invalidate(fieldsByFarmProvider(farmId));
          ref.invalidate(dashboardProvider);
        },
        icon: const Icon(Icons.add),
        label: Text(l10n.addField),
      ),
      body: fieldsAsync.when(
        loading: () => LoadingView(message: l10n.loading),
        error: (e, _) => ErrorView(
          message: e.toString(),
          retryLabel: l10n.retry,
          onRetry: () => ref.invalidate(fieldsByFarmProvider(farmId)),
        ),
        data: (fields) => fields.isEmpty
            ? EmptyStateView(
                icon: Icons.grid_view,
                message: l10n.noFieldsYet,
                actionLabel: l10n.addField,
                onAction: () => context.push('/farms/$farmId/fields/new'),
              )
            : ListView.separated(
                padding: const EdgeInsets.all(16),
                itemCount: fields.length,
                separatorBuilder: (_, __) => const SizedBox(height: 10),
                itemBuilder: (_, i) {
                  final f = fields[i];
                  return Card(
                    child: Padding(
                      padding: const EdgeInsets.all(14),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(f.name, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.bold)),
                          const SizedBox(height: 4),
                          Text('${l10n.usableArea}: ${f.usableArea} / ${f.totalArea} ${f.areaUnit}'),
                          if (f.soilLabel(lang) != null || f.irrigationLabel(lang) != null)
                            Text(
                              [f.soilLabel(lang), f.irrigationLabel(lang)]
                                  .whereType<String>()
                                  .join(' • '),
                              style: TextStyle(color: Colors.grey.shade700),
                            ),
                          const SizedBox(height: 10),
                          SizedBox(
                            height: 44,
                            child: ElevatedButton.icon(
                              onPressed: () => context.push(
                                '/fields/${f.id}/cultivations/new',
                                extra: f.usableAreaAcres,
                              ),
                              icon: const Icon(Icons.eco, size: 18),
                              label: Text(l10n.addCrop),
                            ),
                          ),
                        ],
                      ),
                    ),
                  );
                },
              ),
      ),
    );
  }
}

class AddFieldScreen extends ConsumerStatefulWidget {
  final String farmId;
  const AddFieldScreen({super.key, required this.farmId});

  @override
  ConsumerState<AddFieldScreen> createState() => _AddFieldScreenState();
}

class _AddFieldScreenState extends ConsumerState<AddFieldScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  final _totalCtrl = TextEditingController();
  final _usableCtrl = TextEditingController();
  String _unit = 'ACRE';
  String? _soilId;
  String? _irrigationId;
  List<NamedMasterItem> _soils = [];
  List<NamedMasterItem> _irrigations = [];
  bool _saving = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _loadMasters();
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    _totalCtrl.dispose();
    _usableCtrl.dispose();
    super.dispose();
  }

  Future<void> _loadMasters() async {
    final repo = ref.read(agriRepositoryProvider);
    final results = await Future.wait([repo.getSoilTypes(), repo.getIrrigationTypes()]);
    if (mounted) {
      setState(() {
        _soils = results[0];
        _irrigations = results[1];
      });
    }
  }

  Future<void> _save() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      await ref.read(agriRepositoryProvider).createField(
            farmId: widget.farmId,
            name: _nameCtrl.text.trim(),
            totalArea: num.parse(_totalCtrl.text.trim()),
            usableArea: num.parse(_usableCtrl.text.trim()),
            areaUnit: _unit,
            soilTypeId: _soilId,
            irrigationTypeId: _irrigationId,
          );
      if (mounted) context.pop();
    } catch (e) {
      setState(() => _error = e.toString());
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final lang = ref.watch(localeProvider).languageCode;

    return Scaffold(
      appBar: AppBar(title: Text(l10n.addField)),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              TextFormField(
                controller: _nameCtrl,
                decoration: InputDecoration(labelText: l10n.fieldName),
                validator: (v) => (v == null || v.trim().length < 2) ? l10n.fieldName : null,
              ),
              const SizedBox(height: 16),
              TextFormField(
                controller: _totalCtrl,
                keyboardType: const TextInputType.numberWithOptions(decimal: true),
                decoration: InputDecoration(labelText: l10n.totalArea),
                validator: (v) => (num.tryParse(v ?? '') ?? 0) <= 0 ? '> 0' : null,
              ),
              const SizedBox(height: 16),
              TextFormField(
                controller: _usableCtrl,
                keyboardType: const TextInputType.numberWithOptions(decimal: true),
                decoration: InputDecoration(labelText: l10n.usableArea),
                validator: (v) => (num.tryParse(v ?? '') ?? 0) <= 0 ? '> 0' : null,
              ),
              const SizedBox(height: 16),
              DropdownButtonFormField<String>(
                value: _unit,
                decoration: InputDecoration(labelText: l10n.areaUnit),
                items: const ['ACRE', 'HECTARE', 'CENT', 'GUNTA']
                    .map((u) => DropdownMenuItem(value: u, child: Text(u)))
                    .toList(),
                onChanged: (v) => setState(() => _unit = v ?? 'ACRE'),
              ),
              const SizedBox(height: 16),
              DropdownButtonFormField<String>(
                value: _soilId,
                decoration: InputDecoration(labelText: l10n.soilType),
                items: _soils.map((s) => DropdownMenuItem(value: s.id, child: Text(s.label(lang)))).toList(),
                onChanged: (v) => setState(() => _soilId = v),
              ),
              const SizedBox(height: 16),
              DropdownButtonFormField<String>(
                value: _irrigationId,
                decoration: InputDecoration(labelText: l10n.irrigationType),
                items: _irrigations
                    .map((i) => DropdownMenuItem(value: i.id, child: Text(i.label(lang))))
                    .toList(),
                onChanged: (v) => setState(() => _irrigationId = v),
              ),
              if (_error != null) ...[
                const SizedBox(height: 12),
                Text(_error!, style: const TextStyle(color: Colors.redAccent)),
              ],
              const SizedBox(height: 24),
              ElevatedButton(
                onPressed: _saving ? null : _save,
                child: _saving ? const CircularProgressIndicator(color: Colors.white) : Text(l10n.save),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

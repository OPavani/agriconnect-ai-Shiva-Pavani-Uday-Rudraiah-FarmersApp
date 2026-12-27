import 'package:flutter/material.dart';
import 'package:flutter_gen/gen_l10n/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/models/agri_models.dart';
import '../../core/providers/locale_provider.dart';
import '../../core/repositories/agri_repository.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/common_widgets.dart';

class CropRegistrationScreen extends ConsumerStatefulWidget {
  final String fieldId;
  final num? usableAreaAcres;
  const CropRegistrationScreen({super.key, required this.fieldId, this.usableAreaAcres});

  @override
  ConsumerState<CropRegistrationScreen> createState() => _CropRegistrationScreenState();
}

class _CropRegistrationScreenState extends ConsumerState<CropRegistrationScreen> {
  final _formKey = GlobalKey<FormState>();
  final _areaCtrl = TextEditingController();
  final _notesCtrl = TextEditingController();

  List<NamedMasterItem> _crops = [];
  List<NamedMasterItem> _varieties = [];
  List<NamedMasterItem> _seasons = [];
  List<NamedMasterItem> _stages = [];

  String? _cropId;
  String? _varietyId;
  String? _seasonId;
  String? _stageId;
  String _unit = 'ACRE';
  DateTime _sowingDate = DateTime.now();
  bool _loading = true;
  bool _saving = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _loadMasters();
  }

  @override
  void dispose() {
    _areaCtrl.dispose();
    _notesCtrl.dispose();
    super.dispose();
  }

  Future<void> _loadMasters() async {
    try {
      final repo = ref.read(agriRepositoryProvider);
      final res = await Future.wait([repo.getCrops(), repo.getSeasons()]);
      if (mounted) {
        setState(() {
          _crops = res[0];
          _seasons = res[1];
          _loading = false;
        });
      }
    } catch (e) {
      if (mounted) {
        setState(() {
          _error = e.toString();
          _loading = false;
        });
      }
    }
  }

  Future<void> _onCropChanged(String? cropId) async {
    setState(() {
      _cropId = cropId;
      _varietyId = null;
      _stageId = null;
      _varieties = [];
      _stages = [];
    });
    if (cropId != null) {
      final repo = ref.read(agriRepositoryProvider);
      final res = await Future.wait([repo.getVarieties(cropId), repo.getStages(cropId)]);
      if (mounted) {
        setState(() {
          _varieties = res[0];
          _stages = res[1];
        });
      }
    }
  }

  Future<void> _save() async {
    if (!_formKey.currentState!.validate() || _cropId == null) return;
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      final dateStr =
          '${_sowingDate.year.toString().padLeft(4, '0')}-${_sowingDate.month.toString().padLeft(2, '0')}-${_sowingDate.day.toString().padLeft(2, '0')}';
      final created = await ref.read(agriRepositoryProvider).createCultivation(
            fieldId: widget.fieldId,
            cropId: _cropId!,
            varietyId: _varietyId,
            seasonId: _seasonId,
            currentStageId: _stageId,
            cultivatedArea: num.parse(_areaCtrl.text.trim()),
            areaUnit: _unit,
            sowingDate: dateStr,
            notes: _notesCtrl.text.trim(),
          );
      ref.invalidate(dashboardProvider);
      if (mounted) context.go('/cultivations/${created.fieldCropId}');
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
      appBar: AppBar(title: Text(l10n.addCrop)),
      body: _loading
          ? LoadingView(message: l10n.loading)
          : SingleChildScrollView(
              padding: const EdgeInsets.all(20),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (widget.usableAreaAcres != null) ...[
                      Card(
                        color: const Color(0xFFE8F5E9),
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Text(
                            '${l10n.usableArea}: ${widget.usableAreaAcres} ${l10n.acresUnit}',
                            style: const TextStyle(fontWeight: FontWeight.w600, color: AppTheme.primaryGreen),
                          ),
                        ),
                      ),
                      const SizedBox(height: 16),
                    ],
                    DropdownButtonFormField<String>(
                      value: _cropId,
                      decoration: InputDecoration(labelText: l10n.crop),
                      items: _crops.map((c) => DropdownMenuItem(value: c.id, child: Text(c.label(lang)))).toList(),
                      onChanged: _onCropChanged,
                      validator: (v) => v == null ? l10n.crop : null,
                    ),
                    const SizedBox(height: 16),
                    DropdownButtonFormField<String>(
                      value: _varietyId,
                      decoration: InputDecoration(labelText: l10n.variety),
                      items: _varieties
                          .map((v) => DropdownMenuItem(value: v.id, child: Text(v.label(lang))))
                          .toList(),
                      onChanged: _varieties.isEmpty ? null : (v) => setState(() => _varietyId = v),
                    ),
                    const SizedBox(height: 16),
                    DropdownButtonFormField<String>(
                      value: _seasonId,
                      decoration: InputDecoration(labelText: l10n.season),
                      items: _seasons
                          .map((s) => DropdownMenuItem(value: s.id, child: Text(s.label(lang))))
                          .toList(),
                      onChanged: (v) => setState(() => _seasonId = v),
                    ),
                    const SizedBox(height: 16),
                    DropdownButtonFormField<String>(
                      value: _stageId,
                      decoration: InputDecoration(labelText: l10n.stage),
                      items: _stages
                          .map((s) => DropdownMenuItem(value: s.id, child: Text(s.label(lang))))
                          .toList(),
                      onChanged: _stages.isEmpty ? null : (v) => setState(() => _stageId = v),
                    ),
                    const SizedBox(height: 16),
                    Row(
                      children: [
                        Expanded(
                          flex: 2,
                          child: TextFormField(
                            controller: _areaCtrl,
                            keyboardType: const TextInputType.numberWithOptions(decimal: true),
                            decoration: InputDecoration(labelText: l10n.cultivatedArea),
                            validator: (v) => (num.tryParse(v ?? '') ?? 0) <= 0 ? '> 0' : null,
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
                    OutlinedButton.icon(
                      onPressed: () async {
                        final picked = await showDatePicker(
                          context: context,
                          initialDate: _sowingDate,
                          firstDate: DateTime(2020),
                          lastDate: DateTime.now().add(const Duration(days: 365)),
                        );
                        if (picked != null) setState(() => _sowingDate = picked);
                      },
                      icon: const Icon(Icons.calendar_today),
                      label: Text('${l10n.sowingDate}: ${_sowingDate.toIso8601String().substring(0, 10)}'),
                    ),
                    const SizedBox(height: 16),
                    TextFormField(
                      controller: _notesCtrl,
                      maxLines: 2,
                      decoration: InputDecoration(labelText: l10n.notes),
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

final cultivationHistoryProvider =
    FutureProvider.autoDispose.family<CultivationHistoryModel, String>((ref, id) {
  return ref.watch(agriRepositoryProvider).getCultivationHistory(id);
});

class CultivationDetailScreen extends ConsumerWidget {
  final String fieldCropId;
  const CultivationDetailScreen({super.key, required this.fieldCropId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context)!;
    final lang = ref.watch(localeProvider).languageCode;
    final historyAsync = ref.watch(cultivationHistoryProvider(fieldCropId));

    return Scaffold(
      appBar: AppBar(title: Text(l10n.cropDetails)),
      body: historyAsync.when(
        loading: () => LoadingView(message: l10n.loading),
        error: (e, _) => ErrorView(
          message: e.toString(),
          retryLabel: l10n.retry,
          onRetry: () => ref.invalidate(cultivationHistoryProvider(fieldCropId)),
        ),
        data: (h) {
          final c = h.cultivation;
          return RefreshIndicator(
            onRefresh: () async => ref.invalidate(cultivationHistoryProvider(fieldCropId)),
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          c.cropLabel(lang),
                          style: const TextStyle(fontSize: 22, fontWeight: FontWeight.bold),
                        ),
                        if (c.varietyLabel(lang) != null) Text(c.varietyLabel(lang)!),
                        const SizedBox(height: 8),
                        Text('${c.farmName} → ${c.fieldName}'),
                        Text('${c.cultivatedArea} ${c.areaUnit} • ${l10n.sowingDate}: ${c.sowingDate}'),
                        const SizedBox(height: 8),
                        Chip(
                          label: Text(c.stageLabel(lang) ?? c.status),
                          backgroundColor: const Color(0xFFE8F5E9),
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 16),

                // Quick log actions
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    ActionChip(
                      avatar: const Icon(Icons.assignment_outlined, size: 18),
                      label: Text(l10n.recordActivity),
                      onPressed: () => _showLogActivityDialog(context, ref, l10n),
                    ),
                    ActionChip(
                      avatar: const Icon(Icons.science_outlined, size: 18),
                      label: Text(l10n.recordFertilizer),
                      onPressed: () => _showLogFertilizerDialog(context, ref, l10n),
                    ),
                    ActionChip(
                      avatar: const Icon(Icons.medical_services_outlined, size: 18),
                      label: Text(l10n.recordTreatment),
                      onPressed: () => _showLogTreatmentDialog(context, ref, l10n),
                    ),
                  ],
                ),
                const SizedBox(height: 20),

                Text(l10n.cropHistory, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                const SizedBox(height: 8),

                if (h.stageHistory.isEmpty &&
                    h.activities.isEmpty &&
                    h.fertilizerApplications.isEmpty &&
                    h.treatments.isEmpty)
                  EmptyStateView(icon: Icons.history, message: l10n.noHistoryYet),

                ...h.stageHistory.map((s) => Card(
                      margin: const EdgeInsets.only(bottom: 8),
                      child: ListTile(
                        leading: const Icon(Icons.timeline, color: AppTheme.primaryGreen),
                        title: Text((lang == 'te' ? s['stageNameTe'] : s['stageNameEn'])?.toString() ?? ''),
                        subtitle: Text('${s['observedDate'] ?? ''} • ${s['notes'] ?? ''}'),
                      ),
                    )),
                ...h.activities.map((a) => Card(
                      margin: const EdgeInsets.only(bottom: 8),
                      child: ListTile(
                        leading: const Icon(Icons.task_alt, color: Colors.blueGrey),
                        title: Text('${a['activityType']} — ${a['description']}'),
                        subtitle: Text('${a['activityDate']}'),
                      ),
                    )),
                ...h.fertilizerApplications.map((f) => Card(
                      margin: const EdgeInsets.only(bottom: 8),
                      child: ListTile(
                        leading: const Icon(Icons.science, color: AppTheme.warmAmber),
                        title: Text('${f['fertilizerName']} (${f['quantity']} ${f['quantityUnit']})'),
                        subtitle: Text('${f['applicationDate']} • ${f['notes'] ?? ''}'),
                      ),
                    )),
                ...h.treatments.map((t) => Card(
                      margin: const EdgeInsets.only(bottom: 8),
                      child: ListTile(
                        leading: const Icon(Icons.healing, color: Colors.deepPurple),
                        title: Text('${t['treatmentType']} — ${t['productName']}'),
                        subtitle: Text('${t['treatmentDate']} • ${t['outcomeNotes'] ?? ''}'),
                      ),
                    )),
              ],
            ),
          );
        },
      ),
    );
  }

  Future<void> _showLogActivityDialog(
    BuildContext context,
    WidgetRef ref,
    AppLocalizations l10n,
  ) async {
    final typeCtrl = TextEditingController(text: 'IRRIGATION');
    final descCtrl = TextEditingController();
    final saved = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(l10n.recordActivity),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: typeCtrl, decoration: InputDecoration(labelText: l10n.activityType)),
            const SizedBox(height: 12),
            TextField(controller: descCtrl, decoration: InputDecoration(labelText: l10n.description)),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(l10n.cancel)),
          ElevatedButton(onPressed: () => Navigator.pop(ctx, true), child: Text(l10n.save)),
        ],
      ),
    );
    if (saved == true && descCtrl.text.trim().isNotEmpty) {
      await ref.read(agriRepositoryProvider).recordActivity(
            fieldCropId: fieldCropId,
            activityType: typeCtrl.text.trim(),
            activityDate: DateTime.now().toIso8601String().substring(0, 10),
            description: descCtrl.text.trim(),
          );
      ref.invalidate(cultivationHistoryProvider(fieldCropId));
    }
  }

  Future<void> _showLogFertilizerDialog(
    BuildContext context,
    WidgetRef ref,
    AppLocalizations l10n,
  ) async {
    final nameCtrl = TextEditingController();
    final qtyCtrl = TextEditingController();
    String unit = 'KG';
    final saved = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(l10n.recordFertilizer),
        content: StatefulBuilder(
          builder: (_, setDlgState) => Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(l10n.fertilizerNotice, style: const TextStyle(fontSize: 12)),
              const SizedBox(height: 12),
              TextField(controller: nameCtrl, decoration: InputDecoration(labelText: l10n.fertilizerName)),
              const SizedBox(height: 12),
              TextField(
                controller: qtyCtrl,
                keyboardType: const TextInputType.numberWithOptions(decimal: true),
                decoration: InputDecoration(labelText: l10n.quantity),
              ),
              const SizedBox(height: 12),
              DropdownButtonFormField<String>(
                value: unit,
                decoration: InputDecoration(labelText: l10n.areaUnit),
                items: const ['KG', 'GRAM', 'LITRE', 'ML', 'BAG']
                    .map((u) => DropdownMenuItem(value: u, child: Text(u)))
                    .toList(),
                onChanged: (v) => setDlgState(() => unit = v ?? 'KG'),
              ),
            ],
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(l10n.cancel)),
          ElevatedButton(onPressed: () => Navigator.pop(ctx, true), child: Text(l10n.save)),
        ],
      ),
    );
    final qty = num.tryParse(qtyCtrl.text.trim());
    if (saved == true && nameCtrl.text.trim().isNotEmpty && qty != null && qty > 0) {
      await ref.read(agriRepositoryProvider).recordFertilizer(
            fieldCropId: fieldCropId,
            fertilizerName: nameCtrl.text.trim(),
            quantity: qty,
            quantityUnit: unit,
            applicationDate: DateTime.now().toIso8601String().substring(0, 10),
          );
      ref.invalidate(cultivationHistoryProvider(fieldCropId));
    }
  }

  Future<void> _showLogTreatmentDialog(
    BuildContext context,
    WidgetRef ref,
    AppLocalizations l10n,
  ) async {
    final typeCtrl = TextEditingController(text: 'FUNGICIDE');
    final prodCtrl = TextEditingController();
    final saved = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(l10n.recordTreatment),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: typeCtrl, decoration: InputDecoration(labelText: l10n.treatmentType)),
            const SizedBox(height: 12),
            TextField(controller: prodCtrl, decoration: InputDecoration(labelText: l10n.productName)),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(l10n.cancel)),
          ElevatedButton(onPressed: () => Navigator.pop(ctx, true), child: Text(l10n.save)),
        ],
      ),
    );
    if (saved == true && prodCtrl.text.trim().isNotEmpty) {
      await ref.read(agriRepositoryProvider).recordTreatment(
            fieldCropId: fieldCropId,
            treatmentType: typeCtrl.text.trim(),
            productName: prodCtrl.text.trim(),
            treatmentDate: DateTime.now().toIso8601String().substring(0, 10),
          );
      ref.invalidate(cultivationHistoryProvider(fieldCropId));
    }
  }
}

import 'package:flutter/material.dart';
import 'package:flutter_gen/gen_l10n/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/models/agri_models.dart';
import '../../core/providers/locale_provider.dart';
import '../../core/repositories/agri_repository.dart';
import '../../core/widgets/common_widgets.dart';
import '../auth/auth_repository.dart';

class FarmerRegistrationScreen extends ConsumerStatefulWidget {
  const FarmerRegistrationScreen({super.key});

  @override
  ConsumerState<FarmerRegistrationScreen> createState() => _FarmerRegistrationScreenState();
}

class _FarmerRegistrationScreenState extends ConsumerState<FarmerRegistrationScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  final _expCtrl = TextEditingController();

  List<NamedMasterItem> _districts = [];
  List<NamedMasterItem> _mandals = [];
  List<NamedMasterItem> _villages = [];
  String? _districtId;
  String? _mandalId;
  String? _villageId;
  bool _loadingLocations = true;
  bool _submitting = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _loadDistricts();
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    _expCtrl.dispose();
    super.dispose();
  }

  Future<void> _loadDistricts() async {
    try {
      final list = await ref.read(agriRepositoryProvider).getDistricts();
      setState(() {
        _districts = list;
        _loadingLocations = false;
      });
    } catch (e) {
      setState(() {
        _error = e.toString();
        _loadingLocations = false;
      });
    }
  }

  Future<void> _onDistrictChanged(String? id) async {
    setState(() {
      _districtId = id;
      _mandalId = null;
      _villageId = null;
      _mandals = [];
      _villages = [];
    });
    if (id != null) {
      final list = await ref.read(agriRepositoryProvider).getMandals(id);
      if (mounted) setState(() => _mandals = list);
    }
  }

  Future<void> _onMandalChanged(String? id) async {
    setState(() {
      _mandalId = id;
      _villageId = null;
      _villages = [];
    });
    if (id != null) {
      final list = await ref.read(agriRepositoryProvider).getVillages(id);
      if (mounted) setState(() => _villages = list);
    }
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _submitting = true;
      _error = null;
    });
    try {
      final lang = ref.read(localeProvider).languageCode;
      await ref.read(agriRepositoryProvider).registerFarmer(
            fullName: _nameCtrl.text.trim(),
            preferredLanguage: lang,
            experienceYears: int.tryParse(_expCtrl.text.trim()),
            districtId: _districtId,
            mandalId: _mandalId,
            villageId: _villageId,
          );
      await ref.read(authControllerProvider.notifier).restoreSession();
      if (mounted) context.go('/dashboard');
    } catch (e) {
      setState(() => _error = e.toString());
    } finally {
      if (mounted) setState(() => _submitting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final lang = ref.watch(localeProvider).languageCode;

    return Scaffold(
      appBar: AppBar(
        title: Text(l10n.registerTitle),
        actions: const [LanguageToggleChip()],
      ),
      body: _loadingLocations
          ? LoadingView(message: l10n.loading)
          : SafeArea(
              child: SingleChildScrollView(
                padding: const EdgeInsets.all(20),
                child: Form(
                  key: _formKey,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      TextFormField(
                        controller: _nameCtrl,
                        decoration: InputDecoration(labelText: l10n.fullName),
                        validator: (v) => (v == null || v.trim().length < 2) ? l10n.fullName : null,
                      ),
                      const SizedBox(height: 16),
                      TextFormField(
                        controller: _expCtrl,
                        keyboardType: TextInputType.number,
                        decoration: InputDecoration(labelText: l10n.experienceYears),
                      ),
                      const SizedBox(height: 16),
                      DropdownButtonFormField<String>(
                        value: _districtId,
                        decoration: InputDecoration(labelText: l10n.district),
                        items: _districts
                            .map((d) => DropdownMenuItem(value: d.id, child: Text(d.label(lang))))
                            .toList(),
                        onChanged: _onDistrictChanged,
                      ),
                      const SizedBox(height: 16),
                      DropdownButtonFormField<String>(
                        value: _mandalId,
                        decoration: InputDecoration(labelText: l10n.mandal),
                        items: _mandals
                            .map((m) => DropdownMenuItem(value: m.id, child: Text(m.label(lang))))
                            .toList(),
                        onChanged: _mandals.isEmpty ? null : _onMandalChanged,
                      ),
                      const SizedBox(height: 16),
                      DropdownButtonFormField<String>(
                        value: _villageId,
                        decoration: InputDecoration(labelText: l10n.village),
                        items: _villages
                            .map((v) => DropdownMenuItem(value: v.id, child: Text(v.label(lang))))
                            .toList(),
                        onChanged: _villages.isEmpty ? null : (v) => setState(() => _villageId = v),
                      ),
                      if (_error != null) ...[
                        const SizedBox(height: 12),
                        Text(_error!, style: const TextStyle(color: Colors.redAccent)),
                      ],
                      const SizedBox(height: 24),
                      ElevatedButton(
                        onPressed: _submitting ? null : _submit,
                        child: _submitting
                            ? const CircularProgressIndicator(color: Colors.white)
                            : Text(l10n.saveAndContinue),
                      ),
                    ],
                  ),
                ),
              ),
            ),
    );
  }
}

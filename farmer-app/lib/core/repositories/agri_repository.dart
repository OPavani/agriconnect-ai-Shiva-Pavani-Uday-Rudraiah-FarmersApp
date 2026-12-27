import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/models/agri_models.dart';
import '../../core/network/api_client.dart';

class AgriRepository {
  final ApiClient api;
  AgriRepository(this.api);

  // Locations
  Future<List<NamedMasterItem>> getDistricts() => _getList('/locations/districts', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getMandals(String districtId) =>
      _getList('/locations/mandals?districtId=$districtId', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getVillages(String mandalId) =>
      _getList('/locations/villages?mandalId=$mandalId', NamedMasterItem.fromJson);

  // Master data
  Future<List<NamedMasterItem>> getSoilTypes() => _getList('/master/soil-types', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getIrrigationTypes() =>
      _getList('/master/irrigation-types', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getSeasons() => _getList('/master/seasons', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getCrops() => _getList('/master/crops', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getVarieties(String cropId) =>
      _getList('/master/crops/$cropId/varieties', NamedMasterItem.fromJson);
  Future<List<NamedMasterItem>> getStages(String cropId) =>
      _getList('/master/crops/$cropId/stages', NamedMasterItem.fromJson);

  // Farmer registration
  Future<Map<String, dynamic>> registerFarmer({
    required String fullName,
    required String preferredLanguage,
    int? experienceYears,
    String? districtId,
    String? mandalId,
    String? villageId,
  }) async {
    try {
      final res = await api.dio.post('/farmers', data: {
        'fullName': fullName,
        'preferredLanguage': preferredLanguage,
        if (experienceYears != null) 'experienceYears': experienceYears,
        if (districtId != null || mandalId != null || villageId != null)
          'location': {
            if (districtId != null) 'districtId': districtId,
            if (mandalId != null) 'mandalId': mandalId,
            if (villageId != null) 'villageId': villageId,
          },
      });
      return res.data['data'] as Map<String, dynamic>;
    } catch (e) {
      throw api.mapError(e);
    }
  }

  // Dashboard
  Future<FarmerDashboardModel> getDashboard() async {
    try {
      final res = await api.dio.get('/dashboard/farmer');
      return FarmerDashboardModel.fromJson(res.data['data'] as Map<String, dynamic>);
    } catch (e) {
      throw api.mapError(e);
    }
  }

  // Farms
  Future<List<FarmModel>> listFarms() => _getList('/farms', FarmModel.fromJson);

  Future<FarmModel> createFarm({
    required String name,
    required num totalArea,
    required String areaUnit,
    String? surveyNumber,
  }) async {
    try {
      final res = await api.dio.post('/farms', data: {
        'name': name,
        'totalArea': totalArea,
        'areaUnit': areaUnit,
        if (surveyNumber != null && surveyNumber.isNotEmpty) 'surveyNumber': surveyNumber,
      });
      return FarmModel.fromJson(res.data['data'] as Map<String, dynamic>);
    } catch (e) {
      throw api.mapError(e);
    }
  }

  // Fields
  Future<List<FieldModel>> listFields(String farmId) =>
      _getList('/farms/$farmId/fields', FieldModel.fromJson);

  Future<FieldModel> createField({
    required String farmId,
    required String name,
    required num totalArea,
    required num usableArea,
    required String areaUnit,
    String? soilTypeId,
    String? irrigationTypeId,
  }) async {
    try {
      final res = await api.dio.post('/farms/$farmId/fields', data: {
        'name': name,
        'totalArea': totalArea,
        'usableArea': usableArea,
        'areaUnit': areaUnit,
        if (soilTypeId != null) 'soilTypeId': soilTypeId,
        if (irrigationTypeId != null) 'irrigationTypeId': irrigationTypeId,
      });
      return FieldModel.fromJson(res.data['data'] as Map<String, dynamic>);
    } catch (e) {
      throw api.mapError(e);
    }
  }

  // Cultivations & History
  Future<List<CultivationModel>> listFieldCultivations(String fieldId) =>
      _getList('/fields/$fieldId/cultivations', CultivationModel.fromJson);

  Future<CultivationModel> createCultivation({
    required String fieldId,
    required String cropId,
    String? varietyId,
    String? seasonId,
    String? currentStageId,
    required num cultivatedArea,
    required String areaUnit,
    required String sowingDate,
    String? expectedHarvestDate,
    String? notes,
  }) async {
    try {
      final res = await api.dio.post('/fields/$fieldId/cultivations', data: {
        'cropId': cropId,
        if (varietyId != null) 'varietyId': varietyId,
        if (seasonId != null) 'seasonId': seasonId,
        if (currentStageId != null) 'currentStageId': currentStageId,
        'cultivatedArea': cultivatedArea,
        'areaUnit': areaUnit,
        'sowingDate': sowingDate,
        if (expectedHarvestDate != null && expectedHarvestDate.isNotEmpty)
          'expectedHarvestDate': expectedHarvestDate,
        if (notes != null && notes.isNotEmpty) 'notes': notes,
      });
      return CultivationModel.fromJson(res.data['data'] as Map<String, dynamic>);
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<CultivationHistoryModel> getCultivationHistory(String fieldCropId) async {
    try {
      final res = await api.dio.get('/cultivations/$fieldCropId/history');
      return CultivationHistoryModel.fromJson(res.data['data'] as Map<String, dynamic>);
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<void> recordStage({
    required String fieldCropId,
    required String stageId,
    required String observedDate,
    String? notes,
  }) async {
    try {
      await api.dio.post('/cultivations/$fieldCropId/stage-history', data: {
        'stageId': stageId,
        'observedDate': observedDate,
        if (notes != null && notes.isNotEmpty) 'notes': notes,
      });
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<void> recordActivity({
    required String fieldCropId,
    required String activityType,
    required String activityDate,
    required String description,
  }) async {
    try {
      await api.dio.post('/cultivations/$fieldCropId/activities', data: {
        'activityType': activityType,
        'activityDate': activityDate,
        'description': description,
      });
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<void> recordFertilizer({
    required String fieldCropId,
    required String fertilizerName,
    required num quantity,
    required String quantityUnit,
    required String applicationDate,
    String? notes,
  }) async {
    try {
      await api.dio.post('/cultivations/$fieldCropId/fertilizer-applications', data: {
        'fertilizerName': fertilizerName,
        'quantity': quantity,
        'quantityUnit': quantityUnit,
        'applicationDate': applicationDate,
        if (notes != null && notes.isNotEmpty) 'notes': notes,
      });
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<void> recordTreatment({
    required String fieldCropId,
    required String treatmentType,
    required String productName,
    required String treatmentDate,
    String? outcomeNotes,
  }) async {
    try {
      await api.dio.post('/cultivations/$fieldCropId/treatments', data: {
        'treatmentType': treatmentType,
        'productName': productName,
        'treatmentDate': treatmentDate,
        if (outcomeNotes != null && outcomeNotes.isNotEmpty) 'outcomeNotes': outcomeNotes,
      });
    } catch (e) {
      throw api.mapError(e);
    }
  }

  Future<List<T>> _getList<T>(String path, T Function(Map<String, dynamic>) fromJson) async {
    try {
      final res = await api.dio.get(path);
      final list = res.data['data'] as List<dynamic>? ?? [];
      return list.map((e) => fromJson(e as Map<String, dynamic>)).toList();
    } catch (e) {
      throw api.mapError(e);
    }
  }
}

final agriRepositoryProvider = Provider<AgriRepository>((ref) {
  return AgriRepository(ref.watch(apiClientProvider));
});

final dashboardProvider = FutureProvider.autoDispose<FarmerDashboardModel>((ref) {
  return ref.watch(agriRepositoryProvider).getDashboard();
});

final farmsProvider = FutureProvider.autoDispose<List<FarmModel>>((ref) {
  return ref.watch(agriRepositoryProvider).listFarms();
});

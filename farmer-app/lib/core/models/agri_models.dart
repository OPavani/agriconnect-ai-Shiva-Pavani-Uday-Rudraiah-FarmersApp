class NamedMasterItem {
  final String id;
  final String code;
  final String nameEn;
  final String nameTe;

  NamedMasterItem({
    required this.id,
    required this.code,
    required this.nameEn,
    required this.nameTe,
  });

  String label(String lang) => lang == 'te' ? nameTe : nameEn;

  factory NamedMasterItem.fromJson(Map<String, dynamic> json) => NamedMasterItem(
        id: json['id'] as String,
        code: json['code'] as String? ?? '',
        nameEn: json['nameEn'] as String? ?? '',
        nameTe: json['nameTe'] as String? ?? '',
      );
}

class UserModel {
  final String id;
  final String phoneNumber;
  final String? fullName;
  final String preferredLanguage;
  final bool farmerProfileCompleted;

  UserModel({
    required this.id,
    required this.phoneNumber,
    this.fullName,
    required this.preferredLanguage,
    required this.farmerProfileCompleted,
  });

  factory UserModel.fromJson(Map<String, dynamic> json) => UserModel(
        id: json['id'] as String,
        phoneNumber: json['phoneNumber'] as String,
        fullName: json['fullName'] as String?,
        preferredLanguage: json['preferredLanguage'] as String? ?? 'te',
        farmerProfileCompleted: json['farmerProfileCompleted'] as bool? ?? false,
      );
}

class FarmModel {
  final String id;
  final String name;
  final num totalArea;
  final String areaUnit;
  final num totalAreaAcres;
  final String? surveyNumber;
  final String ownershipType;

  FarmModel({
    required this.id,
    required this.name,
    required this.totalArea,
    required this.areaUnit,
    required this.totalAreaAcres,
    this.surveyNumber,
    required this.ownershipType,
  });

  factory FarmModel.fromJson(Map<String, dynamic> json) => FarmModel(
        id: json['id'] as String,
        name: json['name'] as String,
        totalArea: json['totalArea'] as num,
        areaUnit: json['areaUnit'] as String,
        totalAreaAcres: json['totalAreaAcres'] as num,
        surveyNumber: json['surveyNumber'] as String?,
        ownershipType: json['ownershipType'] as String? ?? 'OWNED',
      );
}

class FieldModel {
  final String id;
  final String farmId;
  final String farmName;
  final String name;
  final num totalArea;
  final num usableArea;
  final String areaUnit;
  final num usableAreaAcres;
  final String? soilTypeNameEn;
  final String? soilTypeNameTe;
  final String? irrigationTypeNameEn;
  final String? irrigationTypeNameTe;

  FieldModel({
    required this.id,
    required this.farmId,
    required this.farmName,
    required this.name,
    required this.totalArea,
    required this.usableArea,
    required this.areaUnit,
    required this.usableAreaAcres,
    this.soilTypeNameEn,
    this.soilTypeNameTe,
    this.irrigationTypeNameEn,
    this.irrigationTypeNameTe,
  });

  String? soilLabel(String lang) => lang == 'te' ? soilTypeNameTe : soilTypeNameEn;
  String? irrigationLabel(String lang) => lang == 'te' ? irrigationTypeNameTe : irrigationTypeNameEn;

  factory FieldModel.fromJson(Map<String, dynamic> json) => FieldModel(
        id: json['id'] as String,
        farmId: json['farmId'] as String,
        farmName: json['farmName'] as String? ?? '',
        name: json['name'] as String,
        totalArea: json['totalArea'] as num,
        usableArea: json['usableArea'] as num,
        areaUnit: json['areaUnit'] as String,
        usableAreaAcres: json['usableAreaAcres'] as num,
        soilTypeNameEn: json['soilTypeNameEn'] as String?,
        soilTypeNameTe: json['soilTypeNameTe'] as String?,
        irrigationTypeNameEn: json['irrigationTypeNameEn'] as String?,
        irrigationTypeNameTe: json['irrigationTypeNameTe'] as String?,
      );
}

class CultivationModel {
  final String fieldCropId;
  final String fieldId;
  final String fieldName;
  final String farmId;
  final String farmName;
  final String cropId;
  final String cropNameEn;
  final String cropNameTe;
  final String? varietyNameEn;
  final String? varietyNameTe;
  final String? seasonNameEn;
  final String? seasonNameTe;
  final String? currentStageId;
  final String? currentStageNameEn;
  final String? currentStageNameTe;
  final num cultivatedArea;
  final String areaUnit;
  final num cultivatedAreaAcres;
  final String sowingDate;
  final String? expectedHarvestDate;
  final String status;

  CultivationModel({
    required this.fieldCropId,
    required this.fieldId,
    required this.fieldName,
    required this.farmId,
    required this.farmName,
    required this.cropId,
    required this.cropNameEn,
    required this.cropNameTe,
    this.varietyNameEn,
    this.varietyNameTe,
    this.seasonNameEn,
    this.seasonNameTe,
    this.currentStageId,
    this.currentStageNameEn,
    this.currentStageNameTe,
    required this.cultivatedArea,
    required this.areaUnit,
    required this.cultivatedAreaAcres,
    required this.sowingDate,
    this.expectedHarvestDate,
    required this.status,
  });

  String cropLabel(String lang) => lang == 'te' ? cropNameTe : cropNameEn;
  String? varietyLabel(String lang) => lang == 'te' ? varietyNameTe : varietyNameEn;
  String? stageLabel(String lang) => lang == 'te' ? currentStageNameTe : currentStageNameEn;

  factory CultivationModel.fromJson(Map<String, dynamic> json) => CultivationModel(
        fieldCropId: json['fieldCropId'] as String,
        fieldId: json['fieldId'] as String,
        fieldName: json['fieldName'] as String? ?? '',
        farmId: json['farmId'] as String,
        farmName: json['farmName'] as String? ?? '',
        cropId: json['cropId'] as String,
        cropNameEn: json['cropNameEn'] as String? ?? '',
        cropNameTe: json['cropNameTe'] as String? ?? '',
        varietyNameEn: json['varietyNameEn'] as String?,
        varietyNameTe: json['varietyNameTe'] as String?,
        seasonNameEn: json['seasonNameEn'] as String?,
        seasonNameTe: json['seasonNameTe'] as String?,
        currentStageId: json['currentStageId'] as String?,
        currentStageNameEn: json['currentStageNameEn'] as String?,
        currentStageNameTe: json['currentStageNameTe'] as String?,
        cultivatedArea: json['cultivatedArea'] as num,
        areaUnit: json['areaUnit'] as String,
        cultivatedAreaAcres: json['cultivatedAreaAcres'] as num,
        sowingDate: json['sowingDate'] as String,
        expectedHarvestDate: json['expectedHarvestDate'] as String?,
        status: json['status'] as String,
      );
}

class ReminderModel {
  final String fieldCropId;
  final String cropNameEn;
  final String cropNameTe;
  final String reminderType;
  final String messageEn;
  final String messageTe;
  final String dueDate;

  ReminderModel({
    required this.fieldCropId,
    required this.cropNameEn,
    required this.cropNameTe,
    required this.reminderType,
    required this.messageEn,
    required this.messageTe,
    required this.dueDate,
  });

  String message(String lang) => lang == 'te' ? messageTe : messageEn;

  factory ReminderModel.fromJson(Map<String, dynamic> json) => ReminderModel(
        fieldCropId: json['fieldCropId'] as String,
        cropNameEn: json['cropNameEn'] as String? ?? '',
        cropNameTe: json['cropNameTe'] as String? ?? '',
        reminderType: json['reminderType'] as String? ?? '',
        messageEn: json['messageEn'] as String? ?? '',
        messageTe: json['messageTe'] as String? ?? '',
        dueDate: json['dueDate'] as String? ?? '',
      );
}

class FarmerDashboardModel {
  final String farmerId;
  final String farmerName;
  final String farmerCode;
  final int totalFarms;
  final int totalFields;
  final int activeCropCount;
  final num totalCultivatedAcres;
  final List<CultivationModel> activeCrops;
  final List<ReminderModel> upcomingReminders;

  FarmerDashboardModel({
    required this.farmerId,
    required this.farmerName,
    required this.farmerCode,
    required this.totalFarms,
    required this.totalFields,
    required this.activeCropCount,
    required this.totalCultivatedAcres,
    required this.activeCrops,
    required this.upcomingReminders,
  });

  factory FarmerDashboardModel.fromJson(Map<String, dynamic> json) => FarmerDashboardModel(
        farmerId: json['farmerId'] as String,
        farmerName: json['farmerName'] as String? ?? '',
        farmerCode: json['farmerCode'] as String? ?? '',
        totalFarms: (json['totalFarms'] as num?)?.toInt() ?? 0,
        totalFields: (json['totalFields'] as num?)?.toInt() ?? 0,
        activeCropCount: (json['activeCropCount'] as num?)?.toInt() ?? 0,
        totalCultivatedAcres: json['totalCultivatedAcres'] as num? ?? 0,
        activeCrops: (json['activeCrops'] as List<dynamic>? ?? [])
            .map((e) => CultivationModel.fromJson(e as Map<String, dynamic>))
            .toList(),
        upcomingReminders: (json['upcomingReminders'] as List<dynamic>? ?? [])
            .map((e) => ReminderModel.fromJson(e as Map<String, dynamic>))
            .toList(),
      );
}

class CultivationHistoryModel {
  final CultivationModel cultivation;
  final List<Map<String, dynamic>> stageHistory;
  final List<Map<String, dynamic>> activities;
  final List<Map<String, dynamic>> fertilizerApplications;
  final List<Map<String, dynamic>> treatments;

  CultivationHistoryModel({
    required this.cultivation,
    required this.stageHistory,
    required this.activities,
    required this.fertilizerApplications,
    required this.treatments,
  });

  factory CultivationHistoryModel.fromJson(Map<String, dynamic> json) => CultivationHistoryModel(
        cultivation: CultivationModel.fromJson(json['cultivation'] as Map<String, dynamic>),
        stageHistory: (json['stageHistory'] as List<dynamic>? ?? []).cast<Map<String, dynamic>>(),
        activities: (json['activities'] as List<dynamic>? ?? []).cast<Map<String, dynamic>>(),
        fertilizerApplications:
            (json['fertilizerApplications'] as List<dynamic>? ?? []).cast<Map<String, dynamic>>(),
        treatments: (json['treatments'] as List<dynamic>? ?? []).cast<Map<String, dynamic>>(),
      );
}

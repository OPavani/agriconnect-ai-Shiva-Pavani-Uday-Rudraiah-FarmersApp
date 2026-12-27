import 'package:agriconnect_farmer/core/models/agri_models.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('CultivationModel parses bilingual fields and returns Telugu label when lang is te', () {
    final model = CultivationModel.fromJson({
      'fieldCropId': '11111111-1111-1111-1111-111111111111',
      'fieldId': '22222222-2222-2222-2222-222222222222',
      'fieldName': 'Field A1',
      'farmId': '33333333-3333-3333-3333-333333333333',
      'farmName': 'Farm A',
      'cropId': '44444444-4444-4444-4444-444444444444',
      'cropNameEn': 'Paddy (Rice)',
      'cropNameTe': 'వరి',
      'currentStageNameEn': 'Vegetative Growth',
      'currentStageNameTe': 'ఏపుగా పెరిగే దశ',
      'cultivatedArea': 2,
      'areaUnit': 'ACRE',
      'cultivatedAreaAcres': 2.0,
      'sowingDate': '2026-07-01',
      'status': 'ACTIVE',
    });

    expect(model.cropLabel('te'), 'వరి');
    expect(model.cropLabel('en'), 'Paddy (Rice)');
    expect(model.stageLabel('te'), 'ఏపుగా పెరిగే దశ');
  });
}

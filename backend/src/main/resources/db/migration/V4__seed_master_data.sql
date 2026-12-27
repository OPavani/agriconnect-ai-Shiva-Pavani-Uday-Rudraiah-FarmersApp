-- ============================================================================
-- V4: SAMPLE MASTER DATA (Clearly Labeled — Andhra Pradesh Development Seed)
-- NOTE: Contains NO fabricated official agricultural recommendations,
--       chemical dosages, or invented research documents.
-- ============================================================================

-- Andhra Pradesh Districts (representative sample with Telugu & English names)
INSERT INTO districts (state_code, code, name_en, name_te) VALUES
    ('AP', 'AP-GNT', 'Guntur', 'గుంటూరు'),
    ('AP', 'AP-NTR', 'NTR (Vijayawada)', 'ఎన్టీఆర్ (విజయవాడ)'),
    ('AP', 'AP-KRI', 'Krishna', 'కృష్ణా'),
    ('AP', 'AP-EGD', 'East Godavari', 'తూర్పు గోదావరి'),
    ('AP', 'AP-WGD', 'West Godavari', 'పశ్చిమ గోదావరి'),
    ('AP', 'AP-ELR', 'Eluru', 'ఏలూరు'),
    ('AP', 'AP-KKD', 'Kakinada', 'కాకినాడ'),
    ('AP', 'AP-KNM', 'Konaseema', 'కోనసీమ'),
    ('AP', 'AP-PLN', 'Palnadu', 'పల్నాడు'),
    ('AP', 'AP-BPT', 'Bapatla', 'బాపట్ల'),
    ('AP', 'AP-PKM', 'Prakasam', 'ప్రకాశం'),
    ('AP', 'AP-NLR', 'SPSR Nellore', 'ఎస్పీఎస్ఆర్ నెల్లూరు'),
    ('AP', 'AP-CTR', 'Chittoor', 'చిత్తూరు'),
    ('AP', 'AP-TPT', 'Tirupati', 'తిరుపతి'),
    ('AP', 'AP-YSR', 'YSR Kadapa', 'వైఎస్ఆర్ కడప'),
    ('AP', 'AP-ATP', 'Anantapuramu', 'అనంతపురము'),
    ('AP', 'AP-KRN', 'Kurnool', 'కర్నూలు'),
    ('AP', 'AP-VSP', 'Visakhapatnam', 'విశాఖపట్నం'),
    ('AP', 'AP-VZM', 'Vizianagaram', 'విజయనగరం'),
    ('AP', 'AP-SKL', 'Srikakulam', 'శ్రీకాకుళం');

-- Sample Mandals
INSERT INTO mandals (district_id, code, name_en, name_te)
SELECT id, 'GNT-TEN', 'Tenali', 'తెనాలి' FROM districts WHERE code = 'AP-GNT'
UNION ALL SELECT id, 'GNT-MGL', 'Mangalagiri', 'మంగళగిరి' FROM districts WHERE code = 'AP-GNT'
UNION ALL SELECT id, 'GNT-PNN', 'Ponnur', 'పొన్నూరు' FROM districts WHERE code = 'AP-GNT'
UNION ALL SELECT id, 'NTR-MLV', 'Mylavaram', 'మైలవరం' FROM districts WHERE code = 'AP-NTR'
UNION ALL SELECT id, 'NTR-IGP', 'Ibrahimpatnam', 'ఇబ్రహీంపట్నం' FROM districts WHERE code = 'AP-NTR'
UNION ALL SELECT id, 'KRI-GDV', 'Gudivada', 'గుడివాడ' FROM districts WHERE code = 'AP-KRI'
UNION ALL SELECT id, 'KRI-VYY', 'Vuyyuru', 'వుయ్యూరు' FROM districts WHERE code = 'AP-KRI'
UNION ALL SELECT id, 'EGD-RJY', 'Rajahmundry Rural', 'రాజమండ్రి రూరల్' FROM districts WHERE code = 'AP-EGD'
UNION ALL SELECT id, 'ATP-DHN', 'Dharmavaram', 'ధర్మవరం' FROM districts WHERE code = 'AP-ATP'
UNION ALL SELECT id, 'KRN-ADN', 'Adoni', 'ఆదోని' FROM districts WHERE code = 'AP-KRN'
UNION ALL SELECT id, 'VSP-ANK', 'Anandapuram', 'ఆనందపురం' FROM districts WHERE code = 'AP-VSP';

-- Sample Villages
INSERT INTO villages (mandal_id, code, name_en, name_te, pincode)
SELECT id, 'GNT-TEN-ANG', 'Angalakuduru', 'అంగలకుదురు', '522211' FROM mandals WHERE code = 'GNT-TEN'
UNION ALL SELECT id, 'GNT-TEN-KLP', 'Kolakaluru', 'కొలకలూరు', '522307' FROM mandals WHERE code = 'GNT-TEN'
UNION ALL SELECT id, 'GNT-MGL-NID', 'Nidamarru', 'నిడమర్రు', '522503' FROM mandals WHERE code = 'GNT-MGL'
UNION ALL SELECT id, 'GNT-PNN-NDU', 'Nidubrolu', 'నిడుబ్రోలు', '522124' FROM mandals WHERE code = 'GNT-PNN'
UNION ALL SELECT id, 'NTR-MLV-VEL', 'Velvadam', 'వెల్వడం', '521230' FROM mandals WHERE code = 'NTR-MLV'
UNION ALL SELECT id, 'NTR-IGP-KND', 'Kondapalli', 'కొండపల్లి', '521228' FROM mandals WHERE code = 'NTR-IGP'
UNION ALL SELECT id, 'KRI-GDV-BOM', 'Bommuluru', 'బొమ్ములూరు', '521301' FROM mandals WHERE code = 'KRI-GDV'
UNION ALL SELECT id, 'KRI-VYY-KAD', 'Katuru', 'కాటూరు', '521165' FROM mandals WHERE code = 'KRI-VYY'
UNION ALL SELECT id, 'EGD-RJY-KAD', 'Kadiyam', 'కడియం', '533126' FROM mandals WHERE code = 'EGD-RJY'
UNION ALL SELECT id, 'ATP-DHN-GOT', 'Gotluru', 'గొట్లూరు', '515671' FROM mandals WHERE code = 'ATP-DHN'
UNION ALL SELECT id, 'KRN-ADN-KUP', 'Kuppala', 'కుప్పల', '518301' FROM mandals WHERE code = 'KRN-ADN'
UNION ALL SELECT id, 'VSP-ANK-GAM', 'Gambheeram', 'గంభీరం', '531163' FROM mandals WHERE code = 'VSP-ANK';

-- Soil Types
INSERT INTO soil_types (code, name_en, name_te, description) VALUES
    ('BLACK_COTTON', 'Black Cotton Soil', 'నల్ల రేగడి నేల', 'Sample master entry'),
    ('RED_LOAMY', 'Red Loamy Soil', 'ఎర్ర గరప నేల', 'Sample master entry'),
    ('ALLUVIAL', 'Alluvial Soil', 'ఒండ్రు నేల', 'Sample master entry'),
    ('SANDY_LOAM', 'Sandy Loam', 'ఇసుక గరప నేల', 'Sample master entry'),
    ('CLAYEY', 'Clayey Soil', 'బంక మట్టి నేల', 'Sample master entry'),
    ('LATERITE', 'Laterite Soil', 'లాటరైట్ నేల', 'Sample master entry'),
    ('SALINE', 'Saline / Alkaline Soil', 'చౌడు నేల', 'Sample master entry');

-- Irrigation Types
INSERT INTO irrigation_types (code, name_en, name_te, description) VALUES
    ('CANAL', 'Canal Irrigation', 'కాలువ నీరు', 'Sample master entry'),
    ('BOREWELL', 'Borewell', 'బోరు బావి', 'Sample master entry'),
    ('DRIP', 'Drip Irrigation', 'బిందు సేద్యం', 'Sample master entry'),
    ('SPRINKLER', 'Sprinkler Irrigation', 'తుంపర సేద్యం', 'Sample master entry'),
    ('RAINFED', 'Rainfed', 'వర్షాధారం', 'Sample master entry'),
    ('TANK', 'Tank / Pond', 'చెరువు / కుంట', 'Sample master entry'),
    ('LIFT', 'Lift Irrigation', 'ఎత్తిపోతల', 'Sample master entry');

-- Cultivation Seasons
INSERT INTO cultivation_seasons (code, name_en, name_te, start_month, end_month) VALUES
    ('KHARIF', 'Kharif', 'ఖరీఫ్', 6, 11),
    ('RABI', 'Rabi', 'రబీ', 11, 4),
    ('ZAID', 'Zaid / Summer', 'వేసవి సాగు', 3, 6);

-- Common Andhra Pradesh Crops (Sample Master Data)
INSERT INTO crops (code, name_en, name_te, scientific_name, category, typical_duration_days) VALUES
    ('PADDY', 'Paddy (Rice)', 'వరి', 'Oryza sativa', 'CEREAL', 135),
    ('GROUNDNUT', 'Groundnut', 'వేరుశెనగ', 'Arachis hypogaea', 'OILSEED', 110),
    ('COTTON', 'Cotton', 'పత్తి', 'Gossypium hirsutum', 'FIBRE', 160),
    ('CHILLI', 'Chilli', 'మిరప', 'Capsicum annuum', 'SPICE', 180),
    ('MAIZE', 'Maize', 'మొక్కజొన్న', 'Zea mays', 'CEREAL', 110),
    ('BLACKGRAM', 'Black Gram', 'మినుములు', 'Vigna mungo', 'PULSE', 80),
    ('REDGRAM', 'Red Gram', 'కందులు', 'Cajanus cajan', 'PULSE', 165),
    ('SUGARCANE', 'Sugarcane', 'చెరకు', 'Saccharum officinarum', 'COMMERCIAL', 330),
    ('BANANA', 'Banana', 'అరటి', 'Musa spp.', 'FRUIT', 300),
    ('TURMERIC', 'Turmeric', 'పసుపు', 'Curcuma longa', 'SPICE', 240);

-- Sample Crop Varieties (clearly flagged is_sample_data = TRUE)
INSERT INTO crop_varieties (crop_id, code, name_en, name_te, duration_days, is_sample_data)
SELECT id, 'PADDY-BPT5204', 'BPT 5204 (Samba Mahsuri)', 'బిపిటి 5204 (సాంబ మసూరి)', 145, TRUE FROM crops WHERE code = 'PADDY'
UNION ALL SELECT id, 'PADDY-MTU1010', 'MTU 1010', 'ఎం.టి.యు 1010', 120, TRUE FROM crops WHERE code = 'PADDY'
UNION ALL SELECT id, 'PADDY-MTU7029', 'MTU 7029 (Swarna)', 'ఎం.టి.యు 7029 (స్వర్ణ)', 150, TRUE FROM crops WHERE code = 'PADDY'
UNION ALL SELECT id, 'GN-K6', 'Kadiri 6 (K-6)', 'కదిరి 6 (కె-6)', 105, TRUE FROM crops WHERE code = 'GROUNDNUT'
UNION ALL SELECT id, 'GN-TAG24', 'TAG 24', 'టి.ఎ.జి 24', 105, TRUE FROM crops WHERE code = 'GROUNDNUT'
UNION ALL SELECT id, 'CTN-GENERIC', 'Standard Bt Hybrid (Sample)', 'ప్రామాణిక పత్తి రకం (నమూనా)', 160, TRUE FROM crops WHERE code = 'COTTON'
UNION ALL SELECT id, 'CHL-TEJA', 'Teja / G4 (Sample)', 'తేజ / జి4 (నమూనా)', 180, TRUE FROM crops WHERE code = 'CHILLI'
UNION ALL SELECT id, 'MZ-GENERIC', 'Hybrid Maize (Sample)', 'హైబ్రిడ్ మొక్కజొన్న (నమూనా)', 110, TRUE FROM crops WHERE code = 'MAIZE'
UNION ALL SELECT id, 'BG-LBG752', 'LBG 752 (Sample)', 'ఎల్.బి.జి 752 (నమూనా)', 80, TRUE FROM crops WHERE code = 'BLACKGRAM'
UNION ALL SELECT id, 'RG-LRG52', 'LRG 52 (Sample)', 'ఎల్.ఆర్.జి 52 (నమూనా)', 165, TRUE FROM crops WHERE code = 'REDGRAM';

-- Generic Crop Growth Stages for every seeded crop (no dosage/treatment advice)
INSERT INTO crop_stages (crop_id, code, name_en, name_te, sequence_order)
SELECT id, 'LAND_PREP', 'Land Preparation', 'భూమి తయారీ', 1 FROM crops
UNION ALL SELECT id, 'SOWING', 'Sowing / Transplanting', 'విత్తడం / నాట్లు వేయడం', 2 FROM crops
UNION ALL SELECT id, 'VEGETATIVE', 'Vegetative Growth', 'ఏపుగా పెరిగే దశ', 3 FROM crops
UNION ALL SELECT id, 'FLOWERING', 'Flowering', 'పూత దశ', 4 FROM crops
UNION ALL SELECT id, 'FRUITING', 'Grain / Pod / Fruit Development', 'గింజ / కాయ అభివృద్ధి దశ', 5 FROM crops
UNION ALL SELECT id, 'MATURITY', 'Maturity & Harvest', 'కోత దశ', 6 FROM crops;

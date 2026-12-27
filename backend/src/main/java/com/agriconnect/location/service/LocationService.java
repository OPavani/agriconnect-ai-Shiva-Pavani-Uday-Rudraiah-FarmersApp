package com.agriconnect.location.service;

import com.agriconnect.common.exception.ResourceNotFoundException;
import com.agriconnect.location.dto.*;
import com.agriconnect.location.entity.*;
import com.agriconnect.location.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LocationService {

    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final VillageRepository villageRepository;
    private final LocationRepository locationRepository;

    public LocationService(DistrictRepository districtRepository,
                           MandalRepository mandalRepository,
                           VillageRepository villageRepository,
                           LocationRepository locationRepository) {
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.villageRepository = villageRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<DistrictResponse> listDistricts() {
        return districtRepository.findByActiveTrueOrderByNameEnAsc().stream()
                .map(d -> new DistrictResponse(d.getId(), d.getCode(), d.getNameEn(), d.getNameTe()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MandalResponse> listMandals(UUID districtId) {
        return mandalRepository.findByDistrictIdAndActiveTrueOrderByNameEnAsc(districtId).stream()
                .map(m -> new MandalResponse(m.getId(), m.getDistrict().getId(), m.getCode(), m.getNameEn(), m.getNameTe()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VillageResponse> listVillages(UUID mandalId) {
        return villageRepository.findByMandalIdAndActiveTrueOrderByNameEnAsc(mandalId).stream()
                .map(v -> new VillageResponse(v.getId(), v.getMandal().getId(), v.getCode(), v.getNameEn(), v.getNameTe(), v.getPincode()))
                .toList();
    }

    @Transactional
    public Location createOrUpdate(Location existing, LocationRequest req) {
        if (req == null) {
            return existing;
        }
        Location loc = existing != null ? existing : new Location();
        if (req.districtId() != null) {
            District district = districtRepository.findById(req.districtId())
                    .orElseThrow(() -> new ResourceNotFoundException("DISTRICT_NOT_FOUND", "District not found"));
            loc.setDistrict(district);
        }
        if (req.mandalId() != null) {
            Mandal mandal = mandalRepository.findById(req.mandalId())
                    .orElseThrow(() -> new ResourceNotFoundException("MANDAL_NOT_FOUND", "Mandal not found"));
            loc.setMandal(mandal);
        }
        if (req.villageId() != null) {
            Village village = villageRepository.findById(req.villageId())
                    .orElseThrow(() -> new ResourceNotFoundException("VILLAGE_NOT_FOUND", "Village not found"));
            loc.setVillage(village);
        }
        loc.setAddressLine(req.addressLine());
        loc.setLandmark(req.landmark());
        loc.setPincode(req.pincode());
        loc.setLatitude(req.latitude());
        loc.setLongitude(req.longitude());
        return locationRepository.save(loc);
    }

    public LocationResponse toResponse(Location loc) {
        if (loc == null) {
            return null;
        }
        return new LocationResponse(
                loc.getId(),
                loc.getDistrict() != null ? loc.getDistrict().getId() : null,
                loc.getDistrict() != null ? loc.getDistrict().getNameEn() : null,
                loc.getDistrict() != null ? loc.getDistrict().getNameTe() : null,
                loc.getMandal() != null ? loc.getMandal().getId() : null,
                loc.getMandal() != null ? loc.getMandal().getNameEn() : null,
                loc.getMandal() != null ? loc.getMandal().getNameTe() : null,
                loc.getVillage() != null ? loc.getVillage().getId() : null,
                loc.getVillage() != null ? loc.getVillage().getNameEn() : null,
                loc.getVillage() != null ? loc.getVillage().getNameTe() : null,
                loc.getAddressLine(),
                loc.getLandmark(),
                loc.getPincode(),
                loc.getLatitude(),
                loc.getLongitude()
        );
    }
}

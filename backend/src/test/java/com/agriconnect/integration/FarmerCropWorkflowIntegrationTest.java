
package com.agriconnect.integration;

import com.agriconnect.auth.entity.User;
import com.agriconnect.auth.repository.UserRepository;
import com.agriconnect.auth.service.OtpRateLimiter;
import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.crop.entity.Crop;
import com.agriconnect.crop.repository.CropRepository;
import com.agriconnect.cropactivity.dto.CreateCropActivityRequest;
import com.agriconnect.cultivation.dto.CreateCultivationRequest;
import com.agriconnect.cultivation.dto.CultivationHistoryResponse;
import com.agriconnect.cultivation.dto.CultivationResponse;
import com.agriconnect.cultivation.dto.FarmerDashboardResponse;
import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.service.CultivationService;
import com.agriconnect.cultivation.service.FarmerDashboardService;
import com.agriconnect.farm.dto.CreateFarmRequest;
import com.agriconnect.farm.dto.FarmResponse;
import com.agriconnect.farm.service.FarmService;
import com.agriconnect.farmer.dto.FarmerRegistrationRequest;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.fertilizerhistory.dto.CreateFertilizerApplicationRequest;
import com.agriconnect.fertilizerhistory.entity.QuantityUnit;
import com.agriconnect.field.dto.CreateFieldRequest;
import com.agriconnect.field.dto.FieldResponse;
import com.agriconnect.field.service.FieldService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class FarmerCropWorkflowIntegrationTest {

    private static final String POSTGRES_IMAGE =
            System.getProperty(
                    "test.pg.image",
                    "agriconnect-pg-test:latest"
            );

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(
                    DockerImageName.parse(POSTGRES_IMAGE)
                            .asCompatibleSubstituteFor("postgres")
            )
                    .withDatabaseName("agriconnect_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @MockBean
    private OtpRateLimiter otpRateLimiter;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerService farmerService;

    @Autowired
    private FarmService farmService;

    @Autowired
    private FieldService fieldService;

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private CultivationService cultivationService;

    @Autowired
    private FarmerDashboardService dashboardService;

    @Test
    void fullCropCentricFarmerWorkflow() {

        // 1. Create and persist a verified user.
        User user = new User();
        user.setPhoneNumber("+919000011111");
        user.setPhoneVerified(true);
        user = userRepository.save(user);

        final var farmerUserId = user.getId();

        // 2. Register farmer profile.
        farmerService.registerFarmer(
                user.getId(),
                new FarmerRegistrationRequest(
                        "Ramesh Naidu",
                        "te",
                        12,
                        null
                )
        );

        // 3. Create farm.
        FarmResponse farm = farmService.createFarm(
                user.getId(),
                new CreateFarmRequest(
                        "Farm A",
                        new BigDecimal("5"),
                        AreaUnit.ACRE,
                        "SV-101",
                        null,
                        null,
                        null
                )
        );

        // 4. Create field.
        FieldResponse field = fieldService.createField(
                user.getId(),
                farm.id(),
                new CreateFieldRequest(
                        "Field A1",
                        new BigDecimal("3"),
                        new BigDecimal("3"),
                        AreaUnit.ACRE,
                        null,
                        null,
                        "A1",
                        null
                )
        );

        // 5. Retrieve seeded crops.
        List<Crop> crops =
                cropRepository.findByActiveTrueOrderByNameEnAsc();

        Crop paddy = crops.stream()
                .filter(c -> c.getCode().equals("PADDY"))
                .findFirst()
                .orElseThrow();

        Crop groundnut = crops.stream()
                .filter(c -> c.getCode().equals("GROUNDNUT"))
                .findFirst()
                .orElseThrow();

        // 6. Create Paddy cultivation.
        CultivationResponse paddyCultivation =
                cultivationService.createCultivation(
                        user.getId(),
                        field.id(),
                        new CreateCultivationRequest(
                                paddy.getId(),
                                null,
                                null,
                                2026,
                                null,
                                new BigDecimal("2"),
                                AreaUnit.ACRE,
                                LocalDate.now().minusDays(20),
                                LocalDate.now().plusDays(110),
                                CultivationStatus.ACTIVE,
                                null
                        )
                );

        // 7. Create Groundnut cultivation.
        CultivationResponse groundnutCultivation =
                cultivationService.createCultivation(
                        user.getId(),
                        field.id(),
                        new CreateCultivationRequest(
                                groundnut.getId(),
                                null,
                                null,
                                2026,
                                null,
                                new BigDecimal("1"),
                                AreaUnit.ACRE,
                                LocalDate.now().minusDays(10),
                                LocalDate.now().plusDays(95),
                                CultivationStatus.ACTIVE,
                                null
                        )
                );

        assertNotEquals(
                paddyCultivation.fieldCropId(),
                groundnutCultivation.fieldCropId()
        );

        // 8. Verify field area validation.
        // Adding another 0.5 acres exceeds the 3-acre usable limit.
        assertThrows(
                BadRequestException.class,
                () -> cultivationService.createCultivation(
                        farmerUserId,
                        field.id(),
                        new CreateCultivationRequest(
                                paddy.getId(),
                                null,
                                null,
                                2026,
                                null,
                                new BigDecimal("0.5"),
                                AreaUnit.ACRE,
                                LocalDate.now(),
                                null,
                                CultivationStatus.ACTIVE,
                                null
                        )
                )
        );

        // 9. Record activity for Paddy only.
        cultivationService.recordActivity(
                user.getId(),
                paddyCultivation.fieldCropId(),
                new CreateCropActivityRequest(
                        "IRRIGATION",
                        LocalDate.now(),
                        "Canal irrigation completed",
                        null
                )
        );

        // 10. Record fertilizer application for Paddy only.
        cultivationService.recordFertilizerApplication(
                user.getId(),
                paddyCultivation.fieldCropId(),
                new CreateFertilizerApplicationRequest(
                        "Urea",
                        null,
                        new BigDecimal("25"),
                        QuantityUnit.KG,
                        "BROADCAST",
                        LocalDate.now(),
                        "Recorded manually"
                )
        );

        // 11. Verify Paddy history.
        CultivationHistoryResponse paddyHistory =
                cultivationService.getHistory(
                        user.getId(),
                        paddyCultivation.fieldCropId()
                );

        assertEquals(1, paddyHistory.activities().size());
        assertEquals(1, paddyHistory.fertilizerApplications().size());

        // 12. Verify Groundnut has no fertilizer applications.
        CultivationHistoryResponse groundnutHistory =
                cultivationService.getHistory(
                        user.getId(),
                        groundnutCultivation.fieldCropId()
                );

        assertEquals(
                0,
                groundnutHistory.fertilizerApplications().size()
        );

        // 13. Verify farmer dashboard.
        FarmerDashboardResponse dashboard =
                dashboardService.getDashboard(user.getId());

        assertEquals(1, dashboard.totalFarms());
        assertEquals(1, dashboard.totalFields());
        assertEquals(2, dashboard.activeCropCount());

        assertEquals(
                0,
                new BigDecimal("3.0000")
                        .compareTo(dashboard.totalCultivatedAcres())
        );
    }
}

package az.school.stadium;

import az.school.stadium.dto.request.AdminLoginRequest;
import az.school.stadium.dto.request.BlockStudentRequest;
import az.school.stadium.dto.request.CancelRequestDto;
import az.school.stadium.dto.request.ReservationRequest;
import az.school.stadium.dto.request.StadiumStatusUpdateRequest;
import az.school.stadium.model.StadiumConfig;
import az.school.stadium.model.StadiumStatus;
import az.school.stadium.model.TimeSlot;
import az.school.stadium.repository.BlockedStudentRepository;
import az.school.stadium.repository.ReservationRepository;
import az.school.stadium.repository.StadiumConfigRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SchoolStadiumIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private BlockedStudentRepository blockedStudentRepository;
    @Autowired
    private StadiumConfigRepository stadiumConfigRepository;

    @BeforeEach
    void resetState() {
        reservationRepository.deleteAll();
        blockedStudentRepository.deleteAll();
        StadiumConfig config = stadiumConfigRepository.findById(StadiumConfig.SINGLETON_ID)
                .orElseGet(() -> StadiumConfig.builder().id(StadiumConfig.SINGLETON_ID).build());
        config.setStatus(StadiumStatus.OPEN);
        config.setStatusNote(null);
        config.setUpdatedAt(LocalDateTime.now());
        stadiumConfigRepository.save(config);
    }

    @Test
    void shouldEnforceSchoolDomainOneStudentPerSlotAndOneSlotPerStudent() throws Exception {
        // Gmail.com artıq qəbul olunmur — yalnız @std.beu.edu.az
        reserve(TimeSlot.SLOT_09_10, "Əli", "Məmmədov", "ali@gmail.com", "10B")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email", containsString("std.beu.edu.az")));

        // Uğurlu rezervasiya → təsdiq gözləyir
        reserve(TimeSlot.SLOT_09_10, "Əli", "Məmmədov", "ali@std.beu.edu.az", "10b")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.grade", is("10B")));

        // Eyni saat başqa şagird üçün tutulub
        reserve(TimeSlot.SLOT_09_10, "Vəli", "Əliyev", "veli@std.beu.edu.az", "11A")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("artıq tutulub")));

        // Eyni şagird başqa saat üçün avtomatik rədd edilir
        reserve(TimeSlot.SLOT_10_11, "Əli", "Məmmədov", "ALI@std.beu.edu.az", "10B")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("avtomatik rədd")));

        // Başqa şagird başqa saatı rezerv edə bilər
        reserve(TimeSlot.SLOT_10_11, "Vəli", "Əliyev", "veli@std.beu.edu.az", "11A")
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/stadium/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSlots", is(8)))
                .andExpect(jsonPath("$.availableSlots", is(6)))
                .andExpect(jsonPath("$.pendingSlots", is(2)))
                .andExpect(jsonPath("$.slots", hasSize(8)));
    }

    @Test
    void shouldRequireTeacherApprovalForReservationAndCancellation() throws Exception {
        long id = idOf(reserve(TimeSlot.SLOT_13_14, "Aysel", "Quliyeva", "aysel@std.beu.edu.az", "9A")
                .andExpect(status().isCreated()));
        String token = loginAsAdmin();

        mockMvc.perform(post("/api/admin/reservations/" + id + "/approve").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));

        // Ad/soyad uyğun gəlmirsə ləğv müraciəti qəbul olunmur
        cancel("Başqa", "Ad", "aysel@std.beu.edu.az", "Xəstəyəm")
                .andExpect(status().isConflict());

        cancel("Aysel", "Quliyeva", "aysel@std.beu.edu.az", "Xəstələndiyim üçün gələ bilməyəcəm")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCEL_REQUESTED")));

        // Ləğv təsdiqlənməyənə qədər saat tutulu qalır
        reserve(TimeSlot.SLOT_13_14, "Nurlan", "Həsənov", "nurlan@std.beu.edu.az", "11C")
                .andExpect(status().isConflict());

        // Müəllim ləğvi rədd edir → yenidən APPROVED
        mockMvc.perform(post("/api/admin/reservations/" + id + "/cancel/reject").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));

        cancel("Aysel", "Quliyeva", "aysel@std.beu.edu.az", "Yenə gələ bilmirəm").andExpect(status().isOk());
        mockMvc.perform(post("/api/admin/reservations/" + id + "/cancel/approve").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));

        // Saat boşaldı
        reserve(TimeSlot.SLOT_13_14, "Nurlan", "Həsənov", "nurlan@std.beu.edu.az", "11C")
                .andExpect(status().isCreated());

        // Rədd edilmə
        long nurlanId = reservationRepository.findAll().stream()
                .filter(r -> r.getEmail().equals("nurlan@std.beu.edu.az")).findFirst().orElseThrow().getId();
        mockMvc.perform(post("/api/admin/reservations/" + nurlanId + "/reject").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("REJECTED")));
    }

    @Test
    void shouldBlockStudentAndPreventFutureReservations() throws Exception {
        reserve(TimeSlot.SLOT_15_16, "Rəşad", "Kərimov", "reshad@std.beu.edu.az", "10A")
                .andExpect(status().isCreated());
        String token = loginAsAdmin();

        BlockStudentRequest block = new BlockStudentRequest("reshad@std.beu.edu.az", null, "Qaydaları pozub");
        mockMvc.perform(post("/api/admin/blocked")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(block)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName", is("Rəşad Kərimov")));

        // Aktiv rezervasiyası ləğv olundu və saat boşaldı
        mockMvc.perform(get("/api/stadium/summary")).andExpect(jsonPath("$.availableSlots", is(8)));

        reserve(TimeSlot.SLOT_16_17, "Rəşad", "Kərimov", "reshad@std.beu.edu.az", "10A")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("bloklanıb")));

        mockMvc.perform(get("/api/admin/blocked").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldProtectAdminEndpointsAndManageStatus() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/api/admin/schedule")).andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminLoginRequest("test-admin", "yanlis"))))
                .andExpect(status().isUnauthorized());

        String token = loginAsAdmin();
        mockMvc.perform(get("/api/admin/schedule").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[0].label", is("09:00 - 10:00")))
                .andExpect(jsonPath("$[7].label", is("16:00 - 17:00")));

        mockMvc.perform(put("/api/admin/stadium/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StadiumStatusUpdateRequest(StadiumStatus.MAINTENANCE, "Ot örtüyü"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusLabel", is("Təmirdədir")));

        reserve(TimeSlot.SLOT_09_10, "Əli", "Məmmədov", "ali@std.beu.edu.az", "10B")
                .andExpect(status().isConflict());
    }

    private ResultActions reserve(TimeSlot slot, String first, String last, String email, String grade) throws Exception {
        ReservationRequest req = new ReservationRequest(slot, first, last, email, grade);
        return mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));
    }

    private ResultActions cancel(String first, String last, String email, String reason) throws Exception {
        CancelRequestDto req = new CancelRequestDto(first, last, email, reason);
        return mockMvc.perform(post("/api/reservations/cancel-request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));
    }

    private long idOf(ResultActions actions) throws Exception {
        MvcResult result = actions.andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private String loginAsAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminLoginRequest("test-admin", "test-secret"))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}

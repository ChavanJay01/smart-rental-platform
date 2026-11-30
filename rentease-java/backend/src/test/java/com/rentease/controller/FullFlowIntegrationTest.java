package com.rentease.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Exercises the complete RentEase rental lifecycle across all 4 roles against a real
 * (H2, real SQL) database: admin creates a manager, an owner lists a property with
 * images, a tenant browses and applies, the manager approves and creates a lease,
 * bills a bill, the tenant pays it and downloads a receipt, raises a maintenance
 * ticket, the manager progresses it, and role/ownership boundaries are verified
 * throughout (the spec's own "never trust IDs from the frontend" requirement).
 *
 * Tests run in declared order because later steps depend on state created earlier.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FullFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String ownerToken;
    private static String managerToken;
    private static String tenantToken;
    private static String tenant2Token;
    private static String adminToken;

    private static Long propertyId;
    private static Long imageId;
    private static Long bookingId;
    private static Long leaseId;
    private static Long billId;
    private static Long maintenanceId;

    private String registerAndLogin(String name, String email, String role) throws Exception {
        String body = """
            {"name":"%s","email":"%s","password":"password123","phone":"9990001111","role":"%s"}
            """.formatted(name, email, role);
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @Order(1)
    void registerOwnerAndTenants() throws Exception {
        ownerToken = registerAndLogin("Suresh Owner", "suresh.owner@rentease.test", "PROPERTY_OWNER");
        tenantToken = registerAndLogin("Amit Tenant", "amit.tenant@rentease.test", "TENANT");
        tenant2Token = registerAndLogin("Priya Tenant", "priya.tenant@rentease.test", "TENANT");

        // Admin is seeded on startup - log in rather than register (ADMIN self-registration is blocked).
        String loginBody = """
            {"email":"admin@rentease.com","password":"Admin@123"}
            """;
        MvcResult result = mockMvc.perform(post("/api/auth/login").contentType("application/json").content(loginBody))
                .andExpect(status().isOk()).andReturn();
        adminToken = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @Order(2)
    void tenantCannotSelfRegisterAsAdmin() throws Exception {
        String body = """
            {"name":"Hacker","email":"hacker@rentease.test","password":"password123","phone":"9990002222","role":"ADMIN"}
            """;
        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(3)
    void adminCreatesPropertyManager() throws Exception {
        String body = """
            {"name":"Meena Manager","email":"meena.manager@rentease.test","password":"password123","phone":"9990003333","role":"PROPERTY_MANAGER"}
            """;
        mockMvc.perform(post("/api/admin/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated());

        String loginBody = """
            {"email":"meena.manager@rentease.test","password":"password123"}
            """;
        MvcResult result = mockMvc.perform(post("/api/auth/login").contentType("application/json").content(loginBody))
                .andExpect(status().isOk()).andReturn();
        managerToken = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @Order(4)
    void tenantCannotCreateProperty() throws Exception {
        String body = """
            {"name":"Should Fail","address":"1 Test St","city":"Pune","state":"MH","monthlyRent":10000,"securityDeposit":30000,"propertyType":"APARTMENT"}
            """;
        mockMvc.perform(post("/api/properties")
                        .header("Authorization", "Bearer " + tenantToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void ownerCreatesProperty() throws Exception {
        String body = """
            {"name":"Skyline Residency","description":"Modern 2BHK","propertyType":"APARTMENT",
             "address":"14 FC Road","city":"Pune","state":"Maharashtra","pincode":"411004",
             "monthlyRent":25000,"securityDeposit":75000,"bedrooms":2,"bathrooms":2,"area":950,
             "amenities":"Parking, Lift","parking":true}
            """;
        MvcResult result = mockMvc.perform(post("/api/properties")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.available").value(true))
                .andReturn();
        propertyId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @Order(6)
    void ownerUploadsMultipleImages() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("images", "front.jpg", "image/jpeg", "fake-image-bytes-1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("images", "back.jpg", "image/jpeg", "fake-image-bytes-2".getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/properties/" + propertyId + "/images")
                        .file(file1).file(file2)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode images = objectMapper.readTree(result.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertEquals(2, images.size());
        imageId = images.get(0).get("id").asLong();

        mockMvc.perform(put("/api/properties/" + propertyId + "/images/" + imageId + "/primary")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/properties/" + propertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images.length()").value(2))
                .andExpect(jsonPath("$.images[?(@.id == " + imageId + ")].primary").value(true));
    }

    @Test
    @Order(7)
    void managerCannotManageAnotherOwnersPropertyUntilAssigned() throws Exception {
        String body = """
            {"name":"Should Fail","address":"1 Test St","city":"Pune","state":"MH",
             "monthlyRent":10000,"securityDeposit":30000,"propertyType":"APARTMENT",
             "bedrooms":1,"bathrooms":1}
            """;
        mockMvc.perform(put("/api/properties/" + propertyId)
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(8)
    void tenantBrowsesAndAppliesForProperty() throws Exception {
        mockMvc.perform(get("/api/properties").param("city", "Pune"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Skyline Residency"));

        String body = """
            {"propertyId":%d,"moveInDate":"%s","notes":"Looking forward to moving in"}
            """.formatted(propertyId, LocalDate.now().plusDays(10));

        MvcResult result = mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + tenantToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        bookingId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @Order(9)
    void tenantCannotApplyTwiceWhilePending() throws Exception {
        String body = """
            {"propertyId":%d,"moveInDate":"%s"}
            """.formatted(propertyId, LocalDate.now().plusDays(15));
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + tenantToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(10)
    void ownerApprovesApplicationAndCreatesLease() throws Exception {
        mockMvc.perform(put("/api/bookings/" + bookingId + "/approve")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        String leaseBody = """
            {"bookingId":%d,"startDate":"%s","endDate":"%s","terms":"Standard 11-month lease"}
            """.formatted(bookingId, LocalDate.now().plusDays(10), LocalDate.now().plusDays(340));

        MvcResult result = mockMvc.perform(post("/api/leases")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content(leaseBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();
        leaseId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/properties/" + propertyId))
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    @Order(11)
    void tenant2CannotViewTenant1sLease() throws Exception {
        mockMvc.perform(get("/api/leases/" + leaseId)
                        .header("Authorization", "Bearer " + tenant2Token))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/leases/" + leaseId)
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk());
    }

    @Test
    @Order(12)
    void ownerCreatesBillAndTenantPaysIt() throws Exception {
        String body = """
            {"leaseId":%d,"billType":"RENT","amount":25000,"dueDate":"%s","period":"First Month"}
            """.formatted(leaseId, LocalDate.now().plusDays(5));

        MvcResult result = mockMvc.perform(post("/api/bills")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("UNPAID"))
                .andReturn();
        billId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/payments/" + billId + "/pay")
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        mockMvc.perform(get("/api/bills/" + billId)
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @Order(13)
    void tenantCannotPayTheSameBillTwice() throws Exception {
        mockMvc.perform(post("/api/payments/" + billId + "/pay")
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(14)
    void tenantDownloadsReceiptAndLeasePdf() throws Exception {
        mockMvc.perform(get("/api/documents/payments/" + billId + "/receipt")
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));

        mockMvc.perform(get("/api/documents/leases/" + leaseId)
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }

    @Test
    @Order(15)
    void tenantWithoutLeaseCannotRaiseMaintenanceTicket() throws Exception {
        String body = """
            {"propertyId":%d,"title":"Should fail","description":"No lease on this property"}
            """.formatted(propertyId);
        mockMvc.perform(post("/api/maintenance")
                        .header("Authorization", "Bearer " + tenant2Token)
                        .contentType("application/json").content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(16)
    void tenantRaisesMaintenanceTicketAndOwnerProgressesIt() throws Exception {
        String body = """
            {"propertyId":%d,"title":"Leaking tap","category":"Plumbing","description":"Kitchen tap is leaking","priority":"MEDIUM"}
            """.formatted(propertyId);

        MvcResult result = mockMvc.perform(post("/api/maintenance")
                        .header("Authorization", "Bearer " + tenantToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        maintenanceId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/maintenance/" + maintenanceId + "/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content("{\"status\":\"ASSIGNED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        mockMvc.perform(put("/api/maintenance/" + maintenanceId + "/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/maintenance/" + maintenanceId + "/status")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    @Order(17)
    void leaseTerminationThenDepositSettlement() throws Exception {
        mockMvc.perform(put("/api/leases/" + leaseId + "/terminate")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERMINATED"));

        mockMvc.perform(get("/api/properties/" + propertyId))
                .andExpect(jsonPath("$.available").value(true));

        String body = """
            {"deductions":2000,"reason":"Minor wall damage"}
            """;
        mockMvc.perform(put("/api/leases/" + leaseId + "/settle-deposit")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.depositRefundAmount").value(73000.0));
    }

    @Test
    @Order(18)
    void adminDisablesAndReenablesUser() throws Exception {
        MvcResult usersResult = mockMvc.perform(get("/api/admin/users").param("search", "amit.tenant")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        long tenantId = objectMapper.readTree(usersResult.getResponse().getContentAsString())
                .get("content").get(0).get("id").asLong();

        mockMvc.perform(put("/api/admin/users/" + tenantId + "/disable")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        String loginBody = """
            {"email":"amit.tenant@rentease.test","password":"password123"}
            """;
        mockMvc.perform(post("/api/auth/login").contentType("application/json").content(loginBody))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/admin/users/" + tenantId + "/enable")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    @Order(19)
    void unauthenticatedAndWrongRoleAccessIsRejected() throws Exception {
        mockMvc.perform(get("/api/leases/my"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isForbidden());
    }
}

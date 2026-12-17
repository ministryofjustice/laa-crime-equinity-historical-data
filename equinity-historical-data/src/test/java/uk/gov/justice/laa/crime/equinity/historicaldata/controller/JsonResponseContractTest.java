package uk.gov.justice.laa.crime.equinity.historicaldata.controller;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import uk.gov.justice.laa.crime.equinity.historicaldata.config.security.ApiClientAuthExtractor;
import uk.gov.justice.laa.crime.equinity.historicaldata.config.security.ApiClientAuthFilter;
import uk.gov.justice.laa.crime.equinity.historicaldata.config.security.SecurityConfiguration;
import uk.gov.justice.laa.crime.equinity.historicaldata.controller.report.Crm4PeriodicalReportController;
import uk.gov.justice.laa.crime.equinity.historicaldata.exception.EquinityExceptionResponseHandler;
import uk.gov.justice.laa.crime.equinity.historicaldata.exception.ResourceNotFoundException;
import uk.gov.justice.laa.crime.equinity.historicaldata.mapper.*;
import uk.gov.justice.laa.crime.equinity.historicaldata.model.crm4.Crm4Model;
import uk.gov.justice.laa.crime.equinity.historicaldata.model.crm5.Crm5Model;
import uk.gov.justice.laa.crime.equinity.historicaldata.model.crm7.Crm7Model;
import uk.gov.justice.laa.crime.equinity.historicaldata.model.crm14.Crm14Model;
import uk.gov.justice.laa.crime.equinity.historicaldata.service.*;
import uk.gov.justice.laa.crime.equinity.historicaldata.service.report.Crm4PeriodicalReportService;
import uk.gov.justice.laa.crime.equinity.historicaldata.util.AppUtil;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(properties = {
        "spring.config.location=file:src/main/resources/application.yaml",
        "spring.profiles.active=json-contract",
        "HOST_ENV=json-contract",
        "DB_ENDPOINT=unused.invalid", "DB_NAME=unused", "DB_USER=unused", "DB_PASSWORD=unused",
        "DB_DEBUG=false", "EQ_OAUTH_CLIENT_ID=synthetic-client", "EQ_OAUTH_CLIENT_SECRET=synthetic-secret",
        "SENTRY_DSN=", "sentry.enabled=false"
})
@ContextConfiguration(classes = {
        Crm4Controller.class, Crm5Controller.class, Crm7Controller.class, Crm14Controller.class,
        CrmFormSearchController.class, Crm4PeriodicalReportController.class,
        SecurityConfiguration.class, ApiClientAuthFilter.class, ApiClientAuthExtractor.class,
        EquinityExceptionResponseHandler.class
})
class JsonResponseContractTest {
    private static final String API = "/api/internal/v1/equinity";
    private static TimeZone originalTimeZone;

    private MockMvc mvc;
    @Autowired private org.springframework.web.context.WebApplicationContext context;
    @Autowired private ConfigurableEnvironment environment;
    @Autowired private RequestMappingHandlerAdapter handlerAdapter;
    @Autowired private org.springframework.security.web.FilterChainProxy securityFilterChain;
    @Autowired private ApiClientAuthExtractor authExtractor;
    @MockitoBean private CrmFileService files;
    @MockitoBean private CrmFurtherInformationService furtherInformation;
    @MockitoBean private Crm14AttachmentService attachments;
    @MockitoBean private Crm14PSEMessageService messages;
    @MockitoBean private CrmFormSearchService search;
    @MockitoBean private Crm4PeriodicalReportService reports;
    @MockitoBean private AppUtil appUtil;
    @MockitoBean private Crm4Mapper crm4Mapper;
    @MockitoBean private Crm5Mapper crm5Mapper;
    @MockitoBean private Crm7Mapper crm7Mapper;
    @MockitoBean private Crm14Mapper crm14Mapper;

    @BeforeAll
    static void useFixedTimeZone() {
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void restoreTimeZone() {
        TimeZone.setDefault(originalTimeZone);
    }

    @BeforeEach
    void syntheticCollaborators() {
        // The API filter is already inside this chain; do not register its component bean a second time.
        mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
                .addFilters(securityFilterChain).build();
        when(files.getCrmFormData(any())).thenAnswer(invocation -> {
            var criteria = invocation.getArgument(0,
                    uk.gov.justice.laa.crime.equinity.historicaldata.repository.criteria.input.CrmFormDetailsCriteriaDTO.class);
            return switch (criteria.type()) {
                case 1 -> mock(Crm4Model.class, RETURNS_DEEP_STUBS);
                case 4 -> mock(Crm5Model.class, RETURNS_DEEP_STUBS);
                case 5 -> mock(Crm7Model.class, RETURNS_DEEP_STUBS);
                case 6 -> mock(Crm14Model.class, RETURNS_DEEP_STUBS);
                default -> throw new AssertionError("Unexpected synthetic CRM type");
            };
        });
        when(attachments.getAttachments(123456L)).thenReturn(List.of());
        when(messages.getMessages(123456L)).thenReturn(List.of());
    }

    @Test
    void loadsProductionJacksonConfigurationAndMvcConverters() {
        assertThat(securityFilterChain.getFilters(API + "/crm4/123456"))
                .anyMatch(ApiClientAuthFilter.class::isInstance);
        org.springframework.mock.web.MockHttpServletRequest request = new org.springframework.mock.web.MockHttpServletRequest();
        request.addHeader("EQ-API-CLIENT-ID", "synthetic-client");
        request.addHeader("EQ-API-SECRET", "synthetic-secret");
        assertThat(authExtractor.extract(request)).isPresent();
        assertThat(environment.getPropertySources().stream()
                .filter(source -> source.getName().contains("src/main/resources/application.yaml"))
                .anyMatch(source -> "NON_NULL".equals(source.getProperty("spring.jackson.default-property-inclusion"))))
                .isTrue();
        assertThat(environment.getProperty("spring.jackson.default-property-inclusion")).isEqualTo("NON_NULL");
        assertThat(environment.getProperty("spring.jackson.use-jackson2-defaults")).isEqualTo("true");
        assertThat(handlerAdapter.getMessageConverters().stream()
                .filter(converter -> converter.canWrite(
                        uk.gov.justice.laa.crime.equinity.historicaldata.generated.dto.Crm4FormDTO.class,
                        MediaType.APPLICATION_JSON))
                .findFirst().orElseThrow().getClass().getName()).contains("Jackson");
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 7, 14})
    void populatedCrmResponsesMatchJackson2(int crm) throws Exception {
        stubDto(crm, true);
        assertContract("crm" + crm + "-populated", mvc.perform(authenticated("/crm" + crm + "/123456"))
                .andReturn().getResponse());
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 7, 14})
    void sparseCrmResponsesMatchJackson2(int crm) throws Exception {
        stubDto(crm, false);
        assertContract("crm" + crm + "-sparse", mvc.perform(authenticated("/crm" + crm + "/123456"))
                .andReturn().getResponse());
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 7, 14})
    void missingAuthenticationIsRejectedBeforeServices(int crm) throws Exception {
        assertContract("crm" + crm + "-missing-auth", mvc.perform(get(API + "/crm" + crm + "/123456")
                .accept(MediaType.APPLICATION_JSON)).andReturn().getResponse());
        verifyNoInteractions(files, crm4Mapper, crm5Mapper, crm7Mapper, crm14Mapper);
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 7, 14})
    void invalidAuthenticationIsRejectedBeforeServices(int crm) throws Exception {
        assertContract("crm" + crm + "-invalid-auth", mvc.perform(get(API + "/crm" + crm + "/123456")
                .header("EQ-API-CLIENT-ID", "invalid").header("EQ-API-SECRET", "invalid")
                .accept(MediaType.APPLICATION_JSON)).andReturn().getResponse());
        verifyNoInteractions(files, crm4Mapper, crm5Mapper, crm7Mapper, crm14Mapper);
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 7, 14})
    void deniedProfileRetainsUnauthorizedResponse(int crm) throws Exception {
        assertContract("crm" + crm + "-denied-profile", mvc.perform(authenticated("/crm" + crm + "/123456")
                .header("profileAcceptedTypes", "999")).andReturn().getResponse());
        verifyNoInteractions(files);
    }

    @Test
    void missingRecordRetainsNotFoundResponse() throws Exception {
        doThrow(new ResourceNotFoundException("Synthetic record not found")).when(files).getCrmFormData(any());
        assertContract("missing-record", mvc.perform(authenticated("/crm4/123456")).andReturn().getResponse());
    }

    @Test
    void invalidPathRetainsBadRequestResponse() throws Exception {
        assertContract("invalid-path", mvc.perform(authenticated("/crm4/not-a-number")).andReturn().getResponse());
        verifyNoInteractions(files);
    }

    @Test
    void parserFailureRetainsServerErrorResponse() throws Exception {
        doThrow(new JSONException("Synthetic parser failure")).when(files).getCrmFormData(any());
        assertContract("parser-error", mvc.perform(authenticated("/crm4/123456")).andReturn().getResponse());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void searchResponsesMatchJackson2(boolean populated) throws Exception {
        when(search.searchAllByCriteria(any())).thenReturn(JsonContractFixtures.search(populated));
        assertContract("search-" + (populated ? "populated" : "empty"),
                mvc.perform(authenticated("/search/").param("usn", "123456")).andReturn().getResponse());
    }

    @Test
    void reportRetainsNonJsonResponse() throws Exception {
        when(reports.getReport(eq("2020-01-01"), eq("2020-01-02"))).thenReturn("column,value\nsynthetic,12.5\n");
        assertContract("report-csv", mvc.perform(authenticated("/report/crm4/2020-01-01/2020-01-02")
                .accept(MediaType.APPLICATION_OCTET_STREAM)).andReturn().getResponse());
    }

    private MockHttpServletRequestBuilder authenticated(String path) {
        return get(API + path).accept(MediaType.APPLICATION_JSON)
                .header("EQ-API-CLIENT-ID", "synthetic-client")
                .header("EQ-API-SECRET", "synthetic-secret");
    }

    private void stubDto(int crm, boolean populated) {
        switch (crm) {
            case 4 -> when(crm4Mapper.getDTOFromModel(any(Crm4Model.class))).thenReturn(JsonContractFixtures.crm4(populated));
            case 5 -> when(crm5Mapper.getDTOFromModel(any(Crm5Model.class))).thenReturn(JsonContractFixtures.crm5(populated));
            case 7 -> when(crm7Mapper.getDTOFromModel(any(Crm7Model.class))).thenReturn(JsonContractFixtures.crm7(populated));
            case 14 -> when(crm14Mapper.getDTOFromModel(any(Crm14Model.class))).thenReturn(JsonContractFixtures.crm14(populated));
            default -> throw new AssertionError("Unexpected CRM route");
        }
    }

    private void assertContract(String name, MockHttpServletResponse response) throws Exception {
        int status = name.endsWith("-auth") || name.endsWith("-profile") ? 401 : switch (name) {
            case "missing-record" -> 404;
            case "invalid-path" -> 400;
            case "parser-error" -> 500;
            default -> 200;
        };
        assertThat(response.getStatus()).as(name + " HTTP contract").isEqualTo(status);
        try (var input = Objects.requireNonNull(getClass().getResourceAsStream("/contracts/jackson2/responses.json"),
                "Missing reviewed Jackson 2 baseline")) {
            JSONObject expected = new JSONObject(new String(input.readAllBytes(), StandardCharsets.UTF_8)).getJSONObject(name);
            assertThat(response.getStatus()).as(name + " status").isEqualTo(expected.getInt("status"));
            assertThat(response.getContentType()).as(name + " content type")
                    .isEqualTo(expected.isNull("contentType") ? null : expected.getString("contentType"));
            String challenge = expected.isNull("challenge") ? null : expected.getString("challenge");
            if (challenge != null) {
                // Approved Spring Security 7 change: advertise UTF-8 without changing the realm or status.
                assertThat(challenge).isEqualTo("Basic realm=\"Realm\"");
                challenge += ", charset=\"UTF-8\"";
            }
            assertThat(response.getHeader("WWW-Authenticate")).as(name + " authentication challenge")
                    .isEqualTo(challenge);
            String actual = response.getContentAsString(StandardCharsets.UTF_8);
            if (expected.getBoolean("json")) {
                assertThat(new JSONObject(actual).similar(expected.getJSONObject("body")))
                        .as("%s complete JSON structure; actual: %s", name, actual).isTrue();
            } else {
                assertThat(actual).as(name + " response body").isEqualTo(expected.getString("body"));
            }
        }
    }
}

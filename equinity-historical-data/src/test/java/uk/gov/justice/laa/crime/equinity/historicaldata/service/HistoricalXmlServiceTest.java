package uk.gov.justice.laa.crime.equinity.historicaldata.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import uk.gov.justice.laa.crime.equinity.historicaldata.model.CrmFormModelInterface;
import uk.gov.justice.laa.crime.equinity.historicaldata.model.data.CrmFormDetailsModel;
import uk.gov.justice.laa.crime.equinity.historicaldata.repository.CrmFormDetailsRepository;
import uk.gov.justice.laa.crime.equinity.historicaldata.repository.criteria.CrmFormDetailsCriteria;
import uk.gov.justice.laa.crime.equinity.historicaldata.repository.criteria.input.CrmFormDetailsCriteriaDTO;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HistoricalXmlServiceTest {
    private String readValue(byte[] bytes) {
        CrmFormDetailsRepository repository = mock(CrmFormDetailsRepository.class);
        CrmFormDetailsModel record = new CrmFormDetailsModel();
        record.setCrmFile(bytes);
        when(repository.findOne(org.mockito.ArgumentMatchers.<Specification<CrmFormModelInterface>>any()))
                .thenAnswer(invocation -> Optional.of(record));
        CrmFileService service = new CrmFileService(repository, null, new CrmFormDetailsCriteria(), null);
        CrmFormDetailsCriteriaDTO criteria = new CrmFormDetailsCriteriaDTO(1L, CrmFileService.CRM_TYPE_14, "6");
        return service.getCrmFileJson(criteria).getString("value");
    }

    @Test
    void preservesRawControlCharacterFromStoredBytes() {
        byte[] bytes = "<fd:formdata><value>a\u0019b</value></fd:formdata>".getBytes(StandardCharsets.ISO_8859_1);
        assertThat(readValue(bytes)).isEqualTo("a\u0019b");
    }

    @Test
    void removesRawNulFromStoredBytes() {
        byte[] bytes = "<fd:formdata><value>a\u0000b</value></fd:formdata>".getBytes(StandardCharsets.ISO_8859_1);
        assertThat(readValue(bytes)).isEqualTo("ab");
    }

    @Test
    void decodesStoredBytesAsIso88591() {
        byte[] bytes = "<fd:formdata><value>caf\u00e9</value></fd:formdata>".getBytes(StandardCharsets.ISO_8859_1);
        assertThat(readValue(bytes)).isEqualTo("caf\u00e9");
    }
}

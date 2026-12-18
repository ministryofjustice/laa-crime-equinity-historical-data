package uk.gov.justice.laa.crime.equinity.historicaldata.controller;

import uk.gov.justice.laa.crime.equinity.historicaldata.generated.dto.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;

final class JsonContractFixtures {
    private JsonContractFixtures() {
    }

    static Crm4FormDTO crm4(boolean populated) {
        Crm4DetailsDTO details = new Crm4DetailsDTO();
        details.setGreaterValue(false);
        details.setAdditionalInfo("");
        details.setFurtherInformation(populated ? List.of(information()) : List.of());
        details.setStandardProperties(properties());
        if (populated) {
            Crm4CaseDetailsDTO caseDetails = new Crm4CaseDetailsDTO();
            Crm4FirmDTO firm = new Crm4FirmDTO();
            firm.setUrn("SYNTHETIC");
            caseDetails.setFirm(firm);
            details.setCaseDetails(caseDetails);
        }
        Crm4FormDTO result = new Crm4FormDTO();
        result.setFormDetails(details);
        result.setEvidenceFiles(evidence(populated));
        return result;
    }

    static Crm5FormDTO crm5(boolean populated) {
        CRM5DetailsDTO details = new CRM5DetailsDTO();
        details.setUsn(123456);
        details.setUrgent("");
        details.setStandardProperties(properties());
        details.setFurtherInformation(populated ? List.of(information()) : List.of());
        if (populated) {
            Crm5CapitalDTO capital = new Crm5CapitalDTO();
            capital.setClientSavings(12.5f);
            capital.setPartnerSavings(0f);
            details.setCapitalDetails(capital);
            Crm5IncomeDTO income = new Crm5IncomeDTO();
            income.setHasIncomeSupport(false);
            details.setIncomeDetails(income);
        }
        Crm5FormDTO result = new Crm5FormDTO();
        result.setFormDetails(details);
        result.setEvidenceFiles(evidence(populated));
        return result;
    }

    static Crm7FormDTO crm7(boolean populated) {
        Crm7DetailsDTO details = new Crm7DetailsDTO();
        details.setUsn(123456);
        details.setCoversheet(false);
        details.setStandardProperties(properties());
        details.setFurtherInformation(populated ? List.of(information()) : List.of());
        if (populated) {
            Crm7SummaryOfClaimDTO summary = new Crm7SummaryOfClaimDTO();
            summary.setClientFirstName("Synthetic \"name\"\n\u0019");
            summary.setClientSurname("");
            summary.setClientDateOfBirth("2000-02-29");
            summary.setMaatNumber(0);
            details.setSummary(summary);
            Crm7CaseDetailsDTO caseDetails = new Crm7CaseDetailsDTO();
            caseDetails.setWastedCosts(12.5f);
            details.setCaseDetails(caseDetails);
        }
        Crm7FormDTO result = new Crm7FormDTO();
        result.setFormDetails(details);
        result.setEvidenceFiles(evidence(populated));
        return result;
    }

    static Crm14FormDTO crm14(boolean populated) {
        Crm14DetailsDTO details = new Crm14DetailsDTO();
        details.setPrivacyAgree(false);
        details.setHasCrm15(true);
        details.setSubmit("");
        details.setIncome(new Crm14IncomeDTO());
        Crm14AllEvidenceDTO attachments = new Crm14AllEvidenceDTO();
        attachments.setNewAttachments(List.of());
        attachments.setProcessedAttachments(List.of());
        attachments.setPseMessages(List.of());
        details.setEvidencePart2(attachments);
        if (populated) {
            Crm14IncomeDTO income = new Crm14IncomeDTO();
            income.setHomeless(true);
            income.setNoMoneySleepingAtFriend(false);
            details.setIncome(income);
            Crm14DeclarationsDTO declarations = new Crm14DeclarationsDTO();
            declarations.setIsApplicantConfirmed(false);
            declarations.setIsPartnerConfirmed(true);
            details.setDeclarations(declarations);
            Crm14EvidenceDTO attachment = new Crm14EvidenceDTO();
            attachment.setKey("synthetic-key");
            attachment.setFileName("synthetic.txt");
            attachment.setFileSizeBytes(12.5f);
            attachment.setProviderFirmId(0);
            attachments.setProcessedAttachments(List.of(attachment));
            Crm14PseMessageDTO message = new Crm14PseMessageDTO();
            message.setPseUsn(123456);
            message.setDtSubmitted(Date.from(Instant.parse("2020-02-29T12:34:56Z")));
            message.setMessage("Synthetic PSE message");
            attachments.setPseMessages(List.of(message));
            Crm4MessageHistoryDTO history = new Crm4MessageHistoryDTO();
            history.setDate("2020-02-29");
            history.setMessage("Synthetic message");
            history.setSenderUniqueName("synthetic-sender");
            Crm14OfficialUseDTO office = new Crm14OfficialUseDTO();
            office.setMessageHistory(List.of(history));
            office.setFundingDecisionUpdatesCount(0);
            details.setOfficeUseOnly(office);
        }
        Crm14FormDTO result = new Crm14FormDTO();
        result.setFormDetails(details);
        result.setEvidenceFiles(evidence(populated));
        return result;
    }

    static SearchResultDTO search(boolean populated) {
        SearchResultDTO result = new SearchResultDTO();
        SearchPagingDTO paging = new SearchPagingDTO();
        paging.setNumber(0);
        paging.setSize(10);
        paging.setTotal(populated ? 1 : 0);
        paging.setItemsPage(populated ? 1 : 0);
        paging.setItemsTotal(BigDecimal.valueOf(populated ? 1 : 0));
        paging.setSort("");
        result.setPaging(paging);
        result.setResults(List.of());
        if (populated) {
            SearchCrmFormDTO form = new SearchCrmFormDTO();
            form.setUsn(BigDecimal.valueOf(123456));
            form.setType("CRM4");
            form.setClientName("Synthetic client");
            form.setOriginatedDate("2020-02-29");
            form.setProviderName("");
            result.setResults(List.of(form));
        }
        return result;
    }

    private static CrmStandardPropertiesDTO properties() {
        CrmStandardPropertiesDTO result = new CrmStandardPropertiesDTO();
        result.setUsn(123456);
        result.setDateReceived(Date.from(Instant.parse("2020-02-29T12:34:56Z")));
        result.setLanguage("");
        return result;
    }

    private static CrmFurtherInformationDTO information() {
        CrmFurtherInformationDTO result = new CrmFurtherInformationDTO();
        result.setName("Synthetic attachment");
        result.setDateReceived(Date.from(Instant.parse("2020-02-29T00:00:00Z")));
        result.setDescription("");
        return result;
    }

    private static CrmEvidenceFilesDTO evidence(boolean populated) {
        CrmEvidenceFilesDTO result = new CrmEvidenceFilesDTO();
        result.setFiles(List.of());
        if (populated) {
            CrmEvidenceFileDTO first = new CrmEvidenceFileDTO();
            first.setKey("synthetic-first");
            first.setName("Synthetic first");
            first.setIsProcessed(false);
            CrmEvidenceFileDTO second = new CrmEvidenceFileDTO();
            second.setKey("synthetic-second");
            second.setName("");
            second.setIsProcessed(true);
            result.setFiles(List.of(first, second));
        }
        return result;
    }
}

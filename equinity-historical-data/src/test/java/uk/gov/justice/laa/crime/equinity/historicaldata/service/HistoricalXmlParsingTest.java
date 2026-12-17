package uk.gov.justice.laa.crime.equinity.historicaldata.service;

import org.json.JSONException;
import org.json.XML;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HistoricalXmlParsingTest {
    @Test
    void preservesValidWhitespaceCharacterReferences() {
        assertThat(XML.toJSONObject("<value>a&#x9;b&#xa;c&#xd;d</value>").getString("value"))
                .isEqualTo("a\tb\nc\rd");
    }

    @Test
    void rejectsInvalidUnicodeCharacterReferences() {
        assertThatThrownBy(() -> XML.toJSONObject("<value>&#x110000;</value>"))
                .isInstanceOf(JSONException.class);
        assertThatThrownBy(() -> XML.toJSONObject("<value>&#x19;</value>"))
                .isInstanceOf(JSONException.class);
    }

    @Test
    void preservesRawControlCharacterInText() {
        assertThat(XML.toJSONObject("<value>a\u0019b</value>").getString("value"))
                .isEqualTo("a\u0019b");
    }

    @ParameterizedTest
    @ValueSource(strings = {"&#x19;", "&#25;", "&#xZZ;", "&#;", "&#x;", "&#-1;",
            "&#x110000;", "&#1114112;"})
    void rejectsSpecificInvalidNumericReferences(String reference) {
        assertThatThrownBy(() -> XML.toJSONObject("<value>" + reference + "</value>"))
                .isInstanceOf(JSONException.class);
    }
}

package uk.gov.justice.laa.crime.equinity.historicaldata.service;

import org.json.JSONException;
import org.json.XML;
import org.junit.jupiter.api.Test;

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
}

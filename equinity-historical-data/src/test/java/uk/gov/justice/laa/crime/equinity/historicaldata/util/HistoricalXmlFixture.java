package uk.gov.justice.laa.crime.equinity.historicaldata.util;

import org.json.JSONObject;
import org.json.XML;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public final class HistoricalXmlFixture {
    private HistoricalXmlFixture() {
    }

    public static byte[] toBytes(String fileName, JSONObject fixture) {
        String xml = XML.toString(fixture);
        if (Path.of(fileName).getFileName().toString().equals("Crm14MockFile_5001669.txt")) {
            String originalValue = fixture.getJSONObject("fd:formdata").getJSONObject("fielddata")
                    .getString("Court_originating_display");
            assertThat(originalValue.chars().filter(c -> c == 0x19).count()).isEqualTo(1);
            assertThat(xml.split("&#x19;", -1)).hasSize(2);
            xml = xml.replace("&#x19;", "\u0019");
        }
        return xml.getBytes(StandardCharsets.UTF_8);
    }
}

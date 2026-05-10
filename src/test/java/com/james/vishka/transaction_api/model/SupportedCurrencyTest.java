package com.james.vishka.transaction_api.model;

import com.james.vishka.transaction_api.exception.InvalidCurrencyException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SupportedCurrencyTest {

    // ── fromTreasuryValue — happy path ────────────────────────────────────────

    @Test
    void fromTreasuryValue_exactMatch_returnsEnum() {
        assertThat(SupportedCurrency.fromTreasuryValue("Canada-Dollar"))
                .isEqualTo(SupportedCurrency.CANADA_DOLLAR);
    }

    @Test
    void fromTreasuryValue_lowercaseInput_returnsEnum() {
        assertThat(SupportedCurrency.fromTreasuryValue("canada-dollar"))
                .isEqualTo(SupportedCurrency.CANADA_DOLLAR);
    }

    @Test
    void fromTreasuryValue_uppercaseInput_returnsEnum() {
        assertThat(SupportedCurrency.fromTreasuryValue("CANADA-DOLLAR"))
                .isEqualTo(SupportedCurrency.CANADA_DOLLAR);
    }

    @Test
    void fromTreasuryValue_mixedCaseInput_returnsEnum() {
        assertThat(SupportedCurrency.fromTreasuryValue("cAnAdA-dOlLaR"))
                .isEqualTo(SupportedCurrency.CANADA_DOLLAR);
    }

    @Test
    void fromTreasuryValue_currencyWithSpaces_returnsEnum() {
        assertThat(SupportedCurrency.fromTreasuryValue("Euro Zone-Euro"))
                .isEqualTo(SupportedCurrency.EURO_ZONE_EURO);
    }

    // ── fromTreasuryValue — error cases ──────────────────────────────────────

    @Test
    void fromTreasuryValue_unsupportedValue_throwsInvalidCurrencyException() {
        assertThatThrownBy(() -> SupportedCurrency.fromTreasuryValue("Fake-Currency"))
                .isInstanceOf(InvalidCurrencyException.class);
    }

    @Test
    void fromTreasuryValue_unsupportedValue_errorMessageContainsSuppliedValue() {
        assertThatThrownBy(() -> SupportedCurrency.fromTreasuryValue("Fake-Currency"))
                .hasMessageContaining("Fake-Currency");
    }

    @Test
    void fromTreasuryValue_nullInput_throwsInvalidCurrencyException() {
        assertThatThrownBy(() -> SupportedCurrency.fromTreasuryValue(null))
                .isInstanceOf(InvalidCurrencyException.class);
    }

    @Test
    void fromTreasuryValue_blankInput_throwsInvalidCurrencyException() {
        assertThatThrownBy(() -> SupportedCurrency.fromTreasuryValue("   "))
                .isInstanceOf(InvalidCurrencyException.class);
    }

    @Test
    void fromTreasuryValue_emptyString_throwsInvalidCurrencyException() {
        assertThatThrownBy(() -> SupportedCurrency.fromTreasuryValue(""))
                .isInstanceOf(InvalidCurrencyException.class);
    }

    // ── getTreasuryValue ──────────────────────────────────────────────────────

    @Test
    void getTreasuryValue_returnsExpectedString() {
        assertThat(SupportedCurrency.JAPAN_YEN.getTreasuryValue()).isEqualTo("Japan-Yen");
    }
}

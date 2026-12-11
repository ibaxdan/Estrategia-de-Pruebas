package com.example.arqpruebaslab.commission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private CommissionAuditPort auditPort;

    @InjectMocks
    private CommissionService commissionService;

    @ParameterizedTest(name = "amount={0} -> commission={1}")
    @CsvSource({
        "0.00, 0.00",
        "100.00, 2.00",
        "100.01, 5.00",
        "1000.00, 50.00",
        "1000.01, 80.00"
    })
    void shouldCalculateCommissionAtTierBoundaries(String amountStr, String expectedStr) {
        BigDecimal amount = new BigDecimal(amountStr);
        BigDecimal expected = new BigDecimal(expectedStr);

        BigDecimal result = commissionService.calculateCommission(amount);

        assertThat(result).isEqualByComparingTo(expected);
        assertThat(result.scale()).isEqualTo(2);
        verify(auditPort).recordCommission(amount, expected);
        verifyNoMoreInteractions(auditPort);
    }

    @ParameterizedTest(name = "rounding HALF_UP: amount={0} -> commission={1}")
    @CsvSource({
        "10.25, 0.21",
        "10.75, 0.22",
        "100.10, 5.01",
        "100.30, 5.02",
        "1000.0625, 80.01"
    })
    void shouldRoundHalfUpToTwoDecimals(String amountStr, String expectedStr) {
        BigDecimal amount = new BigDecimal(amountStr);
        BigDecimal expected = new BigDecimal(expectedStr);

        BigDecimal result = commissionService.calculateCommission(amount);

        assertThat(result).isEqualByComparingTo(expected);
        assertThat(result.scale()).isEqualTo(2);
        verify(auditPort).recordCommission(amount, expected);
        verifyNoMoreInteractions(auditPort);
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> commissionService.calculateCommission(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null or negative");

        verifyNoInteractions(auditPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-100.00"})
    void shouldRejectNegativeAmount(String amountStr) {
        BigDecimal amount = new BigDecimal(amountStr);

        assertThatThrownBy(() -> commissionService.calculateCommission(amount))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null or negative");

        verifyNoInteractions(auditPort);
    }
}

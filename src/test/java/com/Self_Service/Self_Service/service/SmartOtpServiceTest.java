package com.Self_Service.Self_Service.service;

import dev.samstevens.totp.code.*;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SmartOtpServiceTest {

    private SmartOtpService smartOtpService;

    @BeforeEach
    void setUp() {
        smartOtpService = new SmartOtpService();
    }

    // ─── generateSecretKey ───────────────────────────────────────────────────────

    @Test
    @DisplayName("generateSecretKey: phải trả về chuỗi không rỗng")
    void generateSecretKey_shouldReturnNonBlankString() {
        String key = smartOtpService.generateSecretKey();
        assertThat(key).isNotBlank();
    }

    @Test
    @DisplayName("generateSecretKey: mỗi lần gọi phải trả về giá trị khác nhau")
    void generateSecretKey_shouldReturnUniqueKeyEachCall() {
        String key1 = smartOtpService.generateSecretKey();
        String key2 = smartOtpService.generateSecretKey();
        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    @DisplayName("generateSecretKey: độ dài key phải hợp lệ (>= 16 ký tự base32)")
    void generateSecretKey_shouldHaveMinimumLength() {
        String key = smartOtpService.generateSecretKey();
        assertThat(key.length()).isGreaterThanOrEqualTo(16);
    }

    // ─── verifyOtp ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("verifyOtp: mã OTP hợp lệ (tạo ngay từ secret) phải được xác nhận thành công")
    void verifyOtp_withValidCode_shouldReturnTrue() throws Exception {
        // Tạo secret key
        String secretKey = smartOtpService.generateSecretKey();

        // Tạo OTP code từ đúng secret key và thời gian hiện tại
        TimeProvider timeProvider = new SystemTimeProvider();
        DefaultCodeGenerator codeGenerator = new DefaultCodeGenerator(HashingAlgorithm.SHA1, 6);
        String validCode = codeGenerator.generate(secretKey, Math.floorDiv(timeProvider.getTime(), 30));

        boolean result = smartOtpService.verifyOtp(secretKey, validCode);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("verifyOtp: mã OTP sai phải trả về false")
    void verifyOtp_withInvalidCode_shouldReturnFalse() {
        String secretKey = smartOtpService.generateSecretKey();
        String wrongCode = "000000"; // mã sai

        boolean result = smartOtpService.verifyOtp(secretKey, wrongCode);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("verifyOtp: dùng sai secret key phải trả về false")
    void verifyOtp_withWrongSecretKey_shouldReturnFalse() throws Exception {
        String correctSecretKey = smartOtpService.generateSecretKey();
        String wrongSecretKey   = smartOtpService.generateSecretKey();

        // Tạo OTP từ đúng secret key
        TimeProvider timeProvider = new SystemTimeProvider();
        DefaultCodeGenerator codeGenerator = new DefaultCodeGenerator(HashingAlgorithm.SHA1, 6);
        String validCode = codeGenerator.generate(correctSecretKey, Math.floorDiv(timeProvider.getTime(), 30));

        // Xác minh với key sai
        boolean result = smartOtpService.verifyOtp(wrongSecretKey, validCode);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("verifyOtp: chuỗi OTP rỗng phải trả về false")
    void verifyOtp_withEmptyCode_shouldReturnFalse() {
        String secretKey = smartOtpService.generateSecretKey();

        boolean result = smartOtpService.verifyOtp(secretKey, "");

        assertThat(result).isFalse();
    }
}

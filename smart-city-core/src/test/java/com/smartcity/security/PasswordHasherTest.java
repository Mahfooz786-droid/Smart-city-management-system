package com.smartcity.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordHasherTest {

    @Test
    void hashAndVerifyRoundTrip() {
        String hash = PasswordHasher.hash("mySecret123");
        assertThat(hash).startsWith("$2a$12$");
        assertThat(PasswordHasher.verify("mySecret123", hash)).isTrue();
    }

    @Test
    void verifyRejectsWrongPassword() {
        String hash = PasswordHasher.hash("correct-horse");
        assertThat(PasswordHasher.verify("wrong-horse", hash)).isFalse();
    }

    @Test
    void hashesUseRandomPerCallSalt() {
        String h1 = PasswordHasher.hash("samePassword");
        String h2 = PasswordHasher.hash("samePassword");
        assertThat(h1).isNotEqualTo(h2);
    }

    @Test
    void rejectsEmptyOrNullPasswordOnHash() {
        assertThatThrownBy(() -> PasswordHasher.hash(""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PasswordHasher.hash(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void verifyReturnsFalseOnNullOrEmptyStoredHash() {
        assertThat(PasswordHasher.verify("anything", null)).isFalse();
        assertThat(PasswordHasher.verify("anything", "")).isFalse();
    }

    @Test
    void hashesAreVerifiableAndRejectWrongPassword() {
        String hash = PasswordHasher.hash("Adm1n!Bootstrap");
        assertThat(PasswordHasher.verify("Adm1n!Bootstrap", hash)).isTrue();
        assertThat(PasswordHasher.verify("Adm1n!BootstraP", hash)).isFalse();
    }
}

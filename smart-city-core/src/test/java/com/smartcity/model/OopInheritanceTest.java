package com.smartcity.model;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Modifier;

import static org.assertj.core.api.Assertions.assertThat;

class OopInheritanceTest {

    @Test
    void citizenIsAPerson() {
        Citizen citizen = new Citizen(1, "Aarav", "aarav@example.com", "9876543210", "hash", "12 MG Road");
        assertThat(citizen).isInstanceOf(Person.class).isInstanceOf(UserOperations.class);
    }

    @Test
    void administratorIsAPerson() {
        Administrator admin = new Administrator(0, "admin", "Administrator", "admin@smartcity", "hash");
        assertThat(admin).isInstanceOf(Person.class).isInstanceOf(UserOperations.class);
    }

    @Test
    void personIsAbstract() {
        assertThat(Modifier.isAbstract(Person.class.getModifiers())).isTrue();
    }

    @Test
    void runtimePolymorphism_callsCitizenAndAdminOverrides() {
        Person citizen = new Citizen(1, "Aarav", "aarav@example.com", "9876543210", "hash", "Addr");
        Person admin = new Administrator(0, "admin", "SysAdmin", "admin@smartcity", "hash");

        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream prev = System.out;
        try {
            System.setOut(new PrintStream(buf));
            citizen.showRole();
            citizen.login();
            admin.showRole();
            admin.login();
        } finally {
            System.setOut(prev);
        }

        String out = buf.toString();
        assertThat(out).contains("Aarav is a Citizen.");
        assertThat(out).contains("Aarav logged in as Citizen.");
        assertThat(out).contains("SysAdmin is an Administrator.");
        assertThat(out).contains("SysAdmin logged in as Administrator.");
    }

    @Test
    void encapsulation_fieldsArePrivateAndAccessedViaGetters() {
        Citizen c = new Citizen();
        c.setId(42);
        c.setName("Priya");
        c.setEmail("priya@example.com");
        c.setPhone("9123456780");
        c.setAddress("Park Street");
        c.setPasswordHash("secret-hash");

        assertThat(c.getId()).isEqualTo(42);
        assertThat(c.getName()).isEqualTo("Priya");
        assertThat(c.getEmail()).isEqualTo("priya@example.com");
        assertThat(c.getPhone()).isEqualTo("9123456780");
        assertThat(c.getAddress()).isEqualTo("Park Street");
        assertThat(c.toString()).doesNotContain("secret-hash");
    }
}

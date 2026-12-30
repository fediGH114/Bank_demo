package com.bank.config;

import java.math.BigDecimal;

import com.bank.domain.Account;
import com.bank.domain.AppUser;
import com.bank.domain.Role;
import com.bank.repository.AccountRepository;
import com.bank.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, AccountRepository accounts, PasswordEncoder encoder) {
        this.users = users;
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }

        users.save(new AppUser("admin", encoder.encode("Admin#2026!"),
                "Administrateur Meridian", "admin@meridian.demo", Role.ADMIN));

        AppUser amine = users.save(new AppUser("fedi", encoder.encode("Fedi#2026!"),
                "Fedi Ben Salah", "fedi@meridian.demo", Role.CUSTOMER));
        AppUser sarra = users.save(new AppUser("Anwar", encoder.encode("Anwar#2026!"),
                "Anwar sioud", "Anwar@meridian.demo", Role.CUSTOMER));

        accounts.save(new Account("TN5108015000123456789012", "Compte courant", amine, new BigDecimal("5000.00")));
        accounts.save(new Account("TN7208015000987654321098", "Épargne", amine, new BigDecimal("12000.00")));
        accounts.save(new Account("TN5910006035183598478831", "Compte courant", sarra, new BigDecimal("18000.00")));

        LOG.info("Comptes de demonstration crees : admin / Admin#2026!, amine / Fedi#2026!, sarra / Anwar#2026!");
    }
}

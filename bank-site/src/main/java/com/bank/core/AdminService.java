package com.bank.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.bank.domain.Account;
import com.bank.domain.AppUser;
import com.bank.domain.AuditLog;
import com.bank.domain.BankTransaction;
import com.bank.domain.Role;
import com.bank.domain.TransactionStatus;
import com.bank.repository.AccountRepository;
import com.bank.repository.AuditLogRepository;
import com.bank.repository.BankTransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.support.IbanValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    public static class CustomerView {
        private final AppUser user;
        private final List<Account> accounts;
        private final BigDecimal total;

        public CustomerView(AppUser user, List<Account> accounts, BigDecimal total) {
            this.user = user;
            this.accounts = accounts;
            this.total = total;
        }

        public AppUser getUser() {
            return user;
        }

        public List<Account> getAccounts() {
            return accounts;
        }

        public BigDecimal getTotal() {
            return total;
        }
    }

    public static class Stats {
        private final long customers;
        private final long accounts;
        private final BigDecimal totalBalance;
        private final long pending;
        private final long completed;
        private final long failed;

        public Stats(long customers, long accounts, BigDecimal totalBalance, long pending, long completed, long failed) {
            this.customers = customers;
            this.accounts = accounts;
            this.totalBalance = totalBalance;
            this.pending = pending;
            this.completed = completed;
            this.failed = failed;
        }

        public long getCustomers() {
            return customers;
        }

        public long getAccounts() {
            return accounts;
        }

        public BigDecimal getTotalBalance() {
            return totalBalance;
        }

        public long getPending() {
            return pending;
        }

        public long getCompleted() {
            return completed;
        }

        public long getFailed() {
            return failed;
        }
    }

    private final UserRepository users;
    private final AccountRepository accounts;
    private final BankTransactionRepository transactions;
    private final AuditLogRepository auditLogs;
    private final TransferService transfers;
    private final AuditService audit;
    private final PasswordEncoder encoder;

    public AdminService(UserRepository users, AccountRepository accounts, BankTransactionRepository transactions,
                        AuditLogRepository auditLogs, TransferService transfers, AuditService audit,
                        PasswordEncoder encoder) {
        this.users = users;
        this.accounts = accounts;
        this.transactions = transactions;
        this.auditLogs = auditLogs;
        this.transfers = transfers;
        this.audit = audit;
        this.encoder = encoder;
    }

    public Stats stats() {
        return new Stats(
                users.countByRole(Role.CUSTOMER),
                accounts.count(),
                accounts.totalBalance(),
                transactions.countByStatus(TransactionStatus.PENDING_REVIEW),
                transactions.countByStatus(TransactionStatus.COMPLETED),
                transactions.countByStatus(TransactionStatus.FAILED));
    }

    public List<BankTransaction> pendingTransactions() {
        return transactions.findByStatusOrderByCreatedAtAsc(TransactionStatus.PENDING_REVIEW);
    }

    public List<BankTransaction> recentTransactions() {
        return transactions.findTop100ByOrderByCreatedAtDesc();
    }

    public Map<String, String> ibanOwners() {
        Map<String, String> map = new LinkedHashMap<>();
        for (Account a : accounts.findAll()) {
            map.put(a.getIban(), a.getOwner().getFullName());
        }
        return map;
    }

    public BankTransaction approve(Long id, String admin) {
        BankTransaction tx = transfers.approve(id, admin);
        audit.log(admin, "ADMIN_APPROVE", tx.getReference() + " -> " + tx.getStatus());
        return tx;
    }

    public BankTransaction reject(Long id, String admin, String reason) {
        BankTransaction tx = transfers.reject(id, admin, reason);
        audit.log(admin, "ADMIN_REJECT", tx.getReference());
        return tx;
    }

    public List<CustomerView> customers() {
        List<CustomerView> views = new ArrayList<>();
        for (AppUser u : users.findAllByRoleOrderByFullNameAsc(Role.CUSTOMER)) {
            List<Account> list = accounts.findByOwnerOrderByIdAsc(u);
            BigDecimal total = BigDecimal.ZERO;
            for (Account account : list) {
                BigDecimal balance = account.getBalance();
                if (balance != null) {
                    total = total.add(balance);
                }
            }
            views.add(new CustomerView(u, list, total));
        }
        return views;
    }

    @Transactional
    public AppUser createCustomer(String username, String fullName, String email, String password,
                                  String accountLabel, BigDecimal openingBalance, String admin) {
        String login = username.trim().toLowerCase();
        if (users.existsByUsername(login)) {
            throw new IllegalArgumentException("Cet identifiant existe déjà");
        }
        AppUser user = users.save(new AppUser(login, encoder.encode(password), fullName.trim(), email.trim(), Role.CUSTOMER));

        String iban;
        do {
            iban = IbanValidator.generateTunisian();
        } while (accounts.existsByIban(iban));
        BigDecimal solde = openingBalance == null ? BigDecimal.ZERO : openingBalance.setScale(2, RoundingMode.HALF_UP);
        accounts.save(new Account(iban, accountLabel.trim(), user, solde));

        audit.log(admin, "ADMIN_CREATE_CUSTOMER", login + " | " + iban + " | " + solde + " EUR");
        return user;
    }

    @Transactional
    public void toggleCustomer(Long id, String admin) {
        AppUser user = users.findById(Objects.requireNonNull(id)).orElseThrow(() -> new IllegalArgumentException("Client introuvable"));
        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Seuls les comptes clients peuvent être modifiés");
        }
        user.setEnabled(!user.isEnabled());
        audit.log(admin, user.isEnabled() ? "ADMIN_ENABLE_CUSTOMER" : "ADMIN_DISABLE_CUSTOMER", user.getUsername());
    }

    public List<AuditLog> auditTrail() {
        return auditLogs.findTop100ByOrderByCreatedAtDesc();
    }
}

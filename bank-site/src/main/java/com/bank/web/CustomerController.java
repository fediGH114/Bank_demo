package com.bank.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import com.bank.core.TransferFacade;
import com.bank.core.TransferOutcome;
import com.bank.domain.Account;
import com.bank.domain.AppUser;
import com.bank.domain.BankTransaction;
import com.bank.repository.AccountRepository;
import com.bank.repository.BankTransactionRepository;
import com.bank.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerController {

    private final UserRepository users;
    private final AccountRepository accounts;
    private final BankTransactionRepository transactions;
    private final TransferFacade facade;

    public CustomerController(UserRepository users, AccountRepository accounts,
                              BankTransactionRepository transactions, TransferFacade facade) {
        this.users = users;
        this.accounts = accounts;
        this.transactions = transactions;
        this.facade = facade;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        AppUser user = currentUser(auth);
        List<Account> mine = accounts.findByOwnerOrderByIdAsc(user);
        BigDecimal total = BigDecimal.ZERO;
        for (Account account : mine) {
            total = total.add(account.getBalance());
        }
        List<BankTransaction> all = history(mine);

        model.addAttribute("user", user);
        model.addAttribute("accounts", mine);
        model.addAttribute("totalBalance", total);
        model.addAttribute("recent", all.size() > 5 ? all.subList(0, 5) : all);
        model.addAttribute("ownIbans", ibans(mine));
        return "dashboard";
    }

    @GetMapping("/transfer")
    public String transferForm(Authentication auth, Model model) {
        AppUser user = currentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts.findByOwnerOrderByIdAsc(user));
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new TransferForm());
        }
        return "transfer";
    }

    @PostMapping("/transfer")
    public String transferSubmit(Authentication auth,
                                 @Valid @ModelAttribute("form") TransferForm form,
                                 BindingResult binding, Model model, RedirectAttributes redirect) {
        AppUser user = currentUser(auth);

        if (!binding.hasErrors()) {
            try {
                TransferOutcome outcome = facade.submit(
                        user, form.getSourceAccountId(), form.getDestinationIban(), form.getAmount());
                redirect.addFlashAttribute("outcome", outcome);
                return "redirect:/transfer/result";
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                binding.reject("transfer.invalid", message != null ? message : "Virement impossible");
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts.findByOwnerOrderByIdAsc(user));
        return "transfer";
    }

    @GetMapping("/transfer/result")
    public String transferResult(Authentication auth, Model model) {
        if (!model.containsAttribute("outcome")) {
            return "redirect:/transfer";
        }
        model.addAttribute("user", currentUser(auth));
        return "result";
    }

    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        AppUser user = currentUser(auth);
        List<Account> mine = accounts.findByOwnerOrderByIdAsc(user);
        model.addAttribute("user", user);
        model.addAttribute("accounts", mine);
        model.addAttribute("transactions", history(mine));
        model.addAttribute("ownIbans", ibans(mine));
        return "history";
    }

    private AppUser currentUser(Authentication auth) {
        return users.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable"));
    }

    private List<String> ibans(List<Account> mine) {
        return mine.stream()
                .filter(Objects::nonNull)
                .map(account -> account.getIban())
                .toList();
    }

    private List<BankTransaction> history(List<Account> mine) {
        if (mine.isEmpty()) {
            return List.of();
        }
        return transactions.findForIbans(ibans(mine));
    }
}

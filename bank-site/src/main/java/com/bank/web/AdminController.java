package com.bank.web;

import com.bank.core.AdminService;
import com.bank.domain.AppUser;
import com.bank.domain.BankTransaction;
import com.bank.domain.TransactionStatus;
import com.bank.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserRepository users;

    public AdminController(AdminService adminService, UserRepository users) {
        this.adminService = adminService;
        this.users = users;
    }

    @GetMapping
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("admin", admin(auth));
        model.addAttribute("stats", adminService.stats());
        model.addAttribute("pending", adminService.pendingTransactions());
        model.addAttribute("recent", adminService.recentTransactions().stream().limit(8).toList());
        model.addAttribute("ibanOwners", adminService.ibanOwners());
        return "admin/dashboard";
    }

    @GetMapping("/transactions")
    public String transactions(Authentication auth, Model model) {
        model.addAttribute("admin", admin(auth));
        model.addAttribute("transactions", adminService.recentTransactions());
        model.addAttribute("ibanOwners", adminService.ibanOwners());
        return "admin/transactions";
    }

    @PostMapping("/transactions/{id}/approve")
    public String approve(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        try {
            BankTransaction tx = adminService.approve(id, auth.getName());
            redirect.addFlashAttribute("flash", tx.getStatus() == TransactionStatus.COMPLETED
                    ? "Virement " + tx.getReference() + " validé et exécuté."
                    : "Virement " + tx.getReference() + " : solde insuffisant, il n'a pas pu être exécuté.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("flash", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/transactions/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String reason,
                         Authentication auth, RedirectAttributes redirect) {
        try {
            BankTransaction tx = adminService.reject(id, auth.getName(), reason);
            redirect.addFlashAttribute("flash", "Virement " + tx.getReference() + " rejeté.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("flash", e.getMessage());
        }
        return "redirect:/admin";
    }

    @GetMapping("/customers")
    public String customers(Authentication auth, Model model) {
        model.addAttribute("admin", admin(auth));
        model.addAttribute("customers", adminService.customers());
        return "admin/customers";
    }

    @GetMapping("/customers/new")
    public String newCustomerForm(Authentication auth, Model model) {
        model.addAttribute("admin", admin(auth));
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new NewCustomerForm());
        }
        return "admin/customer-new";
    }

    @PostMapping("/customers")
    public String createCustomer(Authentication auth,
                                 @Valid @ModelAttribute("form") NewCustomerForm form,
                                 BindingResult binding, Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                adminService.createCustomer(form.getUsername(), form.getFullName(), form.getEmail(),
                        form.getPassword(), form.getAccountLabel(), form.getOpeningBalance(), auth.getName());
                redirect.addFlashAttribute("flash", "Client « " + form.getUsername() + " » créé avec son premier compte.");
                return "redirect:/admin/customers";
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                binding.rejectValue("username", "username.taken",
                    message != null ? message : "Nom d’utilisateur déjà utilisé");
            }
        }
        model.addAttribute("admin", admin(auth));
        return "admin/customer-new";
    }

    @PostMapping("/customers/{id}/toggle")
    public String toggle(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        try {
            adminService.toggleCustomer(id, auth.getName());
            redirect.addFlashAttribute("flash", "Statut du client mis à jour.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("flash", e.getMessage());
        }
        return "redirect:/admin/customers";
    }

    @GetMapping("/audit")
    public String audit(Authentication auth, Model model) {
        model.addAttribute("admin", admin(auth));
        model.addAttribute("entries", adminService.auditTrail());
        return "admin/audit";
    }

    private AppUser admin(Authentication auth) {
        return users.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Administrateur introuvable"));
    }
}

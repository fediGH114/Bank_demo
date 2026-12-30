/* Meridian Bank : petits comportements d'interface (aucune dependance). */
(function () {
  'use strict';

  var MAX_PLAFOND = 10000;

  function fr(n) {
    return n.toLocaleString('fr-FR', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' €';
  }

  /* --- Saisie d'IBAN : majuscules, groupes de 4 --- */
  function formatIban(value) {
    var clean = value.replace(/[^a-zA-Z0-9]/g, '').toUpperCase().slice(0, 34);
    return clean.replace(/(.{4})/g, '$1 ').trim();
  }
  document.querySelectorAll('input[data-iban]').forEach(function (input) {
    input.addEventListener('input', function () {
      input.value = formatIban(input.value);
    });
    if (input.value) { input.value = formatIban(input.value); }
  });

  /* --- Puces "mes comptes" : remplissent l'IBAN destinataire --- */
  document.querySelectorAll('[data-fill-iban]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var target = document.getElementById('destinationIban');
      if (!target) { return; }
      target.value = formatIban(btn.getAttribute('data-fill-iban'));
      target.focus();
    });
  });

  /* --- Formulaire de virement : solde du compte choisi + palier du montant --- */
  var select = document.getElementById('sourceAccountId');
  var amount = document.getElementById('amount');
  var tier = document.getElementById('tier');
  var balanceOut = document.getElementById('selected-balance');

  function selectedBalance() {
    if (!select || select.selectedIndex < 0) { return NaN; }
    return parseFloat(select.options[select.selectedIndex].getAttribute('data-balance'));
  }

  function refreshTransfer() {
    var balance = selectedBalance();
    if (balanceOut && !isNaN(balance)) { balanceOut.textContent = fr(balance); }

    /* La puce du compte débité n'a pas de sens comme destinataire : on la masque. */
    if (select && select.selectedIndex >= 0) {
      var sourceIban = select.options[select.selectedIndex].getAttribute('data-iban');
      document.querySelectorAll('[data-fill-iban]').forEach(function (chip) {
        chip.hidden = chip.getAttribute('data-fill-iban') === sourceIban;
      });
    }
    if (!tier || !amount) { return; }

    var value = parseFloat(amount.value);
    var text = tier.querySelector('[data-tier-text]');
    if (isNaN(value) || value <= 0) {
      tier.setAttribute('data-tier', 'idle');
      text.textContent = 'Saisissez un montant pour voir comment il sera traité.';
    } else if (value > MAX_PLAFOND) {
      tier.setAttribute('data-tier', 'cap');
      text.textContent = 'Au-delà de 10 000,00 €, le virement attend une validation manuelle d’un administrateur.';
    } else if (!isNaN(balance) && value > balance) {
      tier.setAttribute('data-tier', 'funds');
      text.textContent = 'Solde insuffisant : il manquerait ' + fr(value - balance) + ' sur ce compte.';
    } else {
      tier.setAttribute('data-tier', 'ok');
      text.textContent = 'Ce virement peut être exécuté immédiatement.';
    }
  }

  if (select) { select.addEventListener('change', refreshTransfer); }
  if (amount) { amount.addEventListener('input', refreshTransfer); }
  refreshTransfer();

  /* --- Copier un IBAN --- */
  document.querySelectorAll('[data-copy]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var text = btn.getAttribute('data-copy');
      var label = btn.querySelector('[data-copy-label]');
      var done = function () {
        if (!label) { return; }
        var old = label.textContent;
        label.textContent = 'Copié';
        setTimeout(function () { label.textContent = old; }, 1500);
      };
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(done, function () {});
      }
    });
  });

  /* --- Filtre de statut (page des virements du back-office) --- */
  var chips = document.querySelectorAll('[data-filter]');
  chips.forEach(function (chip) {
    chip.addEventListener('click', function () {
      var wanted = chip.getAttribute('data-filter');
      chips.forEach(function (c) {
        var on = c === chip;
        c.classList.toggle('is-on', on);
        c.setAttribute('aria-pressed', on ? 'true' : 'false');
      });
      document.querySelectorAll('tr[data-status]').forEach(function (row) {
        row.hidden = !(wanted === 'ALL' || row.getAttribute('data-status') === wanted);
      });
    });
  });

  /* --- Confirmation avant une action sensible --- */
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!window.confirm(form.getAttribute('data-confirm'))) { e.preventDefault(); }
    });
  });

  /* --- Connexion : comptes de demonstration --- */
  document.querySelectorAll('[data-demo-user]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var u = document.getElementById('username');
      var p = document.getElementById('password');
      if (u && p) {
        u.value = btn.getAttribute('data-demo-user');
        p.value = btn.getAttribute('data-demo-pass');
        p.focus();
      }
    });
  });
})();

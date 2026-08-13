/*
 * Talks to the real Java backend for everything recharge/bills/
 * transactions/invoices need. Replaces the old hardcoded operators/
 * plans/billers arrays and the window.storage-based transaction list -
 * that data now genuinely lives in MySQL, not in the browser.
 *
 * Depends on accounts.js already being loaded (uses API_BASE and
 * getStoredToken()).
 */

function authedFetch(path, options) {
  return new Promise(function (resolve, reject) {
    getStoredToken(function (token) {
      if (!token) { reject(new Error('not logged in')); return; }

      var opts = options || {};
      opts.headers = Object.assign({}, opts.headers, { 'Authorization': 'Bearer ' + token });

      fetch(API_BASE + path, opts)
        .then(function (res) {
          return res.json().catch(function () { return null; }).then(function (data) {
            return { ok: res.ok, status: res.status, data: data };
          });
        })
        .then(resolve)
        .catch(function (err) { reject(err); });
    });
  });
}

function jsonFetch(path, options) {
  var opts = options || {};
  opts.headers = Object.assign({}, opts.headers, { 'Content-Type': 'application/json' });
  return fetch(API_BASE + path, opts).then(function (res) {
    return res.json().catch(function () { return null; }).then(function (data) {
      return { ok: res.ok, status: res.status, data: data };
    });
  });
}

/* ============ Catalog (operators, plans, billers) ============ */

function fetchOperators(onSuccess, onError) {
  jsonFetch('/catalog/operators').then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Could not load operators.');
  }).catch(function () { onError('Could not reach the server.'); });
}

function fetchPlans(operatorId, onSuccess, onError) {
  jsonFetch('/catalog/plans?operatorId=' + encodeURIComponent(operatorId)).then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Could not load plans.');
  }).catch(function () { onError('Could not reach the server.'); });
}

function fetchBillersForCategory(category, onSuccess, onError) {
  jsonFetch('/catalog/billers?category=' + encodeURIComponent(category)).then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Could not load billers.');
  }).catch(function () { onError('Could not reach the server.'); });
}

/* ============ Recharge ============ */

function submitRecharge(payload, onSuccess, onError) {
  // payload: { planId, mobileNumber, method }
  authedFetch('/recharge', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  }).then(function (r) {
    if (r.ok) onSuccess(r.data);
    else onError((r.data && r.data.message) || 'Recharge failed. Please try again.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

/* ============ Bill payment ============ */

function fetchBillAmount(payload, onSuccess, onError) {
  // payload: { billerId, consumerNumber }
  authedFetch('/bills/fetch', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  }).then(function (r) {
    if (r.ok) onSuccess(r.data);
    else onError((r.data && r.data.message) || 'Could not fetch bill amount.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

function submitBillPayment(payload, onSuccess, onError) {
  // payload: { billerId, consumerNumber, amount, method }
  authedFetch('/bills/pay', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  }).then(function (r) {
    if (r.ok) onSuccess(r.data);
    else onError((r.data && r.data.message) || 'Payment failed. Please try again.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

/* ============ Transactions ============ */

function fetchTransactions(onSuccess, onError) {
  authedFetch('/transactions').then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Could not load transaction history.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

/* ============ Invoices ============ */

function fetchInvoices(onSuccess, onError) {
  authedFetch('/invoices').then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Could not load invoices.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

function fetchInvoiceById(id, onSuccess, onError) {
  authedFetch('/invoices/' + encodeURIComponent(id)).then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Invoice not found.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

function fetchInvoiceByTransaction(transactionId, onSuccess, onError) {
  authedFetch('/invoices/by-transaction/' + encodeURIComponent(transactionId)).then(function (r) {
    if (r.ok) onSuccess(r.data); else onError('Invoice not found.');
  }).catch(function () {
    onError('Could not reach the server. Is the backend running on localhost:8080?');
  });
}

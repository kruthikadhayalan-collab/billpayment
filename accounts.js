/*
 * Auth layer for the Rupaiya pages - talks to the real Java backend
 * (Spring Boot + JDBC + MySQL) instead of a fake in-memory account list.
 *
 * Replaces the old accounts array / findAccount() / emailTaken() /
 * saveAccounts() with real HTTP calls to AuthController:
 *   POST /api/auth/register
 *   POST /api/auth/login
 *   POST /api/auth/logout
 *   GET  /api/auth/me
 *
 * The session TOKEN (not the user's email/password) is still kept in
 * window.storage on the browser side - that part of the old design was
 * fine, it's the user data itself that was fake and now isn't.
 */

var API_BASE = 'http://localhost:8080/api';

/* small helper for reading values passed between pages via the URL */
function getQueryParam(name) {
  var params = new URLSearchParams(window.location.search);
  return params.get(name) || '';
}

/*
 * registerAccount(payload, onSuccess, onError)
 * payload: { name, email, phone, password, city, state, pinCode }
 * onSuccess(data) - data = { token, name, email, role }
 * onError(message) - message is a human-readable string pulled from
 *   the backend's error response (e.g. "email already exists",
 *   a validation message), not a raw HTTP status code.
 */
function registerAccount(payload, onSuccess, onError) {
  fetch(API_BASE + '/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  })
    .then(function (res) {
      return res.json().then(function (data) { return { ok: res.ok, data: data }; });
    })
    .then(function (result) {
      if (result.ok) {
        onSuccess(result.data);
      } else {
        onError(result.data.message || 'Registration failed. Please try again.');
      }
    })
    .catch(function () {
      onError('Could not reach the server. Is the backend running on localhost:8080?');
    });
}

/*
 * loginAccount(email, password, onSuccess, onError)
 * onSuccess(data) - data = { token, name, email, role }
 * onError(message)
 */
function loginAccount(email, password, onSuccess, onError) {
  fetch(API_BASE + '/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: email, password: password })
  })
    .then(function (res) {
      return res.json().then(function (data) { return { ok: res.ok, data: data }; });
    })
    .then(function (result) {
      if (result.ok) {
        onSuccess(result.data);
      } else {
        onError(result.data.message || 'Invalid email or password.');
      }
    })
    .catch(function () {
      onError('Could not reach the server. Is the backend running on localhost:8080?');
    });
}

/*
 * Session handling.
 * The token returned by /register or /login is stored in localStorage -
 * the browser's standard persistent storage. This page is opened
 * directly as a real file in a real browser (not inside Claude's
 * artifact preview), so localStorage is the correct tool here, not
 * window.storage (which only exists inside Claude's own sandbox and
 * silently does nothing in a normal browser - that was the actual bug
 * causing an immediate login -> logout loop).
 *
 * Every protected page should call requireSession() on load - it asks
 * the BACKEND whether the token is still valid (via /api/auth/me)
 * rather than trusting anything stored locally.
 */
function setSession(token, afterSet) {
  localStorage.setItem('rupaiya_session', token);
  if (afterSet) afterSet();
}

function getStoredToken(callback) {
  callback(localStorage.getItem('rupaiya_session'));
}

function clearSession(afterClear) {
  getStoredToken(function (token) {
    var finish = function () {
      localStorage.removeItem('rupaiya_session');
      if (afterClear) afterClear();
    };

    if (!token) { finish(); return; }

    fetch(API_BASE + '/auth/logout', {
      method: 'POST',
      headers: { 'Authorization': 'Bearer ' + token }
    }).then(finish).catch(finish);
  });
}

/* Redirects to login.html if there's no valid session. Calls
   onReady(account) with { name, email, role } once the backend has
   confirmed the token. Use this at the top of every protected page. */
function requireSession(onReady) {
  getStoredToken(function (token) {
    if (!token) {
      window.location.href = 'login.html';
      return;
    }

    fetch(API_BASE + '/auth/me', {
      headers: { 'Authorization': 'Bearer ' + token }
    })
      .then(function (res) {
        if (!res.ok) throw new Error('invalid session');
        return res.json();
      })
      .then(function (account) {
        onReady(account);
      })
      .catch(function () {
        window.location.href = 'login.html';
      });
  });
}

(function () {
    const TOKEN_KEY = 'bank_token';
    const USER_KEY = 'bank_user';
    const ROLE_KEY = 'bank_role';
    let monthlyChart = null;

    function showError(msg) {
        const errEl = document.getElementById('error-msg');
        const okEl = document.getElementById('success-msg');
        if (okEl) okEl.classList.add('d-none');
        if (errEl) {
            errEl.textContent = msg;
            errEl.classList.remove('d-none');
        }
    }

    function showSuccess(msg) {
        const errEl = document.getElementById('error-msg');
        const okEl = document.getElementById('success-msg');
        if (errEl) errEl.classList.add('d-none');
        if (okEl) {
            okEl.textContent = msg;
            okEl.classList.remove('d-none');
        }
    }

    function clearMessages() {
        const errEl = document.getElementById('error-msg');
        const okEl = document.getElementById('success-msg');
        if (errEl) errEl.classList.add('d-none');
        if (okEl) okEl.classList.add('d-none');
    }

    async function apiFetch(url, options = {}) {
        const token = localStorage.getItem(TOKEN_KEY);
        const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }
        const resp = await fetch(url, Object.assign({}, options, { headers }));
        if (resp.status === 401 && !url.startsWith('/api/auth/')) {
            localStorage.clear();
            window.location.href = '/login.html';
            throw new Error('Session expired');
        }
        if (!resp.ok) {
            let errMsg = 'Request failed (' + resp.status + ')';
            try {
                const errJson = await resp.json();
                if (errJson.message) errMsg = errJson.message;
            } catch (_) {
                // ignore parse error
            }
            throw new Error(errMsg);
        }
        const contentType = resp.headers.get('content-type') || '';
        if (contentType.includes('application/json')) {
            return resp.json();
        }
        return resp;
    }

    // Login Page Initialization
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
        if (localStorage.getItem(TOKEN_KEY)) {
            window.location.href = '/dashboard.html';
            return;
        }

        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            clearMessages();
            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value;
            try {
                const data = await apiFetch('/api/auth/login', {
                    method: 'POST',
                    body: JSON.stringify({ username, password })
                });
                localStorage.setItem(TOKEN_KEY, data.token);
                localStorage.setItem(USER_KEY, data.username);
                localStorage.setItem(ROLE_KEY, data.role);
                window.location.href = '/dashboard.html';
            } catch (err) {
                showError(err.message);
            }
        });

        const showRegBtn = document.getElementById('show-register-btn');
        const regForm = document.getElementById('register-form');
        showRegBtn.addEventListener('click', () => regForm.classList.toggle('d-none'));

        regForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            clearMessages();
            const password = document.getElementById('reg-password').value;
            const confirmPassword = document.getElementById('reg-confirm-password').value;
            if (password !== confirmPassword) {
                showError('Password and Confirm Password do not match.');
                return;
            }
            try {
                await apiFetch('/api/auth/register', {
                    method: 'POST',
                    body: JSON.stringify({
                        username: document.getElementById('reg-username').value.trim(),
                        password,
                        confirmPassword,
                        fullName: document.getElementById('reg-name').value.trim(),
                        phone: document.getElementById('reg-phone').value.trim(),
                        claimCode: document.getElementById('reg-claim-code').value.trim()
                    })
                });
                showSuccess('Registration successful! Please sign in.');
                regForm.reset();
                regForm.classList.add('d-none');
            } catch (err) {
                showError(err.message);
            }
        });
        return;
    }

    // Dashboard Page Initialization
    const accountSelect = document.getElementById('account-select');
    if (!accountSelect) return;

    if (!localStorage.getItem(TOKEN_KEY)) {
        window.location.href = '/login.html';
        return;
    }

    const currentRole = localStorage.getItem(ROLE_KEY);
    document.getElementById('user-badge').textContent =
        localStorage.getItem(USER_KEY) + ' (' + currentRole + ')';

    if (currentRole === 'ADMIN') {
        document.getElementById('admin-panel').classList.remove('d-none');
        document.getElementById('admin-customer-fields').classList.remove('d-none');
    }

    function selectedAccountNumber() {
        return accountSelect.value;
    }

    async function loadAccounts(preferredAccount) {
        const accounts = await apiFetch('/api/accounts');
        accountSelect.innerHTML = '';
        if (accounts.length === 0) {
            const opt = document.createElement('option');
            opt.value = '';
            opt.textContent = 'No accounts yet - create one';
            accountSelect.appendChild(opt);
            document.getElementById('balance').textContent = '0.00';
            document.getElementById('account-type').textContent = '-';
            document.getElementById('history-body').innerHTML = '';
            return;
        }
        accounts.forEach((acc) => {
            const opt = document.createElement('option');
            opt.value = acc.accountNumber;
            opt.textContent = `${acc.accountNumber} (${acc.type}) - ${acc.ownerName}`;
            opt.dataset.balance = Number(acc.balance).toFixed(2);
            opt.dataset.type = acc.type;
            accountSelect.appendChild(opt);
        });
        if (preferredAccount) {
            accountSelect.value = preferredAccount;
        }
        await refreshSelectedAccount();
    }

    async function refreshSelectedAccount() {
        const accNum = selectedAccountNumber();
        if (!accNum) return;
        const acc = await apiFetch(`/api/accounts/${encodeURIComponent(accNum)}`);
        document.getElementById('balance').textContent = Number(acc.balance).toFixed(2);
        document.getElementById('account-type').textContent = acc.type;
        await Promise.all([loadHistory(accNum), loadStats(accNum)]);
        if (currentRole === 'ADMIN') {
            await loadAuditLogs();
        }
    }

    async function loadHistory(accNum) {
        const params = new URLSearchParams();
        const type = document.getElementById('filter-type').value;
        const from = document.getElementById('filter-from').value;
        const to = document.getElementById('filter-to').value;
        if (type) params.set('type', type);
        if (from) params.set('from', from);
        if (to) params.set('to', to);
        const query = params.toString() ? '?' + params.toString() : '';

        const txs = await apiFetch(`/api/accounts/${encodeURIComponent(accNum)}/history${query}`);
        const tbody = document.getElementById('history-body');
        tbody.innerHTML = '';
        if (txs.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">No transactions found</td></tr>';
            return;
        }
        txs.forEach((tx) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${tx.id}</td>
                <td><span class="badge bg-secondary">${tx.type}</span></td>
                <td class="fw-semibold">$${Number(tx.amount).toFixed(2)}</td>
                <td>${tx.targetAccountNumber || '-'}</td>
                <td>${(tx.date || '').replace('T', ' ').substring(0, 19)}</td>
            `;
            tbody.appendChild(tr);
        });
    }

    async function loadStats(accNum) {
        const stats = await apiFetch(`/api/accounts/${encodeURIComponent(accNum)}/stats`);
        document.getElementById('stat-deposits').textContent = Number(stats.totalDeposits).toFixed(2);
        document.getElementById('stat-withdrawals').textContent = Number(stats.totalWithdrawals).toFixed(2);

        const canvas = document.getElementById('monthly-chart');
        if (!canvas || typeof Chart === 'undefined') return;
        const labels = stats.monthlyTotals.map((m) => m.month);
        const deposits = stats.monthlyTotals.map((m) => m.deposits);
        const withdrawals = stats.monthlyTotals.map((m) => m.withdrawals);

        if (monthlyChart) monthlyChart.destroy();
        monthlyChart = new Chart(canvas, {
            type: 'bar',
            data: {
                labels,
                datasets: [
                    { label: 'Deposits', data: deposits, backgroundColor: '#198754' },
                    { label: 'Withdrawals', data: withdrawals, backgroundColor: '#dc3545' }
                ]
            },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
    }

    async function loadAuditLogs() {
        const logs = await apiFetch('/api/admin/audit-log');
        const tbody = document.getElementById('audit-body');
        tbody.innerHTML = '';
        logs.slice(0, 20).forEach((entry) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${entry.id}</td>
                <td>${entry.username || ''}</td>
                <td>${entry.action}</td>
                <td><span class="badge ${entry.flag === 'NORMAL' ? 'bg-success' : 'bg-warning text-dark'}">${entry.flag}</span></td>
                <td>${entry.accountNumber || '-'}</td>
                <td>${entry.details || ''}</td>
                <td>${(entry.timestamp || '').replace('T', ' ').substring(0, 19)}</td>
            `;
            tbody.appendChild(tr);
        });
    }

    accountSelect.addEventListener('change', () => {
        clearMessages();
        refreshSelectedAccount().catch((e) => showError(e.message));
    });

    document.getElementById('create-account-btn').addEventListener('click', async () => {
        clearMessages();
        try {
            const ownerInput = document.getElementById('owner-username');
            const ownerUsername = (currentRole === 'ADMIN' && ownerInput)
                ? ownerInput.value.trim()
                : '';
            const payload = {
                type: document.getElementById('new-account-type').value,
                initialBalance: Number(document.getElementById('new-account-initial').value || 0),
                ownerUsername: ownerUsername || null,
                customerName: document.getElementById('new-customer-name').value.trim(),
                customerPhone: document.getElementById('new-customer-phone').value.trim()
            };
            const created = await apiFetch('/api/accounts', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            if (ownerInput) ownerInput.value = '';
            showSuccess('Account created: ' + created.accountNumber);
            await loadAccounts(created.accountNumber);
        } catch (err) {
            showError(err.message);
        }
    });

    document.getElementById('deposit-btn').addEventListener('click', async () => {
        clearMessages();
        const accNum = selectedAccountNumber();
        try {
            const amount = Number(document.getElementById('deposit-amount').value);
            await apiFetch(`/api/accounts/${encodeURIComponent(accNum)}/deposit`, {
                method: 'POST',
                body: JSON.stringify({ amount })
            });
            document.getElementById('deposit-amount').value = '';
            showSuccess('Deposit completed');
            await refreshSelectedAccount();
        } catch (err) {
            showError(err.message);
        }
    });

    document.getElementById('withdraw-btn').addEventListener('click', async () => {
        clearMessages();
        const accNum = selectedAccountNumber();
        try {
            const amount = Number(document.getElementById('withdraw-amount').value);
            await apiFetch(`/api/accounts/${encodeURIComponent(accNum)}/withdraw`, {
                method: 'POST',
                body: JSON.stringify({ amount })
            });
            document.getElementById('withdraw-amount').value = '';
            showSuccess('Withdrawal completed');
            await refreshSelectedAccount();
        } catch (err) {
            showError(err.message);
        }
    });

    document.getElementById('transfer-btn').addEventListener('click', async () => {
        clearMessages();
        const fromAccountNumber = selectedAccountNumber();
        try {
            const toAccountNumber = document.getElementById('transfer-to').value.trim();
            const amount = Number(document.getElementById('transfer-amount').value);
            await apiFetch('/api/transfer', {
                method: 'POST',
                body: JSON.stringify({ fromAccountNumber, toAccountNumber, amount })
            });
            document.getElementById('transfer-amount').value = '';
            showSuccess('Transfer completed to ' + toAccountNumber);
            await refreshSelectedAccount();
        } catch (err) {
            showError(err.message);
        }
    });

    document.getElementById('filter-btn').addEventListener('click', () => {
        const accNum = selectedAccountNumber();
        if (accNum) loadHistory(accNum).catch((e) => showError(e.message));
    });

    document.getElementById('download-pdf-btn').addEventListener('click', async () => {
        const accNum = selectedAccountNumber();
        if (!accNum) return;
        try {
            const resp = await apiFetch(`/api/accounts/${encodeURIComponent(accNum)}/statement.pdf`, {
                headers: {}
            });
            const blob = await resp.blob();
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `statement_${accNum}.pdf`;
            a.click();
            URL.revokeObjectURL(url);
        } catch (err) {
            showError(err.message);
        }
    });

    document.getElementById('unlock-btn').addEventListener('click', async () => {
        clearMessages();
        const target = document.getElementById('unlock-username').value.trim();
        if (!target) return showError('Enter a username to unlock');
        try {
            await apiFetch(`/api/admin/users/${encodeURIComponent(target)}/unlock`, { method: 'POST' });
            showSuccess('Unlocked user ' + target);
            await loadAuditLogs();
        } catch (err) {
            showError(err.message);
        }
    });

    const generateClaimCodeBtn = document.getElementById('generate-claim-code-btn');
    generateClaimCodeBtn.addEventListener('click', async () => {
        clearMessages();
        const accountNumber = document.getElementById('claim-code-account-number').value.trim();
        if (!accountNumber) return showError('Enter an account number to generate a claim code');

        const result = document.getElementById('claim-code-result');
        const code = document.getElementById('claim-code-value');
        const expiresAt = document.getElementById('claim-code-expires-at');
        result.classList.add('d-none');
        code.textContent = '';
        expiresAt.textContent = '';
        generateClaimCodeBtn.disabled = true;
        generateClaimCodeBtn.textContent = 'Generating...';

        try {
            const issued = await apiFetch('/api/admin/claim-codes', {
                method: 'POST',
                body: JSON.stringify({ accountNumber })
            });
            code.textContent = issued.claimCode;
            expiresAt.textContent = (issued.expiresAt || '').replace('T', ' ');
            result.classList.remove('d-none');
            showSuccess('Claim code generated. Share it with the customer before it expires.');
        } catch (err) {
            showError(err.message);
        } finally {
            generateClaimCodeBtn.disabled = false;
            generateClaimCodeBtn.textContent = 'Generate Claim Code';
        }
    });

    document.getElementById('apply-interest-btn').addEventListener('click', async () => {
        clearMessages();
        try {
            const res = await apiFetch('/api/admin/interest', { method: 'POST' });
            showSuccess('Applied monthly interest/fees to ' + res.processedAccounts + ' accounts');
            await refreshSelectedAccount();
        } catch (err) {
            showError(err.message);
        }
    });

    document.getElementById('logout-btn').addEventListener('click', async () => {
        try {
            await apiFetch('/api/auth/logout', { method: 'POST' });
        } catch (_) {
            // ignore errors on logout
        }
        localStorage.clear();
        window.location.href = '/login.html';
    });

    loadAccounts().catch((err) => showError(err.message));
})();

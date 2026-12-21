package com.example.server

object WebAssets {
    val INDEX_HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DropVault — Local Web Access</title>
    <style>
        :root {
            --bg: #f4f7f7;
            --surface: #ffffff;
            --surface-alt: #eef3f2;
            --primary: #0f766e;
            --primary-hover: #0d5e58;
            --primary-soft: #ccfbf1;
            --primary-ink: #115e59;
            --text: #0f172a;
            --text-muted: #52606d;
            --border: #d9e2e2;
            --danger: #dc2626;
            --danger-soft: #fee2e2;
        }
        @media (prefers-color-scheme: dark) {
            :root {
                --bg: #0b1414;
                --surface: #121e1e;
                --surface-alt: #1b2b2b;
                --primary: #2dd4bf;
                --primary-hover: #14b8a6;
                --primary-soft: #134e4a;
                --primary-ink: #99f6e4;
                --text: #f0fdfa;
                --text-muted: #9fb3b3;
                --border: #273c3c;
                --danger: #f87171;
                --danger-soft: #3f1d1d;
            }
        }
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; }
        body { background: var(--bg); color: var(--text); padding: 20px; min-height: 100vh; }
        .container { max-width: 1080px; margin: 0 auto; }

        header { display: flex; flex-wrap: wrap; gap: 12px; justify-content: space-between; align-items: center; margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid var(--border); }
        .logo { font-size: 20px; font-weight: 700; display: flex; align-items: center; gap: 10px; }
        .logo-icon { width: 32px; height: 32px; border-radius: 8px; background: #0f766e; display: inline-flex; align-items: center; justify-content: center; }
        .logo-badge { background: var(--primary-soft); color: var(--primary-ink); padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 700; letter-spacing: 0.4px; }
        .header-actions { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
        .sync-label { font-size: 12px; color: var(--text-muted); margin-right: 4px; }

        .auth-box { max-width: 380px; margin: 80px auto; background: var(--surface); padding: 32px; border-radius: 20px; border: 1px solid var(--border); text-align: center; }
        .auth-box h2 { margin: 12px 0 6px; font-size: 22px; }
        .auth-box input { width: 100%; padding: 12px; border-radius: 10px; border: 1px solid var(--border); background: var(--surface-alt); color: var(--text); margin: 18px 0 12px; font-size: 20px; text-align: center; letter-spacing: 6px; }
        .auth-error { color: var(--danger); font-size: 13px; min-height: 18px; margin-bottom: 8px; }

        .btn { background: var(--primary); color: #042f2e; border: none; padding: 9px 14px; border-radius: 10px; font-weight: 600; font-size: 14px; cursor: pointer; display: inline-flex; align-items: center; gap: 6px; text-decoration: none; min-height: 38px; transition: opacity 0.15s; }
        @media (prefers-color-scheme: light) { .btn { color: #ffffff; } }
        .btn:hover:not(:disabled) { opacity: 0.9; }
        .btn:disabled { opacity: 0.55; cursor: default; }
        .btn-outline { background: transparent; border: 1px solid var(--border); color: var(--text); }
        .btn-outline:hover:not(:disabled) { background: var(--surface-alt); opacity: 1; }
        .btn-outline.active { background: var(--primary-soft); border-color: var(--primary); color: var(--primary-ink); }
        .btn-danger { background: var(--danger-soft); color: var(--danger); border: 1px solid transparent; }
        .btn-sm { padding: 6px 10px; font-size: 12px; min-height: 32px; border-radius: 8px; }

        .spin { display: inline-block; animation: spin 0.8s linear infinite; }
        @keyframes spin { to { transform: rotate(360deg); } }

        .dashboard-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 14px; margin-bottom: 20px; }
        .card { background: var(--surface); padding: 18px; border-radius: 16px; border: 1px solid var(--border); }
        .card-title { color: var(--text-muted); font-size: 12px; margin-bottom: 6px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.4px; }
        .card-value { font-size: 21px; font-weight: 700; }

        .dropzone { border: 2px dashed var(--border); background: var(--surface); padding: 24px; border-radius: 16px; text-align: center; margin-bottom: 18px; cursor: pointer; transition: border-color 0.15s, background 0.15s; }
        .dropzone:hover, .dropzone.dragover { border-color: var(--primary); background: var(--surface-alt); }

        .actions-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 14px; align-items: center; justify-content: space-between; }
        .search-box { flex: 1; min-width: 220px; }
        .search-box input { width: 100%; padding: 10px 14px; border-radius: 10px; border: 1px solid var(--border); background: var(--surface); color: var(--text); font-size: 14px; }

        .filter-chips { display: flex; gap: 8px; overflow-x: auto; padding-bottom: 6px; margin-bottom: 16px; }
        .chip { background: var(--surface); border: 1px solid var(--border); color: var(--text); padding: 6px 14px; border-radius: 999px; font-size: 13px; font-weight: 500; cursor: pointer; white-space: nowrap; }
        .chip.active { background: var(--primary); border-color: var(--primary); color: #042f2e; }
        @media (prefers-color-scheme: light) { .chip.active { color: #ffffff; } }

        .items-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(290px, 1fr)); gap: 14px; }
        .item-card { background: var(--surface); border: 1px solid var(--border); border-radius: 16px; padding: 16px; display: flex; flex-direction: column; justify-content: space-between; gap: 12px; }
        .item-type { font-size: 11px; font-weight: 700; padding: 3px 8px; border-radius: 6px; background: var(--primary-soft); color: var(--primary-ink); display: inline-block; letter-spacing: 0.3px; }
        .item-title { font-size: 15px; font-weight: 600; line-height: 1.35; margin-top: 8px; overflow: hidden; text-overflow: ellipsis; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
        .item-meta { font-size: 12px; color: var(--text-muted); display: flex; justify-content: space-between; align-items: center; gap: 8px; flex-wrap: wrap; }
        .item-actions { display: flex; gap: 6px; }

        .preview-media { width: 100%; max-height: 200px; object-fit: cover; border-radius: 10px; margin-top: 8px; background: var(--surface-alt); }
        audio, video { width: 100%; border-radius: 10px; margin-top: 8px; }

        .empty-state { grid-column: 1 / -1; text-align: center; color: var(--text-muted); padding: 48px 16px; background: var(--surface); border: 1px dashed var(--border); border-radius: 16px; }

        .modal { display: none; position: fixed; inset: 0; background: rgba(0, 0, 0, 0.55); align-items: center; justify-content: center; padding: 16px; z-index: 100; }
        .modal.active { display: flex; }
        .modal-content { background: var(--surface); padding: 24px; border-radius: 18px; width: 100%; max-width: 480px; border: 1px solid var(--border); }
        .modal-content h3 { margin-bottom: 10px; }
        .modal-content textarea, .modal-content input { width: 100%; padding: 10px 12px; margin: 8px 0 14px; border-radius: 10px; border: 1px solid var(--border); background: var(--surface-alt); color: var(--text); font-size: 14px; }

        .toast { position: fixed; bottom: 20px; right: 20px; background: var(--text); color: var(--bg); padding: 10px 16px; border-radius: 10px; font-size: 13px; font-weight: 500; opacity: 0; transform: translateY(8px); transition: opacity 0.2s, transform 0.2s; pointer-events: none; z-index: 200; }
        .toast.show { opacity: 1; transform: translateY(0); }

        #uploadInput { display: none; }
    </style>
</head>
<body>
    <div id="authScreen" class="auth-box">
        <div class="logo-icon" style="width: 48px; height: 48px; border-radius: 14px; margin: 0 auto;">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                <path d="M4 13h4l1.5 3h5L16 13h4v6a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1v-6z" fill="#ffffff"/>
                <path d="M12 4v7m0 0l-3.5-3.5M12 11l3.5-3.5" stroke="#99f6e4" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
        </div>
        <h2>DropVault Web Access</h2>
        <p style="color: var(--text-muted); font-size: 14px;">Enter the 6-digit PIN shown on your Android device.</p>
        <input type="password" id="pinInput" inputmode="numeric" maxlength="6" placeholder="••••••" autocomplete="off" />
        <div class="auth-error" id="authError"></div>
        <button class="btn" style="width: 100%; justify-content: center;" onclick="login()">Unlock Inbox</button>
    </div>

    <div id="appScreen" class="container" style="display: none;">
        <header>
            <div class="logo">
                <span class="logo-icon" aria-hidden="true">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                        <path d="M4 13h4l1.5 3h5L16 13h4v6a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1v-6z" fill="#ffffff"/>
                        <path d="M12 4v7m0 0l-3.5-3.5M12 11l3.5-3.5" stroke="#99f6e4" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
                    </svg>
                </span>
                DropVault <span class="logo-badge">LAN</span>
            </div>
            <div class="header-actions">
                <span class="sync-label" id="lastSyncText"></span>
                <button class="btn btn-outline btn-sm" id="autoRefreshBtn" onclick="toggleAutoRefresh()" title="Toggle automatic AJAX refresh every 5 seconds">Auto: Off</button>
                <button class="btn btn-outline btn-sm" id="refreshBtn" onclick="refreshAll(true)">
                    <span id="refreshIcon" aria-hidden="true">&#x21bb;</span> Refresh
                </button>
                <button class="btn btn-outline btn-sm" onclick="logout()">Logout</button>
            </div>
        </header>

        <div class="dashboard-grid">
            <div class="card">
                <div class="card-title">Device Storage</div>
                <div class="card-value" id="deviceStorageText">—</div>
            </div>
            <div class="card">
                <div class="card-title">Inbox Usage</div>
                <div class="card-value" id="inboxStorageText">—</div>
            </div>
            <div class="card">
                <div class="card-title">Visible Items</div>
                <div class="card-value" id="itemCountText">0</div>
            </div>
        </div>

        <div class="dropzone" id="dropzone" onclick="document.getElementById('uploadInput').click()">
            <h3 style="font-size: 16px; margin-bottom: 4px;">Drop files here or click to upload</h3>
            <p style="color: var(--text-muted); font-size: 13px;">Images, audio, video, PDFs, documents, and general files</p>
            <input type="file" id="uploadInput" multiple onchange="handleFileUpload(this.files)" />
        </div>

        <div class="actions-bar">
            <div class="search-box">
                <input type="text" id="searchInput" placeholder="Search notes, links, and files..." oninput="debouncedFetch()" />
            </div>
            <div style="display: flex; gap: 8px;">
                <button class="btn" onclick="openNoteModal()">+ Note</button>
                <button class="btn btn-outline" onclick="openUrlModal()">+ Link</button>
            </div>
        </div>

        <div class="filter-chips" role="tablist" aria-label="Filter items by type">
            <button class="chip active" onclick="setFilter('', this)">All</button>
            <button class="chip" onclick="setFilter('TEXT', this)">Text</button>
            <button class="chip" onclick="setFilter('URL', this)">Links</button>
            <button class="chip" onclick="setFilter('IMAGE', this)">Images</button>
            <button class="chip" onclick="setFilter('AUDIO', this)">Audio</button>
            <button class="chip" onclick="setFilter('VIDEO', this)">Video</button>
            <button class="chip" onclick="setFilter('PDF', this)">PDF</button>
            <button class="chip" onclick="setFilter('FILE', this)">Files</button>
        </div>

        <div class="items-grid" id="itemsGrid"></div>
    </div>

    <!-- Note Modal -->
    <div class="modal" id="noteModal" role="dialog" aria-modal="true" aria-labelledby="noteModalTitle">
        <div class="modal-content">
            <h3 id="noteModalTitle">Add New Note</h3>
            <textarea id="noteContent" rows="6" placeholder="Type or paste note text..."></textarea>
            <div style="display: flex; justify-content: flex-end; gap: 8px;">
                <button class="btn btn-outline" onclick="closeModal('noteModal')">Cancel</button>
                <button class="btn" onclick="submitNote()">Save Note</button>
            </div>
        </div>
    </div>

    <!-- URL Modal -->
    <div class="modal" id="urlModal" role="dialog" aria-modal="true" aria-labelledby="urlModalTitle">
        <div class="modal-content">
            <h3 id="urlModalTitle">Add Link</h3>
            <input type="url" id="urlContent" placeholder="https://example.com" />
            <div style="display: flex; justify-content: flex-end; gap: 8px;">
                <button class="btn btn-outline" onclick="closeModal('urlModal')">Cancel</button>
                <button class="btn" onclick="submitUrl()">Save Link</button>
            </div>
        </div>
    </div>

    <div class="toast" id="toast" role="status" aria-live="polite"></div>

    <script>
        let currentFilter = '';
        let authToken = localStorage.getItem('inbox_token') || '';
        let autoRefreshTimer = null;
        let searchTimer = null;
        let toastTimer = null;
        let isRefreshing = false;

        window.onload = function() {
            document.getElementById('pinInput').addEventListener('keydown', e => {
                if (e.key === 'Enter') login();
            });
            document.getElementById('urlContent').addEventListener('keydown', e => {
                if (e.key === 'Enter') submitUrl();
            });
            document.addEventListener('visibilitychange', () => {
                if (!document.hidden && autoRefreshTimer && authToken) {
                    refreshAll(false);
                }
            });
            if (authToken) {
                checkAuthAndLoad();
            }
        };

        function showToast(message) {
            const el = document.getElementById('toast');
            el.textContent = message;
            el.classList.add('show');
            clearTimeout(toastTimer);
            toastTimer = setTimeout(() => el.classList.remove('show'), 2600);
        }

        function apiFetch(url, options = {}) {
            const headers = Object.assign({}, options.headers || {}, { 'X-Auth-Token': authToken });
            return fetch(url, Object.assign({}, options, { headers, credentials: 'same-origin' }));
        }

        function fileUrl(id, download) {
            const params = [];
            if (download) params.push('download=true');
            if (authToken) params.push('token=' + encodeURIComponent(authToken));
            return `/api/files/${'$'}{id}` + (params.length ? '?' + params.join('&') : '');
        }

        async function login() {
            const pin = document.getElementById('pinInput').value.trim();
            const errEl = document.getElementById('authError');
            errEl.textContent = '';
            if (!pin) {
                errEl.textContent = 'Enter the 6-digit PIN.';
                return;
            }
            try {
                const res = await fetch('/api/login', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    credentials: 'same-origin',
                    body: JSON.stringify({pin})
                });
                const data = await res.json();
                if (res.ok && data.status === 'ok') {
                    authToken = data.token;
                    localStorage.setItem('inbox_token', authToken);
                    document.getElementById('pinInput').value = '';
                    checkAuthAndLoad();
                } else {
                    errEl.textContent = data.message || 'Invalid PIN.';
                }
            } catch (_) {
                errEl.textContent = 'Unable to reach phone server.';
            }
        }

        async function logout() {
            stopAutoRefresh();
            if (authToken) {
                try {
                    await apiFetch('/api/logout', { method: 'POST' });
                } catch (_) {}
            }
            localStorage.removeItem('inbox_token');
            authToken = '';
            document.getElementById('authScreen').style.display = 'block';
            document.getElementById('appScreen').style.display = 'none';
        }

        async function checkAuthAndLoad() {
            try {
                const res = await apiFetch('/api/status');
                if (res.status === 401) {
                    await logout();
                    return;
                }
                document.getElementById('authScreen').style.display = 'none';
                document.getElementById('appScreen').style.display = 'block';
                await refreshAll(false);
            } catch (_) {
                showToast('Connection failed. Ensure server is active.');
            }
        }

        async function refreshAll(notify) {
            if (isRefreshing || !authToken) return;
            isRefreshing = true;
            const btn = document.getElementById('refreshBtn');
            const icon = document.getElementById('refreshIcon');
            btn.disabled = true;
            icon.classList.add('spin');
            try {
                const ok = await Promise.all([loadStats(), fetchItems()]);
                const now = new Date();
                document.getElementById('lastSyncText').textContent = 'Updated ' + now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
                if (notify && ok.every(Boolean)) showToast('Inbox refreshed');
            } finally {
                btn.disabled = false;
                icon.classList.remove('spin');
                isRefreshing = false;
            }
        }

        function toggleAutoRefresh() {
            const btn = document.getElementById('autoRefreshBtn');
            if (autoRefreshTimer) {
                stopAutoRefresh();
                showToast('Auto-refresh paused');
            } else {
                autoRefreshTimer = setInterval(() => {
                    if (!document.hidden && authToken) refreshAll(false);
                }, 5000);
                btn.textContent = 'Auto: On';
                btn.classList.add('active');
                refreshAll(false);
                showToast('Auto-refresh enabled (every 5s)');
            }
        }

        function stopAutoRefresh() {
            if (autoRefreshTimer) {
                clearInterval(autoRefreshTimer);
                autoRefreshTimer = null;
            }
            const btn = document.getElementById('autoRefreshBtn');
            if (btn) {
                btn.textContent = 'Auto: Off';
                btn.classList.remove('active');
            }
        }

        async function loadStats() {
            try {
                const storageRes = await apiFetch('/api/storage');
                if (storageRes.status === 401) {
                    await logout();
                    return false;
                }
                if (storageRes.ok) {
                    const s = await storageRes.json();
                    document.getElementById('deviceStorageText').textContent = `${'$'}{formatBytes(s.usedBytes)} / ${'$'}{formatBytes(s.totalBytes)}`;
                    document.getElementById('inboxStorageText').textContent = formatBytes(s.inboxSize || 0);
                }
                return true;
            } catch (_) {
                return false;
            }
        }

        function debouncedFetch() {
            clearTimeout(searchTimer);
            searchTimer = setTimeout(() => fetchItems(), 180);
        }

        async function fetchItems() {
            try {
                const q = document.getElementById('searchInput').value;
                let url = `/api/items?q=${'$'}{encodeURIComponent(q)}`;
                if (currentFilter) url += `&type=${'$'}{encodeURIComponent(currentFilter)}`;

                const res = await apiFetch(url);
                if (res.status === 401) {
                    await logout();
                    return false;
                }
                if (!res.ok) return false;
                const items = await res.json();
                document.getElementById('itemCountText').textContent = items.length;
                renderItems(items);
                return true;
            } catch (_) {
                showToast('Failed to refresh items');
                return false;
            }
        }

        function setFilter(type, el) {
            currentFilter = type;
            document.querySelectorAll('.chip').forEach(c => c.classList.remove('active'));
            el.classList.add('active');
            fetchItems();
        }

        function renderItems(items) {
            const grid = document.getElementById('itemsGrid');
            if (!items || items.length === 0) {
                grid.innerHTML = `<div class="empty-state">No matching items in inbox</div>`;
                return;
            }

            grid.innerHTML = items.map(item => {
                const safeTitle = escapeHtml(item.title);
                let contentHtml = '';
                if (item.hasFile && item.type === 'IMAGE') {
                    contentHtml = `<img src="${'$'}{fileUrl(item.id, false)}" class="preview-media" alt="${'$'}{safeTitle}" loading="lazy" />`;
                } else if (item.hasFile && item.type === 'AUDIO') {
                    contentHtml = `<audio controls preload="none" src="${'$'}{fileUrl(item.id, false)}"></audio>`;
                } else if (item.hasFile && item.type === 'VIDEO') {
                    contentHtml = `<video controls preload="metadata" src="${'$'}{fileUrl(item.id, false)}"></video>`;
                } else if (item.type === 'TEXT') {
                    contentHtml = `<p style="font-size: 14px; color: var(--text-muted); line-height: 1.45; margin-top: 6px; white-space: pre-wrap; word-break: break-word;">${'$'}{escapeHtml(item.text)}</p>`;
                } else if (item.type === 'URL') {
                    const href = safeHttpUrl(item.url);
                    contentHtml = href
                        ? `<a href="${'$'}{escapeHtml(href)}" target="_blank" rel="noopener noreferrer" style="color: var(--primary); word-break: break-all; display: inline-block; margin-top: 6px; font-size: 14px;">${'$'}{escapeHtml(href)}</a>`
                        : `<span style="color: var(--text-muted); font-size: 13px;">${'$'}{escapeHtml(item.url)}</span>`;
                }

                const sizeLabel = item.fileSize > 0 ? ' • ' + formatBytes(item.fileSize) : '';
                const downloadBtn = item.hasFile
                    ? `<a class="btn btn-outline btn-sm" href="${'$'}{fileUrl(item.id, true)}" download>Download</a>`
                    : '';

                return `
                    <article class="item-card">
                        <div>
                            <span class="item-type">${'$'}{escapeHtml(item.type)}</span>
                            <div class="item-title">${'$'}{safeTitle}</div>
                            ${'$'}{contentHtml}
                        </div>
                        <div class="item-meta">
                            <span>${'$'}{formatDate(item.createdAt)}${'$'}{sizeLabel}</span>
                            <div class="item-actions">
                                ${'$'}{downloadBtn}
                                <button class="btn btn-danger btn-sm" onclick="deleteItem(${'$'}{Number(item.id)})">Delete</button>
                            </div>
                        </div>
                    </article>
                `;
            }).join('');
        }

        async function handleFileUpload(files) {
            if (!files || files.length === 0) return;
            let count = 0;
            for (const file of files) {
                const formData = new FormData();
                formData.append('file', file);
                try {
                    const res = await apiFetch('/api/upload', { method: 'POST', body: formData });
                    if (res.ok) count++;
                } catch (_) {}
            }
            document.getElementById('uploadInput').value = '';
            showToast(count > 0 ? `Uploaded ${'$'}{count} file(s)` : 'Upload failed');
            await refreshAll(false);
        }

        async function deleteItem(id) {
            if (!confirm('Delete this inbox item?')) return;
            try {
                const res = await apiFetch(`/api/items/${'$'}{id}`, { method: 'DELETE' });
                if (res.ok) {
                    showToast('Item deleted');
                    await refreshAll(false);
                } else {
                    showToast('Delete failed');
                }
            } catch (_) {
                showToast('Network error while deleting');
            }
        }

        function openNoteModal() {
            document.getElementById('noteModal').classList.add('active');
            setTimeout(() => document.getElementById('noteContent').focus(), 50);
        }
        function openUrlModal() {
            document.getElementById('urlModal').classList.add('active');
            setTimeout(() => document.getElementById('urlContent').focus(), 50);
        }
        function closeModal(id) { document.getElementById(id).classList.remove('active'); }

        async function submitNote() {
            const text = document.getElementById('noteContent').value.trim();
            if (!text) return;
            const res = await apiFetch('/api/items/text', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({text})
            });
            if (res.ok) {
                closeModal('noteModal');
                document.getElementById('noteContent').value = '';
                showToast('Note saved');
                await refreshAll(false);
            } else {
                showToast('Could not save note');
            }
        }

        async function submitUrl() {
            const url = document.getElementById('urlContent').value.trim();
            if (!url) return;
            const res = await apiFetch('/api/items/url', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({url})
            });
            if (res.ok) {
                closeModal('urlModal');
                document.getElementById('urlContent').value = '';
                showToast('Link saved');
                await refreshAll(false);
            } else {
                const err = await res.json().catch(() => ({}));
                showToast(err.error || 'Enter a valid http:// or https:// URL');
            }
        }

        const dropzone = document.getElementById('dropzone');
        ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
            dropzone.addEventListener(eventName, e => { e.preventDefault(); e.stopPropagation(); });
        });
        ['dragenter', 'dragover'].forEach(eventName => {
            dropzone.addEventListener(eventName, () => dropzone.classList.add('dragover'));
        });
        ['dragleave', 'drop'].forEach(eventName => {
            dropzone.addEventListener(eventName, () => dropzone.classList.remove('dragover'));
        });
        dropzone.addEventListener('drop', e => handleFileUpload(e.dataTransfer.files));

        function formatBytes(bytes) {
            if (!bytes || bytes === 0) return '0 B';
            const k = 1024, sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
            const i = Math.floor(Math.log(bytes) / Math.log(k));
            return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
        }

        function formatDate(timestamp) {
            return new Date(timestamp).toLocaleString();
        }

        function escapeHtml(str) {
            return String(str || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');
        }

        function safeHttpUrl(url) {
            try {
                const parsed = new URL(url);
                return (parsed.protocol === 'http:' || parsed.protocol === 'https:') ? parsed.href : '';
            } catch (_) {
                return '';
            }
        }
    </script>
</body>
</html>
    """.trimIndent()
}

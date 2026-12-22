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
        .item-actions { display: flex; gap: 6px; flex-wrap: wrap; }
        .item-badge-row { display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
        .folder-badge { font-size: 11px; font-weight: 600; padding: 3px 8px; border-radius: 6px; background: var(--surface-alt); color: var(--text-muted); border: 1px solid var(--border); }

        .folders-bar { display: flex; align-items: center; gap: 8px; overflow-x: auto; padding: 4px 0 12px; margin-bottom: 8px; }
        .folder-pill { background: var(--surface); border: 1px solid var(--border); color: var(--text); padding: 7px 12px; border-radius: 10px; font-size: 13px; font-weight: 600; cursor: pointer; white-space: nowrap; display: inline-flex; align-items: center; gap: 6px; }
        .folder-pill.active { background: var(--primary-soft); border-color: var(--primary); color: var(--primary-ink); }
        .folder-count { font-size: 11px; opacity: 0.75; padding: 1px 6px; border-radius: 999px; background: var(--surface-alt); }
        .folder-pill.active .folder-count { background: var(--surface); color: var(--primary-ink); opacity: 1; }

        .view-toggle { display: inline-flex; background: var(--surface); border: 1px solid var(--border); border-radius: 10px; padding: 3px; gap: 2px; }
        .view-btn { background: transparent; border: none; color: var(--text-muted); padding: 6px 12px; border-radius: 7px; font-size: 13px; font-weight: 600; cursor: pointer; }
        .view-btn.active { background: var(--primary); color: #042f2e; }
        @media (prefers-color-scheme: light) { .view-btn.active { color: #ffffff; } }

        .chat-shell { display: none; background: var(--surface); border: 1px solid var(--border); border-radius: 18px; overflow: hidden; flex-direction: column; height: min(70vh, 660px); min-height: 420px; }
        .chat-shell.active { display: flex; }
        .chat-header { padding: 12px 16px; border-bottom: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; gap: 8px; background: var(--surface-alt); }
        .chat-header-title { font-size: 14px; font-weight: 700; }
        .chat-header-sub { font-size: 12px; color: var(--text-muted); }
        .chat-messages { flex: 1; overflow-y: auto; padding: 16px; display: flex; flex-direction: column; gap: 10px; background: var(--bg); }
        .chat-row { display: flex; flex-direction: column; max-width: min(82%, 560px); }
        .chat-row.from-web { align-self: flex-end; align-items: flex-end; }
        .chat-row.from-device { align-self: flex-start; align-items: flex-start; }
        .chat-bubble { background: var(--surface); border: 1px solid var(--border); border-radius: 14px; padding: 10px 13px; width: fit-content; max-width: 100%; word-break: break-word; }
        .chat-row.from-web .chat-bubble { background: var(--primary-soft); border-color: var(--primary); border-bottom-right-radius: 4px; }
        .chat-row.from-device .chat-bubble { border-bottom-left-radius: 4px; }
        .chat-source { font-size: 11px; color: var(--text-muted); margin-bottom: 3px; font-weight: 600; }
        .chat-text { font-size: 14px; line-height: 1.45; white-space: pre-wrap; color: var(--text); }
        .chat-meta { display: flex; gap: 8px; align-items: center; font-size: 11px; color: var(--text-muted); margin-top: 4px; flex-wrap: wrap; }
        .chat-link-btn { background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 11px; text-decoration: underline; padding: 0; }
        .chat-link-btn.danger { color: var(--danger); }
        .chat-composer { border-top: 1px solid var(--border); padding: 10px 12px; background: var(--surface); display: flex; gap: 8px; align-items: flex-end; }
        .chat-composer textarea { flex: 1; resize: none; min-height: 40px; max-height: 120px; padding: 9px 12px; border-radius: 10px; border: 1px solid var(--border); background: var(--surface-alt); color: var(--text); font-size: 14px; line-height: 1.35; }
        .chat-empty { margin: auto; text-align: center; color: var(--text-muted); font-size: 14px; padding: 24px; }

        .move-list { display: flex; flex-direction: column; gap: 6px; max-height: 260px; overflow-y: auto; margin: 10px 0 14px; }
        .move-option { width: 100%; text-align: left; padding: 10px 12px; border-radius: 10px; border: 1px solid var(--border); background: var(--surface-alt); color: var(--text); font-size: 14px; font-weight: 500; cursor: pointer; display: flex; justify-content: space-between; align-items: center; }
        .move-option:hover { border-color: var(--primary); background: var(--primary-soft); }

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

        <div class="folders-bar" id="foldersBar" aria-label="Folders"></div>

        <div class="dropzone" id="dropzone" onclick="document.getElementById('uploadInput').click()">
            <h3 style="font-size: 16px; margin-bottom: 4px;" id="dropzoneTitle">Drop files here or click to upload</h3>
            <p style="color: var(--text-muted); font-size: 13px;">Images, audio, video, PDFs, documents, and general files</p>
            <input type="file" id="uploadInput" multiple onchange="handleFileUpload(this.files)" />
        </div>

        <div class="actions-bar">
            <div class="search-box">
                <input type="text" id="searchInput" placeholder="Search notes, links, and files..." oninput="debouncedFetch()" />
            </div>
            <div style="display: flex; gap: 8px; flex-wrap: wrap; align-items: center;">
                <div class="view-toggle" role="group" aria-label="View mode">
                    <button class="view-btn active" id="cardsViewBtn" onclick="setViewMode('cards')">Cards</button>
                    <button class="view-btn" id="chatViewBtn" onclick="setViewMode('chat')">Chat</button>
                </div>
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

        <section class="chat-shell" id="chatShell" aria-label="Folder chat">
            <div class="chat-header">
                <div>
                    <div class="chat-header-title" id="chatFolderTitle">All Items</div>
                    <div class="chat-header-sub" id="chatFolderSub">Send notes, links, or files between browser and phone</div>
                </div>
                <span class="folder-badge" id="chatCountBadge">0 messages</span>
            </div>
            <div class="chat-messages" id="chatMessages"></div>
            <div class="chat-composer">
                <button class="btn btn-outline btn-sm" type="button" title="Attach files" onclick="document.getElementById('uploadInput').click()" style="min-height: 40px;">Attach</button>
                <textarea id="chatInput" rows="1" placeholder="Type a message or paste a link... (Enter to send)"></textarea>
                <button class="btn" type="button" id="chatSendBtn" onclick="sendChatMessage()" style="min-height: 40px;">Send</button>
            </div>
        </section>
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

    <!-- New Folder Modal -->
    <div class="modal" id="folderModal" role="dialog" aria-modal="true" aria-labelledby="folderModalTitle">
        <div class="modal-content">
            <h3 id="folderModalTitle">Create Folder</h3>
            <input type="text" id="folderNameInput" maxlength="100" placeholder="Folder name (e.g. Work, Receipts)" />
            <div style="display: flex; justify-content: flex-end; gap: 8px;">
                <button class="btn btn-outline" onclick="closeModal('folderModal')">Cancel</button>
                <button class="btn" onclick="submitFolder()">Create</button>
            </div>
        </div>
    </div>

    <!-- Move Item Modal -->
    <div class="modal" id="moveModal" role="dialog" aria-modal="true" aria-labelledby="moveModalTitle">
        <div class="modal-content">
            <h3 id="moveModalTitle">Move to Folder</h3>
            <div class="move-list" id="moveOptions"></div>
            <div style="display: flex; justify-content: flex-end; gap: 8px;">
                <button class="btn btn-outline" onclick="closeModal('moveModal')">Cancel</button>
            </div>
        </div>
    </div>

    <div class="toast" id="toast" role="status" aria-live="polite"></div>

    <script>
        let currentFilter = '';
        let currentFolder = 'all'; // 'all' | 'none' | '<folderId>'
        let currentViewMode = localStorage.getItem('dropvault_view_mode') === 'chat' ? 'chat' : 'cards';
        let foldersState = [];
        let folderCounts = { total: 0, unfiled: 0 };
        let lastItems = [];
        let moveTargetItemId = null;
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
            document.getElementById('folderNameInput').addEventListener('keydown', e => {
                if (e.key === 'Enter') submitFolder();
            });
            document.getElementById('chatInput').addEventListener('keydown', e => {
                if (e.key === 'Enter' && !e.shiftKey) {
                    e.preventDefault();
                    sendChatMessage();
                }
            });
            document.addEventListener('visibilitychange', () => {
                if (!document.hidden && autoRefreshTimer && authToken) {
                    refreshAll(false);
                }
            });
            applyViewModeUI();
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
                const ok = await Promise.all([loadStats(), loadFolders(), fetchItems()]);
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

        function activeFolderName() {
            if (currentFolder === 'all') return 'All Items';
            if (currentFolder === 'none') return 'Inbox (Unfiled)';
            const found = foldersState.find(f => String(f.id) === String(currentFolder));
            return found ? found.name : 'Folder';
        }

        function folderNameById(id) {
            if (id === null || id === undefined) return '';
            const found = foldersState.find(f => String(f.id) === String(id));
            return found ? found.name : '';
        }

        function activeFolderPayloadValue() {
            return (currentFolder === 'all' || currentFolder === 'none') ? null : Number(currentFolder);
        }

        async function loadFolders() {
            try {
                const res = await apiFetch('/api/folders');
                if (res.status === 401) {
                    await logout();
                    return false;
                }
                if (!res.ok) return false;
                const data = await res.json();
                foldersState = data.folders || [];
                folderCounts = { total: data.totalCount || 0, unfiled: data.unfiledCount || 0 };
                if (currentFolder !== 'all' && currentFolder !== 'none' && !foldersState.some(f => String(f.id) === String(currentFolder))) {
                    currentFolder = 'all';
                }
                renderFoldersBar();
                updateFolderContextHeaders();
                return true;
            } catch (_) {
                return false;
            }
        }

        function renderFoldersBar() {
            const bar = document.getElementById('foldersBar');
            const pills = [
                `<button class="folder-pill ${'$'}{currentFolder === 'all' ? 'active' : ''}" onclick="selectFolder('all')">All Items <span class="folder-count">${'$'}{folderCounts.total}</span></button>`,
                `<button class="folder-pill ${'$'}{currentFolder === 'none' ? 'active' : ''}" onclick="selectFolder('none')">Inbox <span class="folder-count">${'$'}{folderCounts.unfiled}</span></button>`
            ];
            foldersState.forEach(f => {
                const active = String(currentFolder) === String(f.id) ? 'active' : '';
                pills.push(`<button class="folder-pill ${'$'}{active}" onclick="selectFolder('${'$'}{Number(f.id)}')">${'$'}{escapeHtml(f.name)} <span class="folder-count">${'$'}{Number(f.count || 0)}</span></button>`);
            });
            pills.push(`<button class="folder-pill" onclick="openFolderModal()">+ Folder</button>`);
            bar.innerHTML = pills.join('');
        }

        function updateFolderContextHeaders() {
            const name = activeFolderName();
            const isScoped = currentFolder !== 'all' && currentFolder !== 'none';
            document.getElementById('dropzoneTitle').textContent = isScoped
                ? `Drop files here to upload into ${'$'}{name}`
                : 'Drop files here or click to upload';
            document.getElementById('chatFolderTitle').textContent = name;
            document.getElementById('chatFolderSub').textContent = isScoped
                ? `Folder chat — new messages & files save directly into ${'$'}{name}`
                : 'Send notes, links, or files between browser and phone';
            document.getElementById('noteModalTitle').textContent = isScoped ? `Add Note to ${'$'}{name}` : 'Add New Note';
            document.getElementById('urlModalTitle').textContent = isScoped ? `Add Link to ${'$'}{name}` : 'Add Link';
        }

        function selectFolder(folderKey) {
            currentFolder = folderKey;
            renderFoldersBar();
            updateFolderContextHeaders();
            fetchItems(true);
        }

        function setViewMode(mode) {
            currentViewMode = mode === 'chat' ? 'chat' : 'cards';
            localStorage.setItem('dropvault_view_mode', currentViewMode);
            applyViewModeUI();
            renderCurrentView(lastItems, true);
        }

        function applyViewModeUI() {
            const isChat = currentViewMode === 'chat';
            document.getElementById('cardsViewBtn').classList.toggle('active', !isChat);
            document.getElementById('chatViewBtn').classList.toggle('active', isChat);
            document.getElementById('itemsGrid').style.display = isChat ? 'none' : 'grid';
            document.getElementById('dropzone').style.display = isChat ? 'none' : 'block';
            document.getElementById('chatShell').classList.toggle('active', isChat);
        }

        function debouncedFetch() {
            clearTimeout(searchTimer);
            searchTimer = setTimeout(() => fetchItems(false), 180);
        }

        async function fetchItems(forceScrollBottom = false) {
            try {
                const q = document.getElementById('searchInput').value;
                let url = `/api/items?q=${'$'}{encodeURIComponent(q)}`;
                if (currentFilter) url += `&type=${'$'}{encodeURIComponent(currentFilter)}`;
                if (currentFolder && currentFolder !== 'all') url += `&folderId=${'$'}{encodeURIComponent(currentFolder)}`;

                const res = await apiFetch(url);
                if (res.status === 401) {
                    await logout();
                    return false;
                }
                if (!res.ok) return false;
                const items = await res.json();
                lastItems = items;
                document.getElementById('itemCountText').textContent = items.length;
                renderCurrentView(items, forceScrollBottom);
                return true;
            } catch (_) {
                showToast('Failed to refresh items');
                return false;
            }
        }

        function renderCurrentView(items, forceScrollBottom) {
            if (currentViewMode === 'chat') {
                renderChat(items, forceScrollBottom);
            } else {
                renderItems(items);
            }
        }

        function setFilter(type, el) {
            currentFilter = type;
            document.querySelectorAll('.chip').forEach(c => c.classList.remove('active'));
            el.classList.add('active');
            fetchItems(false);
        }

        function buildItemBodyHtml(item) {
            const safeTitle = escapeHtml(item.title);
            if (item.hasFile && item.type === 'IMAGE') {
                return `<img src="${'$'}{fileUrl(item.id, false)}" class="preview-media" alt="${'$'}{safeTitle}" loading="lazy" />`;
            } else if (item.hasFile && item.type === 'AUDIO') {
                return `<audio controls preload="none" src="${'$'}{fileUrl(item.id, false)}"></audio>`;
            } else if (item.hasFile && item.type === 'VIDEO') {
                return `<video controls preload="metadata" src="${'$'}{fileUrl(item.id, false)}"></video>`;
            } else if (item.type === 'TEXT') {
                return `<p class="chat-text" style="margin-top: 4px;">${'$'}{escapeHtml(item.text)}</p>`;
            } else if (item.type === 'URL') {
                const href = safeHttpUrl(item.url);
                return href
                    ? `<a href="${'$'}{escapeHtml(href)}" target="_blank" rel="noopener noreferrer" style="color: var(--primary); word-break: break-all; display: inline-block; margin-top: 4px; font-size: 14px;">${'$'}{escapeHtml(href)}</a>`
                    : `<span style="color: var(--text-muted); font-size: 13px;">${'$'}{escapeHtml(item.url)}</span>`;
            }
            return '';
        }

        function renderItems(items) {
            const grid = document.getElementById('itemsGrid');
            if (!items || items.length === 0) {
                grid.innerHTML = `<div class="empty-state">No matching items in ${'$'}{escapeHtml(activeFolderName())}</div>`;
                return;
            }

            grid.innerHTML = items.map(item => {
                const safeTitle = escapeHtml(item.title);
                const contentHtml = buildItemBodyHtml(item);
                const sizeLabel = item.fileSize > 0 ? ' • ' + formatBytes(item.fileSize) : '';
                const fName = currentFolder === 'all' ? folderNameById(item.folderId) : '';
                const folderBadge = fName ? `<span class="folder-badge">${'$'}{escapeHtml(fName)}</span>` : '';
                const downloadBtn = item.hasFile
                    ? `<a class="btn btn-outline btn-sm" href="${'$'}{fileUrl(item.id, true)}" download>Download</a>`
                    : '';

                return `
                    <article class="item-card">
                        <div>
                            <div class="item-badge-row">
                                <span class="item-type">${'$'}{escapeHtml(item.type)}</span>
                                ${'$'}{folderBadge}
                            </div>
                            <div class="item-title">${'$'}{safeTitle}</div>
                            ${'$'}{contentHtml}
                        </div>
                        <div class="item-meta">
                            <span>${'$'}{formatDate(item.createdAt)}${'$'}{sizeLabel}</span>
                            <div class="item-actions">
                                ${'$'}{downloadBtn}
                                <button class="btn btn-outline btn-sm" onclick="openMoveModal(${'$'}{Number(item.id)})">Move</button>
                                <button class="btn btn-danger btn-sm" onclick="deleteItem(${'$'}{Number(item.id)})">Delete</button>
                            </div>
                        </div>
                    </article>
                `;
            }).join('');
        }

        function renderChat(items, forceScrollBottom) {
            const container = document.getElementById('chatMessages');
            const badge = document.getElementById('chatCountBadge');
            const total = items ? items.length : 0;
            badge.textContent = total === 1 ? '1 message' : `${'$'}{total} messages`;

            const nearBottom = (container.scrollHeight - container.scrollTop - container.clientHeight) < 80;
            if (!items || items.length === 0) {
                container.innerHTML = `<div class="chat-empty">No messages in ${'$'}{escapeHtml(activeFolderName())} yet. Type below or attach a file to start chatting.</div>`;
                return;
            }

            // Show oldest first at top and newest at bottom like a chat thread
            const ordered = items.slice().sort((a, b) => (a.createdAt || 0) - (b.createdAt || 0));
            container.innerHTML = ordered.map(item => {
                const src = String(item.sourceApp || '');
                const fromWeb = src === 'Web Access' || src === 'Web Upload';
                const rowClass = fromWeb ? 'from-web' : 'from-device';
                const senderLabel = fromWeb ? 'Browser' : (src || 'Phone');
                const fName = currentFolder === 'all' ? folderNameById(item.folderId) : '';
                const folderTag = fName ? ` • ${'$'}{escapeHtml(fName)}` : '';
                const sizeLabel = item.fileSize > 0 ? ' • ' + formatBytes(item.fileSize) : '';
                const showTitle = item.type !== 'TEXT' && item.type !== 'URL';
                const bodyHtml = buildItemBodyHtml(item);
                const downloadLink = item.hasFile
                    ? `<a class="chat-link-btn" href="${'$'}{fileUrl(item.id, true)}" download>Download</a>`
                    : '';

                return `
                    <div class="chat-row ${'$'}{rowClass}">
                        <div class="chat-source">${'$'}{escapeHtml(senderLabel)}${'$'}{folderTag}</div>
                        <div class="chat-bubble">
                            ${'$'}{showTitle ? `<div style="font-weight: 600; font-size: 14px; margin-bottom: 2px;">${'$'}{escapeHtml(item.title)}</div>` : ''}
                            ${'$'}{bodyHtml}
                            <div class="chat-meta">
                                <span>${'$'}{formatDate(item.createdAt)}${'$'}{sizeLabel}</span>
                                ${'$'}{downloadLink}
                                <button class="chat-link-btn" onclick="openMoveModal(${'$'}{Number(item.id)})">Move</button>
                                <button class="chat-link-btn danger" onclick="deleteItem(${'$'}{Number(item.id)})">Delete</button>
                            </div>
                        </div>
                    </div>
                `;
            }).join('');

            if (forceScrollBottom || nearBottom) {
                container.scrollTop = container.scrollHeight;
            }
        }

        async function sendChatMessage() {
            const input = document.getElementById('chatInput');
            const text = input.value.trim();
            if (!text) return;
            const btn = document.getElementById('chatSendBtn');
            btn.disabled = true;
            try {
                const isUrl = /^https?:\/\/\S+$/i.test(text);
                const endpoint = isUrl ? '/api/items/url' : '/api/items/text';
                const payload = isUrl
                    ? { url: text, folderId: activeFolderPayloadValue() }
                    : { text: text, folderId: activeFolderPayloadValue() };
                const res = await apiFetch(endpoint, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                if (res.ok) {
                    input.value = '';
                    await Promise.all([loadFolders(), fetchItems(true)]);
                } else {
                    const err = await res.json().catch(() => ({}));
                    showToast(err.error || 'Could not send message');
                }
            } catch (_) {
                showToast('Network error while sending');
            } finally {
                btn.disabled = false;
                input.focus();
            }
        }

        async function handleFileUpload(files) {
            if (!files || files.length === 0) return;
            const fid = activeFolderPayloadValue();
            const uploadUrl = fid ? `/api/upload?folderId=${'$'}{encodeURIComponent(fid)}` : '/api/upload';
            let count = 0;
            for (const file of files) {
                const formData = new FormData();
                formData.append('file', file);
                try {
                    const res = await apiFetch(uploadUrl, { method: 'POST', body: formData });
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
        function openFolderModal() {
            document.getElementById('folderModal').classList.add('active');
            setTimeout(() => document.getElementById('folderNameInput').focus(), 50);
        }
        function openMoveModal(itemId) {
            moveTargetItemId = itemId;
            const item = lastItems.find(i => Number(i.id) === Number(itemId));
            const curFid = item ? item.folderId : null;
            const opts = [`<button class="move-option" onclick="submitMove(null)"><span>Inbox (No Folder)</span><span>${'$'}{curFid == null ? 'Current' : ''}</span></button>`];
            foldersState.forEach(f => {
                const isCur = curFid != null && String(curFid) === String(f.id);
                opts.push(`<button class="move-option" onclick="submitMove(${'$'}{Number(f.id)})"><span>${'$'}{escapeHtml(f.name)}</span><span>${'$'}{isCur ? 'Current' : ''}</span></button>`);
            });
            document.getElementById('moveOptions').innerHTML = opts.join('');
            document.getElementById('moveModal').classList.add('active');
        }
        function closeModal(id) { document.getElementById(id).classList.remove('active'); }

        async function submitFolder() {
            const name = document.getElementById('folderNameInput').value.trim();
            if (!name) return;
            const res = await apiFetch('/api/folders', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name })
            });
            if (res.ok) {
                const created = await res.json();
                closeModal('folderModal');
                document.getElementById('folderNameInput').value = '';
                currentFolder = String(created.id);
                showToast(`Created folder "${'$'}{created.name}"`);
                await Promise.all([loadFolders(), fetchItems(true)]);
            } else {
                const err = await res.json().catch(() => ({}));
                showToast(err.error || 'Could not create folder');
            }
        }

        async function submitMove(folderId) {
            if (!moveTargetItemId) return;
            const res = await apiFetch(`/api/items/${'$'}{moveTargetItemId}/move`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ folderId: folderId })
            });
            if (res.ok) {
                closeModal('moveModal');
                showToast(folderId ? `Moved to ${'$'}{folderNameById(folderId) || 'folder'}` : 'Moved to Inbox');
                moveTargetItemId = null;
                await Promise.all([loadFolders(), fetchItems(false)]);
            } else {
                const err = await res.json().catch(() => ({}));
                showToast(err.error || 'Could not move item');
            }
        }

        async function submitNote() {
            const text = document.getElementById('noteContent').value.trim();
            if (!text) return;
            const res = await apiFetch('/api/items/text', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ text, folderId: activeFolderPayloadValue() })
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
                body: JSON.stringify({ url, folderId: activeFolderPayloadValue() })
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

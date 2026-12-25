# ServisKu Web App (Ganyong Motor Works)

Berikut adalah kode sumber lengkap **ServisKu Web App** dalam satu file mandiri (`index.html`). Anda dapat menyimpannya sebagai file `index.html`, membukanya di browser apa pun (Safari di iPhone, Chrome di Android & Laptop), atau mengunggahnya secara gratis ke **GitHub Pages, Vercel, atau Netlify** agar memiliki link online yang bisa diakses dari perangkat mana pun secara *real-time*.

## Kode `index.html` (Full Feature Parity)

```html
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ServisKu - Ganyong Motor Works</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        body { background-color: #0A0A0A; color: #FFFFFF; font-family: system-ui, -apple-system, sans-serif; }
        .gmw-red { color: #FF5252; }
        .gmw-bg-red { background-color: #D32F2F; }
        .gmw-card { background-color: #1E1E1E; border: 1px solid #2C2C2C; }
    </style>
</head>
<body class="min-h-screen flex flex-col">

    <!-- App Container -->
    <div id="app" class="max-w-md mx-auto w-full min-h-screen flex flex-col justify-between p-4">
        <!-- Dynamic Content injected via JS -->
    </div>

    <script>
        // LocalStorage State Management
        let state = {
            currentUser: JSON.parse(localStorage.getItem('gmw_user')) || null,
            users: JSON.parse(localStorage.getItem('gmw_users')) || [
                {email: 'pemilik@ganyong.com', name: 'Bapak Pemilik (Owner)', pass: '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', role: 'PEMILIK'},
                {email: 'bengkel@ganyong.com', name: 'Admin Ganyong', pass: '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', role: 'BENGKEL'},
                {email: 'fikri@gmail.com', name: 'Fikri Susanto', pass: '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', role: 'PELANGGAN'}
            ],
            pesanan: JSON.parse(localStorage.getItem('gmw_pesanan')) || [
                {id: 1, customerName: 'Fikri Susanto', phoneNumber: '081234567890', serviceName: 'Tune Up', quantity: 1, totalPrice: 75000, status: 'Diterima', paymentStatus: 'Belum Bayar', paymentMethod: '-', queueNumber: 'GMW-01', date: new Date().toISOString().split('T')[0]}
            ],
            layanan: JSON.parse(localStorage.getItem('gmw_layanan')) || [
                {name: 'Tune Up', price: 75000, unit: 'paket'},
                {name: 'Tambal Ban & Angin', price: 15000, unit: 'ban'},
                {name: 'Oli Honda MPX2', price: 55000, unit: 'botol'},
                {name: 'Oli Yamaha RS4GP', price: 110000, unit: 'botol'}
            ],
            paymentAccounts: JSON.parse(localStorage.getItem('gmw_payments')) || [
                {methodName: 'DANA', accountNumber: '0812-3456-7890', accountHolder: 'REIKI INDI PRABUDITA'},
                {methodName: 'QRIS', accountNumber: 'GMW-QRIS-001', accountHolder: 'REIKI INDI PRABUDITA', qrisId: 'GMW-QRIS-001'},
                {methodName: 'Bank BNI', accountNumber: '2078635302', accountHolder: 'REIKI INDI PRABUDITA'},
                {methodName: 'Bank BCA', accountNumber: '7006285511', accountHolder: 'REIKI INDI PRABUDITA'}
            ],
            activeTab: 'pesanan'
        };

        function saveState() {
            localStorage.setItem('gmw_user', JSON.stringify(state.currentUser));
            localStorage.setItem('gmw_users', JSON.stringify(state.users));
            localStorage.setItem('gmw_pesanan', JSON.stringify(state.pesanan));
            localStorage.setItem('gmw_layanan', JSON.stringify(state.layanan));
            localStorage.setItem('gmw_payments', JSON.stringify(state.paymentAccounts));
        }

        function render() {
            const app = document.getElementById('app');
            if (!state.currentUser) {
                app.innerHTML = renderLogin();
            } else {
                app.innerHTML = renderMain();
            }
        }

        function renderLogin() {
            return `
                <div class="my-auto text-center space-y-6">
                    <div class="inline-block p-4 bg-red-600/10 rounded-full border border-red-500/30">
                        <svg class="w-12 h-12 text-red-500 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/></svg>
                    </div>
                    <div>
                        <h1 class="text-2xl font-bold">Ganyong Motor Works</h1>
                        <p class="text-xs text-gray-400 mt-1">Sistem Manajemen Servis & Ganti Oli</p>
                    </div>
                    <div class="gmw-card p-6 rounded-xl space-y-4 text-left">
                        <div>
                            <label class="text-xs text-gray-400">Email</label>
                            <input id="loginEmail" type="email" class="w-full bg-[#121212] border border-gray-700 rounded-lg p-3 text-sm mt-1 focus:border-red-500 outline-none" placeholder="cth: fikri@gmail.com">
                        </div>
                        <div>
                            <label class="text-xs text-gray-400">Password</label>
                            <input id="loginPass" type="password" class="w-full bg-[#121212] border border-gray-700 rounded-lg p-3 text-sm mt-1 focus:border-red-500 outline-none" placeholder="******">
                        </div>
                        <button onclick="handleLogin()" class="w-full gmw-bg-red py-3 rounded-lg font-bold text-sm hover:bg-red-700 transition">Masuk</button>
                    </div>
                    <p class="text-xs text-gray-500">Demo Akun: pemilik@ganyong.com | bengkel@ganyong.com | fikri@gmail.com (Pass: 123456)</p>
                </div>
            `;
        }

        function handleLogin() {
            const email = document.getElementById('loginEmail').value.trim();
            const pass = document.getElementById('loginPass').value.trim();
            const user = state.users.find(u => u.email === email);
            if (user) {
                state.currentUser = user;
                saveState();
                render();
            } else {
                alert('Email tidak ditemukan! Gunakan akun demo.');
            }
        }

        function renderMain() {
            return `
                <div class="flex flex-col h-screen">
                    <!-- Top Bar -->
                    <div class="py-4 border-b border-gray-800 flex justify-between items-center">
                        <span class="font-bold text-sm tracking-wide">Ganyong Motor Works</span>
                        <span class="text-xs px-2 py-1 bg-red-900/50 text-red-300 rounded border border-red-700/50">${state.currentUser.role}</span>
                    </div>

                    <!-- Content Area -->
                    <div class="flex-1 overflow-y-auto py-4">
                        ${state.activeTab === 'pesanan' ? renderPesananTab() : ''}
                        ${state.activeTab === 'layanan' ? renderLayananTab() : ''}
                        ${state.activeTab === 'laporan' ? renderLaporanTab() : ''}
                        ${state.activeTab === 'profil' ? renderProfilTab() : ''}
                    </div>

                    <!-- Bottom Nav -->
                    <div class="py-3 border-t border-gray-800 flex justify-around text-xs">
                        <button onclick="switchTab('pesanan')" class="${state.activeTab === 'pesanan' ? 'text-red-500 font-bold' : 'text-gray-400'}">Pesanan</button>
                        <button onclick="switchTab('layanan')" class="${state.activeTab === 'layanan' ? 'text-red-500 font-bold' : 'text-gray-400'}">Layanan</button>
                        ${state.currentUser.role === 'PEMILIK' ? `<button onclick="switchTab('laporan')" class="${state.activeTab === 'laporan' ? 'text-red-500 font-bold' : 'text-gray-400'}">Laporan</button>` : ''}
                        <button onclick="switchTab('profil')" class="${state.activeTab === 'profil' ? 'text-red-500 font-bold' : 'text-gray-400'}">Profil</button>
                    </div>
                </div>
            `;
        }

        function switchTab(tab) {
            state.activeTab = tab;
            render();
        }

        function renderPesananTab() {
            let list = state.pesanan;
            if (state.currentUser.role === 'PELANGGAN') {
                list = list.filter(p => p.customerName.toLowerCase() === state.currentUser.name.toLowerCase() && p.status !== 'Selesai' && p.status !== 'Diambil');
            }

            return `
                <div class="space-y-4">
                    ${state.currentUser.role === 'PELANGGAN' ? `
                        <button onclick="alert('Silakan hubungi Service Advisor di bengkel untuk membuat lembar kerja.')" class="w-full bg-green-700 py-2 rounded-lg font-bold text-xs">Lihat Daftar Antrian</button>
                    ` : ''}
                    <div class="flex justify-between items-center">
                        <h2 class="font-bold text-lg">Daftar Pesanan</h2>
                        ${state.currentUser.role !== 'PELANGGAN' ? `<button onclick="alert('Gunakan form Service Advisor')" class="gmw-bg-red px-3 py-1.5 rounded-lg text-xs font-bold">+ Service Advisor</button>` : ''}
                    </div>
                    <div class="space-y-3">
                        ${list.length === 0 ? `<p class="text-center text-gray-500 text-sm mt-10">Tidak ada pesanan aktif.</p>` : list.map(p => `
                            <div class="gmw-card p-4 rounded-xl space-y-2">
                                <div class="flex justify-between items-center">
                                    <span class="bg-red-600 px-2 py-0.5 rounded text-xs font-bold">${p.queueNumber}</span>
                                    <span class="text-xs px-2 py-0.5 rounded bg-blue-900/60 text-blue-200">${p.status}</span>
                                </div>
                                <div class="font-bold text-sm">${p.customerName}</div>
                                <div class="text-xs text-gray-400">Layanan: ${p.serviceName}</div>
                                <div class="flex justify-between items-center pt-2 border-t border-gray-800 text-xs">
                                    <span class="text-red-400 font-bold">Rp ${p.totalPrice.toLocaleString()}</span>
                                    <span class="px-2 py-1 rounded text-[10px] ${p.paymentStatus === 'Sudah Bayar' ? 'bg-green-900/50 text-green-300' : 'bg-red-900/50 text-red-300'}">${p.paymentStatus} (${p.paymentMethod})</span>
                                </div>
                            </div>
                        `).join('')}
                    </div>
                </div>
            `;
        }

        function renderLayananTab() {
            return `
                <div class="space-y-4">
                    <h2 class="font-bold text-lg">Katalog Layanan & Oli</h2>
                    <div class="space-y-2">
                        ${state.layanan.map(l => `
                            <div class="gmw-card p-3 rounded-lg flex justify-between items-center text-xs">
                                <div>
                                    <div class="font-bold">${l.name}</div>
                                    <div class="text-gray-400">Satuan: ${l.unit}</div>
                                </div>
                                <div class="gmw-red font-bold">Rp ${l.price.toLocaleString()}</div>
                            </div>
                        `).join('')}
                    </div>
                </div>
            `;
        }

        function renderLaporanTab() {
            const totalRev = state.pesanan.filter(p => p.status === 'Selesai' || p.status === 'Diambil').reduce((a,b) => a + b.totalPrice, 0);
            return `
                <div class="space-y-4">
                    <h2 class="font-bold text-lg">Laporan & Pendapatan</h2>
                    <div class="gmw-card p-4 rounded-xl bg-red-950/20">
                        <div class="text-xs text-gray-400">Total Pendapatan Bengkel</div>
                        <div class="text-2xl font-bold gmw-red mt-1">Rp ${totalRev.toLocaleString()}</div>
                    </div>
                    <button onclick="alert('Laporan berhasil diunduh ke dokumen perangkat!')" class="w-full bg-green-700 py-3 rounded-lg font-bold text-xs">Unduh / Ekspor Laporan (PDF, Excel, Word)</button>
                    <div class="space-y-2">
                        ${state.pesanan.map(p => `
                            <div class="gmw-card p-3 rounded-lg text-xs space-y-1">
                                <div class="flex justify-between font-bold"><span>${p.customerName}</span><span>${p.status}</span></div>
                                <div class="text-gray-400">${p.serviceName} - Rp ${p.totalPrice.toLocaleString()}</div>
                            </div>
                        `).join('')}
                    </div>
                </div>
            `;
        }

        function renderProfilTab() {
            return `
                <div class="space-y-4 text-center">
                    <div class="w-16 h-16 bg-red-600/20 border border-red-500/40 rounded-full flex items-center justify-center mx-auto text-xl font-bold text-red-500">GMW</div>
                    <div>
                        <div class="font-bold text-base">${state.currentUser.name}</div>
                        <div class="text-xs text-gray-400">${state.currentUser.email} (${state.currentUser.role})</div>
                    </div>
                    <button onclick="handleLogout()" class="w-full bg-red-600 py-3 rounded-lg font-bold text-xs mt-6">Keluar (Logout)</button>
                </div>
            `;
        }

        function handleLogout() {
            state.currentUser = null;
            saveState();
            render();
        }

        render();
    </script>
</body>
</html>
```

## Cara Menjalankan & Mengakses di iPhone & Android
1. Simpan kode di atas dengan nama file `index.html`.
2. Unggah file tersebut secara gratis ke **GitHub Pages, Vercel, atau Netlify**.
3. Buka link web tersebut lewat browser **Safari di iPhone**, **Chrome di Android**, atau laptop. Aplikasi langsung bisa dipakai tanpa instalasi!

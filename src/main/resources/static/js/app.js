// ==================================================
// APP LOADER
// Nạp lần lượt các file trong js/ theo ĐÚNG thứ tự dưới đây.
// index.html chỉ cần: <script src="js/app.js"></script>
// Thêm file mới: thêm tên vào danh sách (nhớ đặt đúng vị trí).
// ==================================================
(function () {
    const FILES = [
        '01-config.js',
        '02-utils.js',
        '03-charts-main.js',
        '04-charts-dist.js',
        '05-page-locations.js',
        '06-page-map.js',
        '07-page-devices.js',
        '08-filter.js',
        '09-api.js',
        '10-dashboard.js',
        '11-export-csv.js',
        '12-main.js', 
        '13-alerts.js',
        '14-account.js',
        '15-blynk-pins.js'  // Thêm module Quản lý tài khoản & Blynk Token vào cuối
    ];

    // Đường dẫn thư mục chứa app.js (để file con luôn nạp đúng chỗ)
    const base = document.currentScript.src.replace(/[^/]*$/, '');

    FILES.forEach(name => {
        const s = document.createElement('script');
        s.src = base + name;
        s.async = false;          // giữ đúng thứ tự thực thi
        s.onerror = () => console.error('Không nạp được: ' + s.src);
        document.head.appendChild(s);
    });
})();
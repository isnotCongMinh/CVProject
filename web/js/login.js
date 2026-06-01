(function () {
    const toggleButton = document.querySelector('[data-toggle-password]');
    const passwordInput = document.getElementById('password');

    if (!toggleButton || !passwordInput) {
        return;
    }

    toggleButton.addEventListener('click', function () {
        const showingPassword = passwordInput.type === 'text';
        const icon = toggleButton.querySelector('i');

        passwordInput.type = showingPassword ? 'password' : 'text';
        toggleButton.setAttribute('aria-pressed', String(!showingPassword));
        toggleButton.setAttribute('aria-label', showingPassword ? 'Hiện mật khẩu' : 'Ẩn mật khẩu');

        if (icon) {
            icon.className = showingPassword ? 'bi bi-eye' : 'bi bi-eye-slash';
        }
    });
})();

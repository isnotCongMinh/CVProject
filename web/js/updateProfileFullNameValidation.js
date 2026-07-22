(() => {
    const requiredError = 'Họ và tên không được để trống.';
    const lengthError = 'Họ và tên phải có từ 3 đến 100 ký tự.';
    const formatError = 'Họ và tên không được chứa số và kí tự đặc biệt.';
    const minimumLength = 3;
    const maximumLength = 100;
    const allowedCharactersPattern = /^[a-zA-ZÀ-ỹ\s]+$/;

    window.CVProjectUpdateProfileFullNameValidator = Object.freeze({
        validate(value) {
            const normalizedFullName = typeof value === 'string' ? value.trim() : '';

            if (!normalizedFullName) {
                return requiredError;
            }

            if (normalizedFullName.length < minimumLength
                    || normalizedFullName.length > maximumLength) {
                return lengthError;
            }

            if (!allowedCharactersPattern.test(normalizedFullName)) {
                return formatError;
            }

            return '';
        }
    });
})();

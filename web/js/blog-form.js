// ── Char count ──
const titleInput     = document.getElementById('titleInput');
const titleCharCount = document.getElementById('titleCharCount');
const textarea       = document.getElementById('contentArea');
const charCount      = document.getElementById('charCount');
const submitBtn      = document.getElementById('submitBtn');
const validMsg       = document.getElementById('validationMsg');

function updateTitleCount() {
    const len = titleInput.value.length;
    titleCharCount.textContent = len + ' / 255 ký tự';
    titleCharCount.className = 'char-count';
    if (len > 230) titleCharCount.classList.add('warn');
    if (len >= 255) titleCharCount.classList.add('limit');
}

function updateCount() {
    const len = textarea.value.length;
    charCount.textContent = len + ' / 5000 ký tự';
    charCount.className = 'char-count';
    if (len > 4500) charCount.classList.add('warn');
    if (len >= 5000) charCount.classList.add('limit');
}

document.getElementById('postForm').addEventListener('submit', function(e) {
    const titleValue = titleInput.value.trim();
    const contentValue = textarea.value.trim();
    if (!titleValue || !contentValue) {
        e.preventDefault();
        validMsg.style.display = 'inline-flex';
        titleInput.style.borderColor = titleValue ? '' : '#ef4444';
        textarea.style.borderColor = contentValue ? '' : '#ef4444';
        if (!titleValue) {
            titleInput.focus();
        } else {
            textarea.focus();
        }
        return;
    }
    validMsg.style.display = 'none';
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Đang gửi...';
});

textarea.addEventListener('input', function() {
    textarea.style.borderColor = '';
    validMsg.style.display = 'none';
});

titleInput.addEventListener('input', function() {
    updateTitleCount();
    titleInput.style.borderColor = '';
    validMsg.style.display = 'none';
});

updateTitleCount();
updateCount();

// ── Tab switch ──
function switchTab(tab) {
    document.querySelectorAll('.attach-tab').forEach((t, i) => {
        t.classList.toggle('active', (i === 0 && tab === 'upload') || (i === 1 && tab === 'url'));
    });
    document.getElementById('panel-upload').classList.toggle('active', tab === 'upload');
    document.getElementById('panel-url').classList.toggle('active', tab === 'url');
}

// ── Upload file ──
const MAX_FILES = 5;
const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];
const ALLOWED_IMAGE_EXTENSIONS = ['jpg', 'jpeg', 'png', 'webp'];
let selectedFiles = [];

const dropZone = document.getElementById('dropZone');
dropZone.addEventListener('dragover',  e => { e.preventDefault(); dropZone.classList.add('dragover'); });
dropZone.addEventListener('dragleave', () => dropZone.classList.remove('dragover'));
dropZone.addEventListener('drop', e => {
    e.preventDefault();
    dropZone.classList.remove('dragover');
    handleFiles(e.dataTransfer.files);
});

function handleFiles(files) {
    for (const file of files) {
        const extension = file.name.includes('.') ? file.name.split('.').pop().toLowerCase() : '';
        if (!ALLOWED_IMAGE_TYPES.includes(file.type) || !ALLOWED_IMAGE_EXTENSIONS.includes(extension)) {
            alert(file.name + ' không phải ảnh JPG, PNG hoặc WEBP hợp lệ.');
            continue;
        }
        if (getTotalAttachmentCount() >= MAX_FILES) {
            alert('Tối đa 5 ảnh đính kèm, bao gồm cả ảnh cũ, file và URL.');
            break;
        }
        if (file.size > 5 * 1024 * 1024) {
            alert(file.name + ' vượt quá 5MB, bỏ qua.');
            continue;
        }
        selectedFiles.push(file);
    }
    renderPreviews();
    syncFileInput();
}

function renderPreviews() {
    const grid = document.getElementById('previewGrid');
    const countEl = document.getElementById('fileCount');
    grid.innerHTML = '';
    selectedFiles.forEach((file, idx) => {
        const url = URL.createObjectURL(file);
        const item = document.createElement('div');
        item.className = 'preview-item';
        item.innerHTML = `
            <img src="${url}" alt="">
            <button type="button" class="remove-btn" onclick="removeFile(${idx})">
                <i class="bi bi-x"></i>
            </button>`;
        grid.appendChild(item);
    });
    const n = selectedFiles.length;
    countEl.textContent = n > 0 ? `Đã chọn ${n}/${MAX_FILES} ảnh` : '';
    countEl.className = 'file-count' + (n >= MAX_FILES ? ' warn' : '');
}

function removeFile(idx) {
    selectedFiles.splice(idx, 1);
    renderPreviews();
    syncFileInput();
}

function syncFileInput() {
    const dt = new DataTransfer();
    selectedFiles.forEach(f => dt.items.add(f));
    document.getElementById('fileInput').files = dt.files;
}

// ── URL attachment ──
let urlList = [];

function addUrl() {
    const input = document.getElementById('urlInput');
    const val = input.value.trim();
    if (!val) return;
    if (!isValidRemoteUrl(val)) {
        alert('URL không hợp lệ, phải bắt đầu bằng http:// hoặc https://');
        return;
    }
    if (val.length > 500) {
        alert('URL ảnh không được vượt quá 500 ký tự.');
        return;
    }
    if (getTotalAttachmentCount() >= MAX_FILES) {
        alert('Tối đa 5 ảnh đính kèm, bao gồm cả ảnh cũ, file và URL.');
        return;
    }
    urlList.push(val);
    input.value = '';
    renderUrls();
}

function removeUrl(idx) {
    urlList.splice(idx, 1);
    renderUrls();
}

function renderUrls() {
    const list = document.getElementById('urlPreviewList');
    list.innerHTML = '';
    document.querySelectorAll('input[name="attachmentUrls"]').forEach(el => el.remove());

    urlList.forEach((url, idx) => {
        const item = document.createElement('div');
        item.className = 'url-preview-item';
        const image = document.createElement('img');
        image.src = url;
        image.alt = '';
        image.onerror = () => { image.style.display = 'none'; };
        const text = document.createElement('span');
        text.className = 'url-text';
        text.title = url;
        text.textContent = url;
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'remove-url';
        button.onclick = () => removeUrl(idx);
        button.innerHTML = '<i class="bi bi-x-circle"></i>';
        item.append(image, text, button);
        list.appendChild(item);

        const hidden = document.createElement('input');
        hidden.type = 'hidden';
        hidden.name = 'attachmentUrls';
        hidden.value = url;
        document.getElementById('postForm').appendChild(hidden);
    });
}

// ── Xoá ảnh cũ khi edit ──
function removeExisting(attachmentId) {
    const wrapper = document.getElementById('existing-' + attachmentId);
    const hidden  = document.getElementById('keep-' + attachmentId);
    if (!wrapper) return;

    const isMarked = wrapper.classList.contains('marked-delete');
    if (isMarked) {
        wrapper.classList.remove('marked-delete');
        if (hidden) hidden.disabled = false;
    } else {
        wrapper.classList.add('marked-delete');
        if (hidden) hidden.disabled = true;
    }
}

function getTotalAttachmentCount() {
    const existing = document.querySelectorAll('input[name="keepAttachmentIds"]:not(:disabled)').length;
    return existing + selectedFiles.length + urlList.length;
}

function isValidRemoteUrl(value) {
    try {
        const parsed = new URL(value);
        return (parsed.protocol === 'http:' || parsed.protocol === 'https:')
                && Boolean(parsed.hostname)
                && !parsed.username
                && !parsed.password;
    } catch (error) {
        return false;
    }
}

// ── Lightbox ──
function openLightbox(src) {
    document.getElementById('lightbox-img').src = src;
    document.getElementById('lightbox').classList.add('open');
}

function closeLightbox() {
    document.getElementById('lightbox').classList.remove('open');
    document.getElementById('lightbox-img').src = '';
}

document.addEventListener('keydown', e => {
    if (e.key === 'Escape') closeLightbox();
});

// ── Comment textarea auto resize ──
function autoResize(el) {
    el.style.height = 'auto';
    el.style.height = el.scrollHeight + 'px';
    document.getElementById('cmt-char').textContent = el.value.length + ' / 1000';
}

// ── Submit comment ──
const cmtForm = document.getElementById('cmt-form');
if (cmtForm) {
    cmtForm.addEventListener('submit', function () {
        const btn = document.getElementById('cmt-submit');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Đang gửi...';
    });
}

// ── Xoá post ──
function confirmDelete(postId) {
    Swal.fire({
        icon: 'warning',
        title: 'Xoá bài đăng?',
        text: 'Toàn bộ bình luận cũng sẽ bị xoá.',
        showCancelButton: true,
        confirmButtonColor: '#ef4444',
        cancelButtonColor: '#64748b',
        confirmButtonText: 'Xoá',
        cancelButtonText: 'Huỷ'
    }).then(r => {
        if (r.isConfirmed) {
            document.getElementById('deletePostId').value = postId;
            document.getElementById('deletePostForm').submit();
        }
    });
}

// ── Xoá comment ──
function confirmDeleteComment(commentId, postId) {
    Swal.fire({
        icon: 'warning',
        title: 'Xoá bình luận?',
        showCancelButton: true,
        confirmButtonColor: '#ef4444',
        cancelButtonColor: '#64748b',
        confirmButtonText: 'Xoá',
        cancelButtonText: 'Huỷ'
    }).then(r => {
        if (r.isConfirmed) {
            document.getElementById('deleteCommentId').value = commentId;
            document.getElementById('deleteCommentPostId').value = postId;
            document.getElementById('deleteCommentForm').submit();
        }
    });
}
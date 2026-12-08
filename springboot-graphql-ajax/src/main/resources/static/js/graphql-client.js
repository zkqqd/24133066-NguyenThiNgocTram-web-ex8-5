/**
 * Helper gọi GraphQL API bằng jQuery AJAX.
 */
function graphqlRequest(query, variables = {}) {
    return new Promise((resolve, reject) => {
        $.ajax({
            url: '/graphql',
            type: 'POST',
            contentType: 'application/json; charset=utf-8',
            dataType: 'json',
            data: JSON.stringify({ query, variables }),
            success: function (res) {
                if (res.errors && res.errors.length > 0) {
                    reject(new Error(res.errors[0].message || 'Lỗi GraphQL'));
                    return;
                }
                resolve(res.data);
            },
            error: function (xhr) {
                const msg = xhr.responseJSON?.errors?.[0]?.message
                    || xhr.responseText
                    || 'Không thể kết nối máy chủ GraphQL';
                reject(new Error(msg));
            }
        });
    });
}

function uploadFileAjax(file) {
    return new Promise((resolve, reject) => {
        const formData = new FormData();
        formData.append('file', file);
        $.ajax({
            url: '/api/files/upload',
            type: 'POST',
            data: formData,
            processData: false,
            contentType: false,
            success: function (res) {
                resolve(res.fileName);
            },
            error: function (xhr) {
                reject(new Error(xhr.responseJSON?.error || 'Upload ảnh thất bại'));
            }
        });
    });
}

function formatPrice(value) {
    const num = Number(value || 0);
    return new Intl.NumberFormat('vi-VN').format(num) + ' ₫';
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function renderMediaThumb(value, fallbackIcon = 'bi-box-seam', size = 56) {
    if (!value) {
        return `<div class="d-inline-flex align-items-center justify-content-center bg-light border rounded"
                     style="width:${size}px;height:${size}px;">
                    <i class="bi ${fallbackIcon} fs-4 text-primary"></i>
                </div>`;
    }
    if (value.startsWith('bi-')) {
        return `<div class="d-inline-flex align-items-center justify-content-center bg-primary-subtle border rounded"
                     style="width:${size}px;height:${size}px;">
                    <i class="bi ${escapeHtml(value)} fs-4 text-primary"></i>
                </div>`;
    }
    const src = (value.startsWith('http://') || value.startsWith('https://') || value.startsWith('/'))
        ? value
        : '/uploads/' + value;
    return `<img src="${escapeHtml(src)}" alt="image" class="rounded border"
                 style="width:${size}px;height:${size}px;object-fit:cover;"
                 onerror="this.outerHTML='<div class=&quot;d-inline-flex align-items-center justify-content-center bg-light border rounded&quot; style=&quot;width:${size}px;height:${size}px;&quot;><i class=&quot;bi ${fallbackIcon} fs-4 text-secondary&quot;></i></div>'">`;
}

function showAlert(containerSelector, type, message) {
    const html = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            ${escapeHtml(message)}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>`;
    $(containerSelector).html(html);
}

function renderPagination(containerSelector, pageData, onPageClick) {
    const $container = $(containerSelector);
    $container.empty();

    if (!pageData || pageData.totalPages <= 1) {
        return;
    }

    const ul = $('<ul class="pagination mb-0"></ul>');

    const prevLi = $(`<li class="page-item ${pageData.first ? 'disabled' : ''}">
        <a class="page-link" href="#">Previous</a>
    </li>`);
    if (!pageData.first) {
        prevLi.find('a').on('click', (e) => { e.preventDefault(); onPageClick(pageData.page - 1); });
    }
    ul.append(prevLi);

    for (let i = 0; i < pageData.totalPages; i++) {
        const li = $(`<li class="page-item ${i === pageData.page ? 'active' : ''}">
            <a class="page-link" href="#">${i + 1}</a>
        </li>`);
        li.find('a').on('click', (e) => { e.preventDefault(); onPageClick(i); });
        ul.append(li);
    }

    const nextLi = $(`<li class="page-item ${pageData.last ? 'disabled' : ''}">
        <a class="page-link" href="#">Next</a>
    </li>`);
    if (!pageData.last) {
        nextLi.find('a').on('click', (e) => { e.preventDefault(); onPageClick(pageData.page + 1); });
    }
    ul.append(nextLi);

    $container.append(ul);
}

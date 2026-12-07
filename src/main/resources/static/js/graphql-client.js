window.GraphQLClient = {
    request: function (query, variables) {
        return new Promise(function (resolve, reject) {
            $.ajax({
                url: '/graphql',
                type: 'POST',
                contentType: 'application/json',
                dataType: 'json',
                data: JSON.stringify({
                    query: query,
                    variables: variables || {}
                }),
                success: function (res) {
                    if (res.errors && res.errors.length > 0) {
                        reject(new Error(res.errors.map(e => e.message).join('; ')));
                    } else {
                        resolve(res.data);
                    }
                },
                error: function (xhr) {
                    reject(new Error(xhr.responseText || xhr.statusText || 'Lỗi kết nối GraphQL'));
                }
            });
        });
    },

    escapeHtml: function (text) {
        if (text === null || text === undefined) return '';
        return String(text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    },

    formatPrice: function (val) {
        return Number(val || 0).toLocaleString('vi-VN') + ' ₫';
    },

    showAlert: function (containerSelector, message, type) {
        const html = `
            <div class="alert alert-${type} alert-dismissible fade show" role="alert">
                ${this.escapeHtml(message)}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>`;
        $(containerSelector).html(html);
    },

    renderPagination: function (containerSelector, pageData, onPageClick) {
        const $ul = $(containerSelector);
        $ul.empty();
        if (!pageData || pageData.totalPages <= 1) return;

        const current = pageData.page;
        const total = pageData.totalPages;

        $ul.append(`
            <li class="page-item ${pageData.first ? 'disabled' : ''}">
                <a class="page-link" href="#" data-page="${current - 1}">Trước</a>
            </li>`);

        for (let i = 0; i < total; i++) {
            $ul.append(`
                <li class="page-item ${i === current ? 'active' : ''}">
                    <a class="page-link" href="#" data-page="${i}">${i + 1}</a>
                </li>`);
        }

        $ul.append(`
            <li class="page-item ${pageData.last ? 'disabled' : ''}">
                <a class="page-link" href="#" data-page="${current + 1}">Sau</a>
            </li>`);

        $ul.find('a.page-link').on('click', function (e) {
            e.preventDefault();
            const target = Number($(this).data('page'));
            if (!isNaN(target) && target >= 0 && target < total && target !== current) {
                onPageClick(target);
            }
        });
    }
};

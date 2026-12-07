$(document).ready(function () {
    const GQL = window.GraphQLClient;
    const modal = new bootstrap.Modal(document.getElementById('categoryModal'));
    let currentPage = 0;
    let categoryCache = {};

    const QUERY_SEARCH_CATEGORIES = `
        query($keyword: String, $page: Int, $size: Int) {
            searchCategories(keyword: $keyword, page: $page, size: $size) {
                content {
                    categoryId
                    categoryName
                    icon
                }
                page
                size
                totalElements
                totalPages
                first
                last
            }
        }
    `;

    const MUTATION_CREATE = `
        mutation($input: CategoryInput!) {
            createCategory(input: $input) {
                categoryId
                categoryName
                icon
            }
        }
    `;

    const MUTATION_UPDATE = `
        mutation($id: ID!, $input: CategoryInput!) {
            updateCategory(id: $id, input: $input) {
                categoryId
                categoryName
                icon
            }
        }
    `;

    const MUTATION_DELETE = `
        mutation($id: ID!) {
            deleteCategory(id: $id)
        }
    `;

    function renderIcon(icon) {
        if (!icon) {
            return '<span class="cat-icon-box"><i class="fa-solid fa-folder"></i></span>';
        }
        if (icon.startsWith('http://') || icon.startsWith('https://') || icon.startsWith('/')) {
            return `<img src="${GQL.escapeHtml(icon)}" class="cat-icon-img" alt="icon">`;
        }
        return `<span class="cat-icon-box"><i class="fa-solid ${GQL.escapeHtml(icon)}"></i></span>`;
    }

    function loadCategories(page = 0) {
        currentPage = page;
        const keyword = $('#searchCategoryKeyword').val().trim();
        const size = parseInt($('#categoryPageSize').val(), 10) || 5;

        GQL.request(QUERY_SEARCH_CATEGORIES, { keyword: keyword || null, page: currentPage, size: size })
            .then(data => {
                const pageData = data.searchCategories;
                const list = pageData.content || [];
                categoryCache = {};

                const displayPage = pageData.totalPages === 0 ? 0 : (pageData.page + 1);
                $('#categoryPageInfo').text(`Trang ${displayPage} / ${pageData.totalPages} (${pageData.totalElements} kết quả)`);

                if (list.length === 0) {
                    $('#categoryTableBody').html(
                        '<tr><td colspan="4" class="text-center py-4 text-muted">Không tìm thấy danh mục nào.</td></tr>'
                    );
                } else {
                    const rows = list.map(c => {
                        categoryCache[c.categoryId] = c;
                        return `
                            <tr>
                                <td class="fw-semibold">#${c.categoryId}</td>
                                <td>${renderIcon(c.icon)}</td>
                                <td class="fw-medium">${GQL.escapeHtml(c.categoryName)}</td>
                                <td class="text-end">
                                    <button class="btn btn-sm btn-outline-warning me-1 btn-edit-cat" data-id="${c.categoryId}">
                                        <i class="fa-solid fa-pen"></i> Sửa
                                    </button>
                                    <button class="btn btn-sm btn-outline-danger btn-delete-cat" data-id="${c.categoryId}">
                                        <i class="fa-solid fa-trash"></i> Xóa
                                    </button>
                                </td>
                            </tr>`;
                    });
                    $('#categoryTableBody').html(rows.join(''));
                }

                GQL.renderPagination('#categoryPagination', pageData, loadCategories);
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    }

    $('#btnAddCategory').on('click', function () {
        $('#categoryForm')[0].reset();
        $('#catId').val('');
        $('#categoryModalTitle').text('Thêm Category mới');
        modal.show();
    });

    $(document).on('click', '.btn-edit-cat', function () {
        const id = $(this).data('id');
        const c = categoryCache[id];
        if (!c) return;
        $('#catId').val(c.categoryId);
        $('#catName').val(c.categoryName);
        $('#catIcon').val(c.icon || '');
        $('#categoryModalTitle').text('Cập nhật Category #' + c.categoryId);
        modal.show();
    });

    $('#categoryForm').on('submit', function (e) {
        e.preventDefault();
        const id = $('#catId').val();
        const input = {
            categoryName: $('#catName').val().trim(),
            icon: $('#catIcon').val().trim()
        };

        const promise = id
            ? GQL.request(MUTATION_UPDATE, { id: id, input: input })
            : GQL.request(MUTATION_CREATE, { input: input });

        promise.then(() => {
            modal.hide();
            GQL.showAlert('#alertContainer', id ? 'Cập nhật Category thành công!' : 'Thêm Category thành công!', 'success');
            loadCategories(id ? currentPage : 0);
        }).catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    });

    $(document).on('click', '.btn-delete-cat', function () {
        const id = $(this).data('id');
        if (!confirm('Bạn có chắc muốn xóa Category #' + id + ' (các sản phẩm thuộc danh mục này cũng sẽ bị xóa)?')) {
            return;
        }
        GQL.request(MUTATION_DELETE, { id: id })
            .then(() => {
                GQL.showAlert('#alertContainer', 'Xóa Category thành công!', 'success');
                loadCategories(0);
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    });

    $('#btnSearchCategory').on('click', () => loadCategories(0));
    $('#searchCategoryKeyword').on('keypress', function (e) {
        if (e.which === 13) loadCategories(0);
    });
    $('#categoryPageSize').on('change', () => loadCategories(0));
    $('#btnResetCategory').on('click', function () {
        $('#searchCategoryKeyword').val('');
        $('#categoryPageSize').val('5');
        loadCategories(0);
    });

    loadCategories(0);
});

$(document).ready(function () {
    const GQL = window.GraphQLClient;
    const modal = new bootstrap.Modal(document.getElementById('productModal'));
    let currentPage = 0;
    let productCache = {};
    let categoriesList = [];

    const QUERY_CATEGORIES = `
        query {
            categories {
                categoryId
                categoryName
            }
        }
    `;

    const QUERY_SEARCH_PRODUCTS = `
        query($keyword: String, $categoryId: ID, $page: Int, $size: Int, $sortBy: String, $sortDir: String) {
            searchProducts(keyword: $keyword, categoryId: $categoryId, page: $page, size: $size, sortBy: $sortBy, sortDir: $sortDir) {
                content {
                    productId
                    productName
                    quantity
                    price
                    discount
                    images
                    description
                    status
                    createDate
                    category {
                        categoryId
                        categoryName
                    }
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
        mutation($input: ProductInput!) {
            createProduct(input: $input) {
                productId
                productName
            }
        }
    `;

    const MUTATION_UPDATE = `
        mutation($id: ID!, $input: ProductInput!) {
            updateProduct(id: $id, input: $input) {
                productId
                productName
            }
        }
    `;

    const MUTATION_DELETE = `
        mutation($id: ID!) {
            deleteProduct(id: $id)
        }
    `;

    function loadCategories() {
        return GQL.request(QUERY_CATEGORIES)
            .then(data => {
                categoriesList = data.categories || [];
                const filterOpts = ['<option value="">-- Tất cả danh mục --</option>'];
                const formOpts = [];
                categoriesList.forEach(c => {
                    const opt = `<option value="${c.categoryId}">${GQL.escapeHtml(c.categoryName)}</option>`;
                    filterOpts.push(opt);
                    formOpts.push(opt);
                });
                $('#filterProductCategory').html(filterOpts.join(''));
                $('#prodCategory').html(formOpts.join(''));
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    }

    function loadProducts(page = 0) {
        currentPage = page;
        const keyword = $('#searchProductKeyword').val().trim();
        const categoryId = $('#filterProductCategory').val();
        const size = parseInt($('#productPageSize').val(), 10) || 5;
        const [sortBy, sortDir] = ($('#sortProductSelect').val() || 'productId:desc').split(':');

        GQL.request(QUERY_SEARCH_PRODUCTS, {
            keyword: keyword || null,
            categoryId: categoryId || null,
            page: currentPage,
            size: size,
            sortBy: sortBy,
            sortDir: sortDir
        }).then(data => {
            const pageData = data.searchProducts;
            const list = pageData.content || [];
            productCache = {};

            const displayPage = pageData.totalPages === 0 ? 0 : (pageData.page + 1);
            $('#productPageInfo').text(`Trang ${displayPage} / ${pageData.totalPages} (${pageData.totalElements} kết quả)`);

            if (list.length === 0) {
                $('#productTableBody').html(
                    '<tr><td colspan="8" class="text-center py-4 text-muted">Không tìm thấy sản phẩm nào.</td></tr>'
                );
            } else {
                const rows = list.map(p => {
                    productCache[p.productId] = p;
                    const catName = p.category ? p.category.categoryName : 'Chưa phân loại';
                    const statusBadge = p.status === 1
                        ? '<span class="badge bg-success">Đang bán</span>'
                        : '<span class="badge bg-secondary">Ngừng bán</span>';
                    return `
                        <tr>
                            <td class="fw-semibold">#${p.productId}</td>
                            <td>
                                <div class="fw-semibold">${GQL.escapeHtml(p.productName)}</div>
                                <small class="text-muted">${GQL.escapeHtml(p.description)}</small>
                            </td>
                            <td><span class="badge bg-info text-dark">${GQL.escapeHtml(catName)}</span></td>
                            <td class="text-end fw-semibold text-primary">${GQL.formatPrice(p.price)}</td>
                            <td class="text-center">${p.discount || 0}%</td>
                            <td class="text-center">${p.quantity}</td>
                            <td class="text-center">${statusBadge}</td>
                            <td class="text-end">
                                <button class="btn btn-sm btn-outline-warning me-1 btn-edit-prod" data-id="${p.productId}">
                                    <i class="fa-solid fa-pen"></i>
                                </button>
                                <button class="btn btn-sm btn-outline-danger btn-delete-prod" data-id="${p.productId}">
                                    <i class="fa-solid fa-trash"></i>
                                </button>
                            </td>
                        </tr>`;
                });
                $('#productTableBody').html(rows.join(''));
            }

            GQL.renderPagination('#productPagination', pageData, loadProducts);
        }).catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    }

    $('#btnAddProduct').on('click', function () {
        if (categoriesList.length === 0) {
            GQL.showAlert('#alertContainer', 'Vui lòng tạo ít nhất 1 Category trước!', 'warning');
            return;
        }
        $('#productForm')[0].reset();
        $('#prodId').val('');
        $('#productModalTitle').text('Thêm Product mới');
        modal.show();
    });

    $(document).on('click', '.btn-edit-prod', function () {
        const id = $(this).data('id');
        const p = productCache[id];
        if (!p) return;

        $('#prodId').val(p.productId);
        $('#prodName').val(p.productName);
        $('#prodCategory').val(p.category ? p.category.categoryId : '');
        $('#prodPrice').val(p.price);
        $('#prodDiscount').val(p.discount || 0);
        $('#prodQuantity').val(p.quantity);
        $('#prodStatus').val(p.status);
        $('#prodImages').val(p.images || '');
        $('#prodDescription').val(p.description || '');
        $('#productModalTitle').text('Cập nhật Product #' + p.productId);
        modal.show();
    });

    $('#productForm').on('submit', function (e) {
        e.preventDefault();
        const id = $('#prodId').val();
        const input = {
            productName: $('#prodName').val().trim(),
            categoryId: $('#prodCategory').val(),
            price: parseFloat($('#prodPrice').val()),
            discount: parseFloat($('#prodDiscount').val()) || 0,
            quantity: parseInt($('#prodQuantity').val(), 10) || 0,
            status: parseInt($('#prodStatus').val(), 10),
            images: $('#prodImages').val().trim(),
            description: $('#prodDescription').val().trim()
        };

        const promise = id
            ? GQL.request(MUTATION_UPDATE, { id: id, input: input })
            : GQL.request(MUTATION_CREATE, { input: input });

        promise.then(() => {
            modal.hide();
            GQL.showAlert('#alertContainer', id ? 'Cập nhật Product thành công!' : 'Thêm Product thành công!', 'success');
            loadProducts(id ? currentPage : 0);
        }).catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    });

    $(document).on('click', '.btn-delete-prod', function () {
        const id = $(this).data('id');
        if (!confirm('Bạn có chắc muốn xóa Product #' + id + '?')) return;
        GQL.request(MUTATION_DELETE, { id: id })
            .then(() => {
                GQL.showAlert('#alertContainer', 'Xóa Product thành công!', 'success');
                loadProducts(0);
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    });

    $('#btnSearchProduct').on('click', () => loadProducts(0));
    $('#searchProductKeyword').on('keypress', function (e) {
        if (e.which === 13) loadProducts(0);
    });
    $('#filterProductCategory, #sortProductSelect, #productPageSize').on('change', () => loadProducts(0));
    $('#btnResetProduct').on('click', function () {
        $('#searchProductKeyword').val('');
        $('#filterProductCategory').val('');
        $('#sortProductSelect').val('productId:desc');
        $('#productPageSize').val('5');
        loadProducts(0);
    });

    loadCategories().finally(() => loadProducts(0));
});

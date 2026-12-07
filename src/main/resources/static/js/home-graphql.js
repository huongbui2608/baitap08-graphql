$(document).ready(function () {
    const GQL = window.GraphQLClient;
    let categoriesMap = {};

    const QUERY_CATEGORIES = `
        query {
            categories {
                categoryId
                categoryName
                icon
            }
        }
    `;

    const QUERY_PRODUCTS_PRICE_ASC = `
        query {
            productsSortedByPriceAsc {
                productId
                productName
                price
                discount
                quantity
                images
                description
                status
                category {
                    categoryId
                    categoryName
                }
            }
        }
    `;

    const QUERY_PRODUCTS_BY_CATEGORY = `
        query($categoryId: ID!) {
            productsByCategory(categoryId: $categoryId) {
                productId
                productName
                price
                discount
                quantity
                images
                description
                status
                category {
                    categoryId
                    categoryName
                }
            }
        }
    `;

    function renderProducts(products, titleText) {
        $('#homeSectionTitle').text(titleText);
        $('#homeProductCount').text(`${products.length} sản phẩm`);

        if (!products || products.length === 0) {
            $('#homeProductGrid').html(
                '<div class="col-12 text-center py-5 text-muted">Không có sản phẩm nào trong mục này.</div>'
            );
            return;
        }

        const cards = products.map(p => {
            const imgHtml = p.images
                ? `<img src="${GQL.escapeHtml(p.images)}" class="card-img-top product-card-img" alt="${GQL.escapeHtml(p.productName)}">`
                : `<div class="product-card-placeholder"><i class="fa-solid fa-box-open"></i></div>`;

            const discountBadge = p.discount > 0
                ? `<span class="badge bg-danger ms-2">-${p.discount}%</span>`
                : '';

            const catName = p.category ? p.category.categoryName : 'Khác';

            return `
                <div class="col-sm-6 col-lg-4 col-xl-3">
                    <div class="card h-100 border-0 shadow-sm product-card">
                        ${imgHtml}
                        <div class="card-body d-flex flex-column">
                            <div class="mb-2">
                                <span class="badge bg-info text-dark">${GQL.escapeHtml(catName)}</span>
                                ${discountBadge}
                            </div>
                            <h6 class="card-title fw-bold mb-1">${GQL.escapeHtml(p.productName)}</h6>
                            <p class="card-text text-muted small flex-grow-1">${GQL.escapeHtml(p.description)}</p>
                            <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                                <span class="fs-6 fw-bold text-primary">${GQL.formatPrice(p.price)}</span>
                                <small class="text-muted">Kho: ${p.quantity}</small>
                            </div>
                        </div>
                    </div>
                </div>`;
        });

        $('#homeProductGrid').html(cards.join(''));
    }

    function loadAllProductsPriceAsc() {
        GQL.request(QUERY_PRODUCTS_PRICE_ASC)
            .then(data => {
                renderProducts(data.productsSortedByPriceAsc || [], 'Tất cả sản phẩm (Giá từ thấp đến cao)');
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    }

    function loadProductsByCategory(categoryId) {
        const catName = categoriesMap[categoryId] ? categoriesMap[categoryId].categoryName : ('#' + categoryId);
        GQL.request(QUERY_PRODUCTS_BY_CATEGORY, { categoryId: categoryId })
            .then(data => {
                renderProducts(data.productsByCategory || [], `Sản phẩm thuộc danh mục: ${catName}`);
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    }

    function selectCategory(categoryId) {
        $('#homeCategorySelect').val(categoryId || '');
        $('.category-pill').removeClass('btn-primary active').addClass('btn-outline-secondary');
        $(`.category-pill[data-id="${categoryId || ''}"]`).removeClass('btn-outline-secondary').addClass('btn-primary active');

        if (!categoryId) {
            loadAllProductsPriceAsc();
        } else {
            loadProductsByCategory(categoryId);
        }
    }

    function loadCategories() {
        GQL.request(QUERY_CATEGORIES)
            .then(data => {
                const cats = data.categories || [];
                const $select = $('#homeCategorySelect');
                const $pills = $('#categoryPills');
                categoriesMap = {};

                cats.forEach(c => {
                    categoriesMap[c.categoryId] = c;
                    $select.append(`<option value="${c.categoryId}">${GQL.escapeHtml(c.categoryName)}</option>`);
                    const iconClass = c.icon && c.icon.startsWith('fa-') ? c.icon : 'fa-tag';
                    $pills.append(`
                        <button type="button" class="btn btn-sm btn-outline-secondary category-pill" data-id="${c.categoryId}">
                            <i class="fa-solid ${GQL.escapeHtml(iconClass)} me-1"></i>${GQL.escapeHtml(c.categoryName)}
                        </button>`);
                });
            })
            .catch(err => GQL.showAlert('#alertContainer', err.message, 'danger'));
    }

    $(document).on('click', '.category-pill', function () {
        selectCategory($(this).attr('data-id'));
    });

    $('#homeCategorySelect').on('change', function () {
        selectCategory($(this).val());
    });

    loadCategories();
    loadAllProductsPriceAsc();
});

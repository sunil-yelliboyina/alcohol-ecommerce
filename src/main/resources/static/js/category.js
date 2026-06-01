document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  initNavbar();

  const params = new URLSearchParams(window.location.search);
  const category = params.get('cat');

  if (!category) {
    window.location.href = 'dashboard.html';
    return;
  }

  const titleEl = document.getElementById('category-title');
  const breadcrumbEl = document.getElementById('breadcrumb-category');
  const grid = document.getElementById('products-grid');

  const displayName = formatCategoryName(category);
  titleEl.textContent = displayName;
  breadcrumbEl.textContent = displayName;

  grid.innerHTML = '<div class="loading-spinner"><div class="spinner"></div> Loading products…</div>';

  try {
    const products = await apiRequest(`/api/products/category/${encodeURIComponent(category)}`);
    renderProducts(Array.isArray(products) ? products : []);
  } catch (err) {
    grid.innerHTML = `
      <div class="empty-state">
        <div class="empty-state-icon">⚠️</div>
        <h3>Unable to load products</h3>
        <p>${err.message}</p>
        <a href="dashboard.html" class="btn btn-outline">Back to Collections</a>
      </div>`;
  }
});

function formatCategoryName(key) {
  if (!key) return 'Collection';
  return key.charAt(0) + key.slice(1).toLowerCase().replace(/_/g, ' ');
}

function renderProducts(products) {
  const grid = document.getElementById('products-grid');

  if (!products.length) {
    grid.innerHTML = `
      <div class="empty-state">
        <div class="empty-state-icon">🍾</div>
        <h3>No products found</h3>
        <p>This collection is currently empty.</p>
        <a href="dashboard.html" class="btn btn-outline">Browse Other Collections</a>
      </div>`;
    return;
  }

  grid.innerHTML = products.map(product => createProductCard(product)).join('');

  grid.querySelectorAll('[data-add-cart]').forEach(btn => {
    btn.addEventListener('click', () => addToCart(parseInt(btn.dataset.addCart, 10), btn));
  });
}

function createProductCard(product) {
  const imageUrl = resolveProductImage(product);
  const ingredients = product.ingredients || 'Premium blend';
  const cat = product.category || 'BEER';

  return `
    <article class="product-card">
      <div class="product-image-wrap">
        <img class="product-image" src="${escapeAttr(imageUrl)}" alt="${escapeAttr(product.name)}"
             loading="lazy" onerror="handleProductImageError(this,'${cat}')">
        <span class="product-abv">${product.abv != null ? product.abv + '% ABV' : ''}</span>
      </div>
      <div class="product-body">
        <h3 class="product-name">${escapeHtml(product.name)}</h3>
        <div class="product-meta">
          <span class="product-country">${escapeHtml(product.country || '')}</span>
          <div class="product-rating">
            ${renderStars(product.rating)}
            <span class="rating-value">${product.rating != null ? Number(product.rating).toFixed(1) : '—'}</span>
          </div>
        </div>
        <p class="product-ingredients">${escapeHtml(ingredients)}</p>
        <div class="product-footer">
          <span class="product-price">${formatPrice(product.price)}</span>
          <button class="btn btn-primary btn-sm" data-add-cart="${product.id}">Add to Cart</button>
        </div>
      </div>
    </article>`;
}

async function addToCart(productId, btn) {
  const originalText = btn.textContent;
  btn.disabled = true;
  btn.textContent = 'Adding…';

  try {
    await apiRequest(`/api/cart/add/${productId}`, { method: 'POST' });

    showToast('Added to cart', 'success');
    document.dispatchEvent(new Event('cartUpdated'));
  } catch (err) {
    showToast(err.message || 'Failed to add to cart', 'error');
  } finally {
    btn.disabled = false;
    btn.textContent = originalText;
  }
}

function escapeHtml(str) {
  if (str == null) return '';
  const div = document.createElement('div');
  div.textContent = String(str);
  return div.innerHTML;
}

function escapeAttr(str) {
  return escapeHtml(str).replace(/"/g, '&quot;');
}

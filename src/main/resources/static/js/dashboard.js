const CATEGORY_IMAGES = {
  BEER: '/images/products/beer-1.jpg',
  WHISKY: '/images/products/whisky-1.jpg',
  RUM: '/images/products/rum-1.jpg',
  VODKA: '/images/products/vodka-1.jpg',
  BRANDY: '/images/products/brandy-1.jpg',
  GIN: '/images/products/gin-1.jpg'
};

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;
  initNavbar();
  await loadCategories();
  await loadFeaturedProducts();
});

async function loadCategories() {
  const grid = document.getElementById('categories-grid');
  try {
    const categories = await apiRequest('/api/categories/meta');
    grid.innerHTML = categories.map(cat => `
      <a href="category.html?cat=${cat.key}" class="category-card">
        <div class="category-card-bg" style="background-image:url('${CATEGORY_IMAGES[cat.key] || cat.image}')"></div>
        <div class="category-card-overlay"></div>
        <div class="category-card-content">
          <div class="category-icon">${cat.icon || '🍾'}</div>
          <h3>${cat.label}</h3>
          <p>From ${formatPrice(cat.minPrice || 180)}</p>
        </div>
      </a>`).join('');
  } catch (err) {
    grid.innerHTML = `<p class="empty-state">${err.message}</p>`;
  }
}

async function loadFeaturedProducts() {
  const grid = document.getElementById('featured-products');
  if (!grid) return;

  try {
    const products = await apiRequest('/api/products');
    const featured = products.slice(0, 8);

    grid.innerHTML = featured.map(p => {
      const img = resolveProductImage(p);
      const cat = p.category || 'BEER';
      return `
      <article class="product-card">
        <div class="product-image-wrap">
          <img class="product-image" src="${img}" alt="${escapeHtml(p.name)}" loading="lazy"
               onerror="handleProductImageError(this,'${cat}')">
          <span class="product-abv">${p.abv}% ABV</span>
        </div>
        <div class="product-body">
          <h3 class="product-name">${escapeHtml(p.name)}</h3>
          <div class="product-meta">
            <span class="product-country">${escapeHtml(p.country)}</span>
            <span class="rating-stars">${Number(p.rating).toFixed(1)} ★</span>
          </div>
          <div class="product-footer">
            <span class="product-price">${formatPrice(p.price)}</span>
          <button class="btn btn-primary btn-sm" onclick="addToCart(${p.id}, this)">Add to Cart</button>
        </div>
      </div>
    </article>`;
    }).join('');
  } catch (err) {
    grid.innerHTML = `<p class="empty-state">${err.message}</p>`;
  }
}

async function addToCart(productId, btn) {
  const orig = btn.textContent;
  btn.disabled = true;
  btn.textContent = 'Adding…';
  try {
    await apiRequest(`/api/cart/add/${productId}`, { method: 'POST' });
    showToast('Added to cart!', 'success');
    document.dispatchEvent(new Event('cartUpdated'));
    btn.textContent = '✓ Added';
    setTimeout(() => { btn.textContent = orig; btn.disabled = false; }, 1500);
  } catch (err) {
    showToast(err.message, 'error');
    btn.textContent = orig;
    btn.disabled = false;
  }
}

function escapeHtml(str) {
  const d = document.createElement('div');
  d.textContent = str || '';
  return d.innerHTML;
}

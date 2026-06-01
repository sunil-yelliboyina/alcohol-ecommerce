document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  initNavbar();
  await loadCart();
});

async function loadCart() {
  const container = document.getElementById('cart-items');
  const summaryEl = document.getElementById('cart-summary');
  const checkoutBtn = document.getElementById('checkout-btn');

  container.innerHTML = '<div class="loading-spinner"><div class="spinner"></div> Loading cart…</div>';
  summaryEl.style.display = 'none';

  try {
    const data = await apiRequest('/api/cart');
    const items = data?.items || [];

    if (!items.length) {
      container.innerHTML = `
        <div class="empty-state">
          <div class="empty-state-icon">🛒</div>
          <h3>Your cart is empty</h3>
          <p>Discover our curated spirits and add your favourites.</p>
          <a href="dashboard.html" class="btn btn-primary">Browse Collections</a>
        </div>`;
      checkoutBtn.style.display = 'none';
      return;
    }

    renderCartItems(items);
    renderSummary(data);
    summaryEl.style.display = 'block';
    checkoutBtn.style.display = 'block';
  } catch (err) {
    container.innerHTML = `
      <div class="empty-state">
        <div class="empty-state-icon">⚠️</div>
        <h3>Unable to load cart</h3>
        <p>${err.message}</p>
        <button class="btn btn-outline" onclick="location.reload()">Retry</button>
      </div>`;
  }
}

function renderCartItems(items) {
  const container = document.getElementById('cart-items');

  container.innerHTML = items.map(item => {
    const price = parseFloat(item.unitPrice || 0);
    const qty = item.quantity || 1;

    return `
      <div class="cart-item" data-product-id="${item.productId}">
        <img class="cart-item-image" src="${escapeAttr(resolveProductImage({ imageUrl: item.imageUrl, id: item.productId }))}" alt="${escapeAttr(item.productName || 'Product')}"
             onerror="handleProductImageError(this,'BEER')">
        <div class="cart-item-details">
          <h3 class="cart-item-name">${escapeHtml(item.productName || 'Product')}</h3>
          <p class="cart-item-price">${formatPrice(price)} each</p>
          <div class="cart-item-controls">
            <button class="qty-btn" data-action="decrease" data-product-id="${item.productId}" aria-label="Decrease quantity">−</button>
            <span class="qty-value">${qty}</span>
            <button class="qty-btn" data-action="increase" data-product-id="${item.productId}" aria-label="Increase quantity">+</button>
            <button class="btn btn-danger btn-sm" data-action="remove" data-product-id="${item.productId}">Remove</button>
          </div>
        </div>
        <div class="cart-item-subtotal">${formatPrice(item.lineTotal)}</div>
      </div>`;
  }).join('');

  container.querySelectorAll('[data-action]').forEach(btn => {
    btn.addEventListener('click', () => handleCartAction(btn));
  });
}

function renderSummary(cart) {
  const subtotal = parseFloat(cart.totalAmount || 0);
  document.getElementById('summary-subtotal').textContent = formatPrice(subtotal);
  document.getElementById('summary-tax').textContent = formatPrice(0);
  document.getElementById('summary-total').textContent = formatPrice(subtotal);
}

async function handleCartAction(btn) {
  const productId = btn.dataset.productId;
  const action = btn.dataset.action;
  const itemEl = btn.closest('.cart-item');
  const qtyEl = itemEl?.querySelector('.qty-value');
  let currentQty = parseInt(qtyEl?.textContent || '1', 10);

  btn.disabled = true;

  try {
    if (action === 'remove') {
      await apiRequest(`/api/cart/${productId}`, { method: 'DELETE' });
      showToast('Item removed from cart', 'info');
    } else if (action === 'increase') {
      await apiRequest(`/api/cart/${productId}?quantity=${currentQty + 1}`, { method: 'PUT' });
    } else if (action === 'decrease') {
      if (currentQty <= 1) {
        await apiRequest(`/api/cart/${productId}`, { method: 'DELETE' });
        showToast('Item removed from cart', 'info');
      } else {
        await apiRequest(`/api/cart/${productId}?quantity=${currentQty - 1}`, { method: 'PUT' });
      }
    }

    document.dispatchEvent(new Event('cartUpdated'));
    await loadCart();
  } catch (err) {
    showToast(err.message || 'Cart update failed', 'error');
  } finally {
    btn.disabled = false;
  }
}

document.getElementById('checkout-btn')?.addEventListener('click', () => {
  window.location.href = 'checkout.html';
});

function escapeHtml(str) {
  if (str == null) return '';
  const div = document.createElement('div');
  div.textContent = String(str);
  return div.innerHTML;
}

function escapeAttr(str) {
  return escapeHtml(str).replace(/"/g, '&quot;');
}
